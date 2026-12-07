package eepisauto.controller;

import eepisauto.contract.IChargeable;
import eepisauto.contract.IRefuelable;
import eepisauto.contract.ITaxable;
import eepisauto.contract.IZeroEmission;
import eepisauto.exception.DealershipException;
import eepisauto.game.TestDriveGame;
import eepisauto.model.finance.PaymentBreakdown;
import eepisauto.model.finance.ServicePackage;
import eepisauto.model.finance.Transaction;
import eepisauto.model.finance.TransactionReceipt;
import eepisauto.model.user.Customer;
import eepisauto.model.user.DealerAdmin;
import eepisauto.model.user.User;
import eepisauto.model.vehicle.Vehicle;
import eepisauto.model.vehicle.VehicleCategory;
import eepisauto.service.CustomerFactory;
import eepisauto.service.DealershipService;
import eepisauto.service.VehicleFactory;
import eepisauto.service.VehicleSortStrategy;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import javafx.animation.*;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.CacheHint;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.Duration;

/**
 * Controller JavaFX yang mengorkestrasi tampilan aplikasi dan mendelegasikan seluruh
 * logika bisnis ke {@link DealershipService}.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.1
 */
public class PrimaryController {

    /**
     * Opsi filter katalog bertipe aman (menggantikan percabangan string di controller agar patuh OCP).
     */
    private static final class CatalogFilterOption {
        private final String label;
        private final VehicleCategory category;
        private final Double maxPrice;
        private final Double minPrice;

        private CatalogFilterOption(String label, VehicleCategory category, Double maxPrice, Double minPrice) {
            this.label = label;
            this.category = category;
            this.maxPrice = maxPrice;
            this.minPrice = minPrice;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private static final AtomicInteger CUSTOMER_ID_SEQ = new AtomicInteger(1);
    private static final AtomicInteger ADMIN_ID_SEQ = new AtomicInteger(1);

    @FXML private BorderPane mainAppPane;
    @FXML private StackPane loginOverlay, modalOverlay;
    @FXML private VBox modalBox, checkoutBox, receiptBox;
    @FXML private VBox saldoInputBox, adminDeptBox;
    @FXML private Button btnRoleCustomer, btnRoleAdmin;
    @FXML private TextField txtNama, txtSaldo, txtAdminDept, txtSearch;
    @FXML private ComboBox<CatalogFilterOption> comboFilter;
    @FXML private ComboBox<VehicleSortStrategy> comboSort;

    // Sidebar & Pages
    @FXML private Button btnNavShowroom, btnNavGarasi, btnNavServis, btnNavPajak,
            btnNavTradeIn, btnNavRiwayat, btnNavRewards, btnNavAdmin;
    @FXML private VBox pageShowroom, pageGarasi, pageServis, pagePajak,
            pageTradeIn, pageRiwayat, pageRewards, pageAdmin;

    // Sidebar Profile
    @FXML private Label lblSidebarUser, lblSidebarTier, lblSidebarBalanceCaption, lblSidebarSaldo, lblSidebarAvatar;

    // Garasi, Servis, Pajak, Trade-In, Rewards
    @FXML private Label lblTotalUnit, lblTotalAset, lblSummaryPajak;
    @FXML private Label lblHargaJual, lblTradeInInfo, lblTotalPajak, lblTierReward;
    @FXML private ComboBox<ServicePackage> comboServicePackage;
    @FXML private Label lblBiayaServis, lblServisChecklist, lblServisPackageBenefit;
    @FXML private FlowPane showroomContainer;
    @FXML private VBox garasiContainer;
    @FXML private ListView<String> listServis, listPajak, listTradeIn, listRiwayat;
    @FXML private Button btnKlaimReward;

    // Admin Page
    @FXML private Label lblAdminTotalModels, lblAdminTotalStock, lblAdminTotalRevenue;
    @FXML private ListView<String> listAdminInventory;
    @FXML private ComboBox<VehicleCategory> comboAdminCategory;
    @FXML private TextField txtAdminBrand, txtAdminModel, txtAdminPrice, txtAdminStock,
            txtAdminColor, txtAdminPrimarySpec, txtAdminSecondarySpec, txtAdminTransmission;

    // Chart
    @FXML private BarChart<String, Number> chartAset;
    @FXML private CategoryAxis xAxis;
    @FXML private NumberAxis yAxis;

    // Checkout Modal
    @FXML private HBox checkoutPromoRow;
    @FXML private Label lblCheckoutCar, lblCheckoutOtr, lblCheckoutTierDisc,
            lblCheckoutPromoLabel, lblCheckoutPromoDisc,
            lblCheckoutTaxLabel, lblCheckoutTax, lblCheckoutTotal, lblCheckoutPromoStatus;
    @FXML private TextField txtPromoCode;

    // Modal & Toast
    @FXML private Label lblModalTitle, lblModalDesc, lblToast;
    @FXML private ProgressBar progressBar;
    @FXML private Button btnCloseTestDrive;
    @FXML private TextArea txtReceiptContent;
    @FXML private HBox toastPane;

    // Mini Game Test Drive
    @FXML private VBox gameBox;
    @FXML private StackPane gameHost, resultOverlay;
    @FXML private Label lblGameTitle, lblGameSubtitle;
    @FXML private Label lblResultTitle, lblResultQuote, lblResultScore, lblResultSpeed, lblResultCoins, lblResultBest;
    @FXML private Button btnGameBuy;

    private final DealershipService dealershipService = new DealershipService();
    private final Map<Vehicle, Integer> bestScores = new HashMap<>();

    private User activeUser;
    private Customer activeCustomer;
    private DealerAdmin activeAdmin;
    private boolean adminLoginMode = false;

    private TestDriveGame activeGame;
    private Vehicle gameCar;
    private Vehicle pendingCheckoutCar;
    private SequentialTransition toastAnim;
    private final PauseTransition searchDebounce = new PauseTransition(Duration.millis(120));

    @FXML
    public void initialize() {
        // Observer Pattern: UI otomatis menyegarkan daftar riwayat & omzet setiap kali transaksi dicatat
        dealershipService.addEventListener(tx -> refreshAuditAndAdminViews());

        comboFilter.getItems().add(new CatalogFilterOption("Semua Tipe", null, null, null));
        for (VehicleCategory category : VehicleCategory.values()) {
            comboFilter.getItems().add(new CatalogFilterOption("Khusus " + category.getDisplayName(), category, null, null));
        }
        comboFilter.getItems().add(new CatalogFilterOption("Harga < 2 Miliar", null, 2_000_000_000.0, null));
        comboFilter.getItems().add(new CatalogFilterOption("Harga >= 2 Miliar", null, null, 2_000_000_000.0));
        comboFilter.getSelectionModel().selectFirst();

        comboSort.getItems().addAll(VehicleSortStrategy.values());
        comboSort.getSelectionModel().selectFirst();

        comboServicePackage.getItems().addAll(ServicePackage.values());
        comboServicePackage.getSelectionModel().selectFirst();
        comboServicePackage.valueProperty().addListener((obs, oldV, newV) -> updateServicePreview());

        comboAdminCategory.getItems().addAll(VehicleCategory.values());
        comboAdminCategory.getSelectionModel().selectFirst();

        searchDebounce.setOnFinished(e -> renderShowroomCards());
        txtSearch.textProperty().addListener((obs, oldV, newV) -> searchDebounce.playFromStart());
        comboFilter.valueProperty().addListener((obs, oldV, newV) -> renderShowroomCards());
        comboSort.valueProperty().addListener((obs, oldV, newV) -> renderShowroomCards());

        listServis.getSelectionModel().selectedIndexProperty().addListener((obs, oldV, newV) -> updateServicePreview());
        listTradeIn.getSelectionModel().selectedIndexProperty().addListener((obs, oldV, newV) -> updateTradeInPreview());

        listServis.setPlaceholder(placeholder("Garasi masih kosong"));
        listPajak.setPlaceholder(placeholder("Belum ada kendaraan untuk dihitung"));
        listTradeIn.setPlaceholder(placeholder("Belum ada kendaraan untuk dijual"));
        listRiwayat.setPlaceholder(placeholder("Belum ada transaksi"));
        listAdminInventory.setPlaceholder(placeholder("Inventaris kosong"));
    }

    private Label placeholder(String text) {
        Label l = new Label(text);
        l.getStyleClass().add("empty-state");
        return l;
    }

    // =============================================================== LOGIN & ROLE SWITCH

    @FXML
    private void selectCustomerRole() {
        adminLoginMode = false;
        setRoleToggleStyle();
    }

    @FXML
    private void selectAdminRole() {
        adminLoginMode = true;
        setRoleToggleStyle();
    }

    private void setRoleToggleStyle() {
        if (adminLoginMode) {
            btnRoleCustomer.getStyleClass().remove("active");
            if (!btnRoleAdmin.getStyleClass().contains("active")) btnRoleAdmin.getStyleClass().add("active");
        } else {
            btnRoleAdmin.getStyleClass().remove("active");
            if (!btnRoleCustomer.getStyleClass().contains("active")) btnRoleCustomer.getStyleClass().add("active");
        }
        saldoInputBox.setVisible(!adminLoginMode);
        saldoInputBox.setManaged(!adminLoginMode);
        adminDeptBox.setVisible(adminLoginMode);
        adminDeptBox.setManaged(adminLoginMode);
    }

    @FXML
    private void handleVerifikasi() {
        try {
            String nama = txtNama.getText().trim();
            if (adminLoginMode) {
                String dept = txtAdminDept.getText().trim();
                String adminId = String.format("ADM-%03d", ADMIN_ID_SEQ.getAndIncrement());
                activeAdmin = CustomerFactory.createAdmin(adminId, nama, dept);
                activeCustomer = null;
                activeUser = activeAdmin;
            } else {
                double saldo = Double.parseDouble(txtSaldo.getText().trim());
                String customerId = String.format("CUST-%03d", CUSTOMER_ID_SEQ.getAndIncrement());
                activeCustomer = CustomerFactory.createCustomer(customerId, nama, saldo);
                activeAdmin = null;
                activeUser = activeCustomer;
            }

            activeUser.displayProfile();
            configureNavigationForRole();
            updateSemuaData();

            FadeTransition ftOut = new FadeTransition(Duration.millis(450), loginOverlay);
            ftOut.setToValue(0);
            ftOut.setOnFinished(e -> loginOverlay.setVisible(false));
            FadeTransition ftIn = new FadeTransition(Duration.millis(600), mainAppPane);
            ftIn.setToValue(1);
            ftOut.play();
            ftIn.play();
            showToast("Selamat datang, " + activeUser.getName() + " · " + activeUser.getRoleLabel(), false);

        } catch (NumberFormatException e) {
            showToast("Format saldo salah, masukkan angka saja", true);
        } catch (DealershipException e) {
            showToast(e.getMessage(), true);
        }
    }

    @FXML
    private void handleSwitchAccount() {
        if (activeGame != null) closeGame();
        closeModal();
        loginOverlay.setOpacity(0);
        loginOverlay.setVisible(true);
        FadeTransition ft = new FadeTransition(Duration.millis(300), loginOverlay);
        ft.setToValue(1);
        ft.play();
    }

    private void configureNavigationForRole() {
        boolean isCustomer = activeCustomer != null;
        boolean isAdmin = activeAdmin != null;

        setNavVisible(btnNavGarasi, isCustomer);
        setNavVisible(btnNavServis, isCustomer);
        setNavVisible(btnNavPajak, isCustomer);
        setNavVisible(btnNavTradeIn, isCustomer);
        setNavVisible(btnNavRewards, isCustomer);
        setNavVisible(btnNavAdmin, isAdmin);

        if (isAdmin) {
            switchPage(pageAdmin, btnNavAdmin);
        } else {
            switchPage(pageShowroom, btnNavShowroom);
        }
    }

    private void setNavVisible(Button btn, boolean visible) {
        btn.setVisible(visible);
        btn.setManaged(visible);
    }

    // =============================================================== SHOWROOM & GARASI

    private void renderShowroomCards() {
        showroomContainer.getChildren().clear();
        String search = txtSearch.getText();
        CatalogFilterOption filter = comboFilter.getValue();
        VehicleSortStrategy sortStrategy = comboSort.getValue();

        VehicleCategory categoryFilter = filter != null ? filter.category : null;
        Double maxPrice = filter != null ? filter.maxPrice : null;
        Double minPrice = filter != null ? filter.minPrice : null;

        List<Vehicle> filteredList = dealershipService.queryCatalog(
                search, categoryFilter, maxPrice, minPrice, sortStrategy);

        if (filteredList.isEmpty()) {
            showroomContainer.getChildren().add(placeholder("Tidak ada kendaraan yang cocok dengan pencarian."));
            return;
        }

        for (Vehicle car : filteredList) {
            VehicleCategory cat = car.getCategory();
            VBox card = new VBox(12);
            card.getStyleClass().add("car-card");
            card.setPrefWidth(256);
            card.setPadding(new Insets(12));

            // Header visual polimorfis berbasis VehicleCategory enum (tanpa instanceof!)
            StackPane imagePane = new StackPane();
            imagePane.getStyleClass().add(cat.getCardImageStyleClass());
            Label brandLogo = new Label(car.getBrand().toUpperCase());
            brandLogo.getStyleClass().add(cat.getBrandStyleClass());
            Label typePill = new Label(cat.getPillLabel());
            typePill.getStyleClass().addAll("pill", cat.getPillStyleClass());
            StackPane.setAlignment(typePill, Pos.TOP_LEFT);
            StackPane.setMargin(typePill, new Insets(12));
            Label taxPill = new Label("Pajak " + ITaxable.formatRate(car.getTaxRate()));
            taxPill.getStyleClass().add("pill");
            StackPane.setAlignment(taxPill, Pos.TOP_RIGHT);
            StackPane.setMargin(taxPill, new Insets(12));
            imagePane.getChildren().addAll(brandLogo, typePill, taxPill);

            // Teks
            VBox textPane = new VBox(4);
            textPane.setPadding(new Insets(0, 4, 0, 4));
            Label title = new Label(car.getFullName());
            title.getStyleClass().add("car-title");
            Label specs = new Label(buildCardSpecs(car));
            specs.getStyleClass().add("text-subtitle");
            specs.setStyle("-fx-font-size: 12px;");
            specs.setWrapText(true);
            HBox priceRow = new HBox();
            priceRow.setAlignment(Pos.BOTTOM_LEFT);
            priceRow.setPadding(new Insets(8, 0, 0, 0));
            Label price = new Label(String.format("Rp %,.0f", car.getPrice()));
            price.getStyleClass().add("car-price");
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            Label stock = new Label(car.getStock() > 0 ? "Stok " + car.getStock() : "Habis");
            stock.getStyleClass().add("car-stock");
            if (car.getStock() <= 0) stock.setStyle("-fx-text-fill: #dc2626;");
            priceRow.getChildren().addAll(price, spacer, stock);
            textPane.getChildren().addAll(title, specs, priceRow);

            // Aksi
            HBox actions = new HBox(10);
            Button btnDrive = new Button("Test Drive");
            btnDrive.getStyleClass().add("btn-secondary");
            btnDrive.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(btnDrive, Priority.ALWAYS);
            btnDrive.setOnAction(e -> triggerTestDrive(car));

            Button btnBuy = new Button(activeAdmin != null ? "+1 Stok" : "Beli");
            btnBuy.getStyleClass().add("btn-primary");
            btnBuy.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(btnBuy, Priority.ALWAYS);
            if (activeAdmin != null) {
                btnBuy.setOnAction(e -> quickRestockFromShowroom(car));
            } else {
                btnBuy.setOnAction(e -> openCheckoutModal(car));
                btnBuy.setDisable(car.getStock() <= 0);
            }

            actions.getChildren().addAll(btnDrive, btnBuy);
            card.getChildren().addAll(imagePane, textPane, actions);

            showroomContainer.getChildren().add(card);
        }
    }

    private String buildCardSpecs(Vehicle car) {
        StringBuilder sb = new StringBuilder(car.getSpecs());
        if (car instanceof IZeroEmission) {
            sb.append(" · ").append(((IZeroEmission) car).getZeroEmissionBadge());
        } else if (car instanceof IChargeable && car instanceof IRefuelable) {
            sb.append(" · Dual Energy (EV + BBM)");
        }
        return sb.toString();
    }

    private void renderGarasiCards() {
        garasiContainer.getChildren().clear();
        if (activeCustomer == null || activeCustomer.isGarageEmpty()) {
            garasiContainer.getChildren().add(placeholder("Belum ada kendaraan. Kunjungi Showroom untuk membeli."));
            return;
        }
        int counter = 1;
        for (Vehicle car : activeCustomer.getGarageVehicles()) {
            HBox card = new HBox(14);
            card.setAlignment(Pos.CENTER_LEFT);
            card.getStyleClass().add("asset-card");

            Label noLabel = new Label(String.format("%02d", counter++));
            noLabel.getStyleClass().add("asset-no");
            noLabel.setMinWidth(Region.USE_PREF_SIZE);

            VBox infoBox = new VBox(3);
            HBox.setHgrow(infoBox, Priority.ALWAYS);
            Label title = new Label(car.getFullName());
            title.getStyleClass().add("text-h2");
            title.setStyle("-fx-font-size: 15px;");
            Label specs = new Label(car.getSpecs() + "  ·  " + car.getColor());
            specs.getStyleClass().add("text-subtitle");
            specs.setStyle("-fx-font-size: 12px;");
            infoBox.getChildren().addAll(title, specs);

            VBox priceBox = new VBox(4);
            priceBox.setAlignment(Pos.CENTER_RIGHT);
            Label status = new Label("LUNAS");
            status.getStyleClass().addAll("pill", "pill-success");
            Label price = new Label("Rp " + String.format("%,.0f", car.getPrice()));
            price.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");
            price.setMinWidth(Region.USE_PREF_SIZE);
            priceBox.setMinWidth(Region.USE_PREF_SIZE);
            priceBox.getChildren().addAll(status, price);

            card.getChildren().addAll(noLabel, infoBox, priceBox);
            garasiContainer.getChildren().add(card);
        }
    }

    // =============================================================== TEST DRIVE (MINI GAME)

    private void triggerTestDrive(Vehicle car) {
        gameCar = car;
        mainAppPane.setCache(true);
        mainAppPane.setCacheHint(CacheHint.SPEED);
        modalOverlay.setVisible(true);
        modalBox.setVisible(false);
        checkoutBox.setVisible(false);
        receiptBox.setVisible(false);
        gameBox.setOpacity(1);
        gameBox.setScaleX(1);
        gameBox.setScaleY(1);
        gameBox.setVisible(true);

        lblGameTitle.setText("Test Drive · " + car.getFullName());
        lblGameSubtitle.setText(car.getCategory().getTestDriveSubtitle()
                + "  ·  Bonus Rp " + String.format("%,.0f", DealershipService.TEST_DRIVE_REWARD_PER_COIN) + " per koin");

        startNewGame();
    }

    private void startNewGame() {
        if (activeGame != null) {
            activeGame.dispose();
            gameHost.getChildren().remove(activeGame);
        }
        resultOverlay.setVisible(false);
        activeGame = new TestDriveGame(gameCar, this::onGameFinished);
        gameHost.getChildren().add(0, activeGame);
        activeGame.start();
    }

    private void onGameFinished(TestDriveGame.Result r) {
        if (r.isAborted()) {
            if (gameBox.isVisible()) closeGame();
            return;
        }

        lblResultTitle.setText(r.isSurvived() ? "Test Drive Selesai!" : "Mobil Rusak!");
        lblResultQuote.setText("\u201C" + gameCar.testDrive() + "\u201D");
        lblResultScore.setText(String.valueOf(r.getScore()));
        lblResultSpeed.setText(r.getTopSpeedKmh() + " km/h");
        lblResultCoins.setText(String.valueOf(r.getCoins()));

        int best = bestScores.getOrDefault(gameCar, 0);
        boolean newBest = r.getScore() > best;
        if (newBest) bestScores.put(gameCar, r.getScore());

        String info = newBest ? "Rekor baru untuk mobil ini!" : "Rekor terbaik: " + best;
        if (r.getCoins() > 0 && activeCustomer != null) {
            try {
                Transaction bonusTx = dealershipService.awardTestDriveCoins(activeCustomer, gameCar, r.getCoins());
                refreshSessionViewsAfterTransaction();
                info += "\n+Rp " + String.format("%,.0f", bonusTx.getAmount()) + " masuk ke rekening Anda";
            } catch (DealershipException ex) {
                showToast(ex.getMessage(), true);
            }
        }
        lblResultBest.setText(info);
        btnGameBuy.setVisible(activeCustomer != null);
        btnGameBuy.setManaged(activeCustomer != null);
        btnGameBuy.setDisable(gameCar.getStock() <= 0);

        resultOverlay.setOpacity(0);
        resultOverlay.setVisible(true);
        FadeTransition ft = new FadeTransition(Duration.millis(250), resultOverlay);
        ft.setToValue(1);
        ft.play();
    }

    @FXML private void retryGame() { startNewGame(); }

    @FXML private void closeGame() {
        gameBox.setVisible(false);
        resultOverlay.setVisible(false);
        if (activeGame != null) {
            TestDriveGame g = activeGame;
            activeGame = null;
            g.dispose();
            gameHost.getChildren().remove(g);
        }
        closeModal();
    }

    @FXML private void buyFromGame() {
        Vehicle car = gameCar;
        closeGame();
        openCheckoutModal(car);
    }

    // =============================================================== CHECKOUT & PROMO (OVERLOADING)

    private void openCheckoutModal(Vehicle car) {
        if (activeCustomer == null) return;
        pendingCheckoutCar = car;
        txtPromoCode.clear();
        lblCheckoutCar.setText(car.getFullName() + " (" + car.getCategory().getPillLabel() + ")");
        lblCheckoutPromoStatus.setText("Masukkan kode promo untuk mendapatkan potongan tambahan.");
        updateCheckoutPreview(null);

        modalOverlay.setVisible(true);
        modalBox.setVisible(false);
        receiptBox.setVisible(false);
        gameBox.setVisible(false);
        checkoutBox.setVisible(true);
    }

    @FXML
    private void applyPromoPreview() {
        updateCheckoutPreview(txtPromoCode.getText());
    }

    private void updateCheckoutPreview(String rawPromo) {
        if (pendingCheckoutCar == null || activeCustomer == null) return;
        try {
            PaymentBreakdown b = activeCustomer.previewPurchase(pendingCheckoutCar, rawPromo);
            applyBreakdownToCheckoutLabels(b);
            if (b.hasPromo()) {
                lblCheckoutPromoStatus.setText("Promo " + b.getPromoCodeUsed()
                        + " aktif: potongan ekstra Rp " + String.format("%,.0f", b.getPromoDiscount()));
            } else {
                lblCheckoutPromoStatus.setText("Masukkan kode promo untuk mendapatkan potongan tambahan.");
            }
        } catch (DealershipException ex) {
            // Reset rincian harga kembali ke harga tanpa promo agar total di layar tidak basi
            try {
                applyBreakdownToCheckoutLabels(activeCustomer.previewPurchase(pendingCheckoutCar, null));
            } catch (DealershipException ignored) {
                // Tidak terjadi karena promo null
            }
            lblCheckoutPromoStatus.setText("✕ " + ex.getMessage());
            showToast(ex.getMessage(), true);
        }
    }

    private void applyBreakdownToCheckoutLabels(PaymentBreakdown b) {
        lblCheckoutOtr.setText(String.format("Rp %,.0f", b.getBasePrice()));
        lblCheckoutTierDisc.setText(String.format("-Rp %,.0f", b.getTierDiscount()));
        boolean hasPromo = b.hasPromo();
        checkoutPromoRow.setVisible(hasPromo);
        checkoutPromoRow.setManaged(hasPromo);
        if (hasPromo) {
            lblCheckoutPromoLabel.setText("Promo (" + b.getPromoCodeUsed() + ")");
            lblCheckoutPromoDisc.setText(String.format("-Rp %,.0f", b.getPromoDiscount()));
        }
        lblCheckoutTaxLabel.setText("Pajak (" + ITaxable.formatRate(b.getTaxRate()) + ")");
        lblCheckoutTax.setText(String.format("+Rp %,.0f", b.getTaxAmount()));
        lblCheckoutTotal.setText(String.format("Rp %,.0f", b.getFinalTotal()));
    }

    @FXML
    private void confirmCheckout() {
        if (pendingCheckoutCar == null || activeCustomer == null) return;
        Vehicle car = pendingCheckoutCar;
        String promo = txtPromoCode.getText().trim();
        checkoutBox.setVisible(false);

        showModalAnimasi("Memvalidasi rekening & memproses transaksi...", "Memproses Pembelian", () -> {
            try {
                Transaction tx = promo.isEmpty()
                        ? dealershipService.purchaseVehicle(activeCustomer, car)
                        : dealershipService.purchaseVehicle(activeCustomer, car, promo);
                String receipt = TransactionReceipt.generateReceipt(activeCustomer, car, tx);
                refreshSessionViewsAfterTransaction();
                modalBox.setVisible(false);
                txtReceiptContent.setText(receipt);
                receiptBox.setVisible(true);
            } catch (DealershipException ex) {
                closeModal();
                showToast("Transaksi ditolak: " + ex.getMessage().replace("\n", " "), true);
            }
        });
    }

    // =============================================================== SERVIS, TRADE-IN, REWARDS

    private void updateServicePreview() {
        ServicePackage pkg = comboServicePackage.getValue();
        if (pkg != null) {
            lblServisPackageBenefit.setText(pkg.getExtraBenefit());
        }
        int idx = listServis.getSelectionModel().getSelectedIndex();
        if (activeCustomer != null && idx >= 0 && idx < activeCustomer.getGarageSize()) {
            Vehicle v = activeCustomer.getGarageVehicles().get(idx);
            double cost = v.calculateServiceCost(pkg);
            lblBiayaServis.setText(String.format("Rp %,.0f", cost));
            lblServisChecklist.setText(v.getServiceChecklist());
        } else {
            lblBiayaServis.setText("Rp 0");
            lblServisChecklist.setText("Pilih kendaraan di sebelah kiri untuk melihat rincian inspeksi sesuai tipe penggeraknya.");
        }
    }

    @FXML
    private void prosesServis() {
        if (activeCustomer == null) return;
        int idx = listServis.getSelectionModel().getSelectedIndex();
        if (idx < 0 || idx >= activeCustomer.getGarageSize()) {
            showToast("Pilih kendaraan yang ingin diservis", true);
            return;
        }
        Vehicle selected = activeCustomer.getGarageVehicles().get(idx);
        ServicePackage pkg = comboServicePackage.getValue() != null
                ? comboServicePackage.getValue() : ServicePackage.STANDARD;
        try {
            dealershipService.serviceVehicle(activeCustomer, selected, pkg);
            refreshSessionViewsAfterTransaction();
            showToast("Servis " + pkg.getDisplayName() + " berhasil untuk " + selected.getModel(), false);
        } catch (DealershipException ex) {
            showToast(ex.getMessage(), true);
        }
    }

    private void updateTradeInPreview() {
        int idx = listTradeIn.getSelectionModel().getSelectedIndex();
        if (activeCustomer != null && idx >= 0 && idx < activeCustomer.getGarageSize()) {
            Vehicle v = activeCustomer.getGarageVehicles().get(idx);
            lblHargaJual.setText(String.format("Rp %,.0f", v.calculateTradeInValue()));
            lblTradeInInfo.setText(String.format("Depresiasi %s: %.0f%% dari harga OTR Rp %,.0f.",
                    v.getCategory().getDisplayName(), v.getDepreciationRate() * 100, v.getPrice()));
        } else {
            lblHargaJual.setText("Rp 0");
            lblTradeInInfo.setText("Pilih kendaraan di sebelah kiri untuk melihat estimasi nilai jual kembali.");
        }
    }

    @FXML
    private void prosesTradeIn() {
        if (activeCustomer == null) return;
        int idx = listTradeIn.getSelectionModel().getSelectedIndex();
        if (idx < 0) {
            showToast("Pilih kendaraan yang ingin dijual", true);
            return;
        }
        try {
            Transaction tx = dealershipService.tradeInVehicle(activeCustomer, idx);
            refreshSessionViewsAfterTransaction();
            lblHargaJual.setText("Rp 0");
            showToast("Trade-In sukses: +Rp " + String.format("%,.0f", tx.getAmount()), false);
        } catch (DealershipException ex) {
            showToast(ex.getMessage(), true);
        }
    }

    @FXML
    private void klaimReward() {
        if (activeCustomer == null) return;
        try {
            Transaction tx = dealershipService.claimDailyReward(activeCustomer);
            lblTierReward.setText("Sudah diklaim · Rp " + String.format("%,.0f", tx.getAmount()));
            if (!lblTierReward.getStyleClass().contains("pill-success")) {
                lblTierReward.getStyleClass().add("pill-success");
            }
            btnKlaimReward.setDisable(true);
            btnKlaimReward.setText("Sudah Diklaim");
            refreshSessionViewsAfterTransaction();
            showToast("Bonus VIP Rp " + String.format("%,.0f", tx.getAmount()) + " ditambahkan ke saldo", false);
        } catch (DealershipException ex) {
            showToast(ex.getMessage(), true);
        }
    }

    // =============================================================== DEALER ADMIN OPERATIONS

    private void quickRestockFromShowroom(Vehicle car) {
        if (activeAdmin == null) return;
        try {
            dealershipService.restockVehicle(activeAdmin, car, 1);
            refreshSessionViewsAfterTransaction();
            showToast("Restock +1 unit " + car.getFullName() + " berhasil", false);
        } catch (DealershipException ex) {
            showToast(ex.getMessage(), true);
        }
    }

    @FXML private void adminRestockOne() { restockSelectedAdminVehicle(1); }

    @FXML private void adminRestockFive() { restockSelectedAdminVehicle(5); }

    private void restockSelectedAdminVehicle(int qty) {
        if (activeAdmin == null) return;
        int idx = listAdminInventory.getSelectionModel().getSelectedIndex();
        List<Vehicle> all = dealershipService.getCatalog();
        if (idx < 0 || idx >= all.size()) {
            showToast("Pilih kendaraan di daftar inventaris terlebih dahulu", true);
            return;
        }
        Vehicle selected = all.get(idx);
        try {
            dealershipService.restockVehicle(activeAdmin, selected, qty);
            refreshSessionViewsAfterTransaction();
            showToast("Stok " + selected.getFullName() + " bertambah +" + qty + " unit", false);
        } catch (DealershipException ex) {
            showToast(ex.getMessage(), true);
        }
    }

    @FXML
    private void adminAddVehicle() {
        if (activeAdmin == null) return;
        try {
            VehicleCategory category = comboAdminCategory.getValue();
            String brand = txtAdminBrand.getText().trim();
            String model = txtAdminModel.getText().trim();
            double price = Double.parseDouble(txtAdminPrice.getText().trim());
            int stock = Integer.parseInt(txtAdminStock.getText().trim());
            String color = txtAdminColor.getText().trim();
            int primarySpec = txtAdminPrimarySpec.getText().trim().isEmpty()
                    ? 0 : Integer.parseInt(txtAdminPrimarySpec.getText().trim());
            int secondarySpec = txtAdminSecondarySpec.getText().trim().isEmpty()
                    ? 0 : Integer.parseInt(txtAdminSecondarySpec.getText().trim());
            String transmission = txtAdminTransmission.getText().trim();

            Vehicle created = VehicleFactory.createByCategory(
                    category, brand, model, price, stock, color, primarySpec, secondarySpec, transmission);
            dealershipService.addNewVehicle(activeAdmin, created);

            txtAdminBrand.clear();
            txtAdminModel.clear();
            txtAdminPrice.clear();
            txtAdminStock.clear();
            txtAdminColor.clear();
            txtAdminPrimarySpec.clear();
            txtAdminSecondarySpec.clear();
            txtAdminTransmission.clear();

            refreshSessionViewsAfterTransaction();
            showToast("Unit baru " + created.getFullName() + " berhasil ditambahkan ke Showroom!", false);
        } catch (NumberFormatException ex) {
            showToast("Pastikan harga, stok, dan angka spesifikasi berupa angka valid", true);
        } catch (IllegalArgumentException | DealershipException ex) {
            showToast(ex.getMessage(), true);
        }
    }

    // =============================================================== NAVIGATION & MODALS

    @FXML private void closeModal() {
        modalOverlay.setVisible(false);
        checkoutBox.setVisible(false);
        modalBox.setVisible(false);
        receiptBox.setVisible(false);
        mainAppPane.setCache(false);
        btnCloseTestDrive.setVisible(false);
        progressBar.setVisible(true);
    }

    @FXML private void navToShowroom() { switchPage(pageShowroom, btnNavShowroom); }
    @FXML private void navToGarasi() { switchPage(pageGarasi, btnNavGarasi); }
    @FXML private void navToServis() { switchPage(pageServis, btnNavServis); }
    @FXML private void navToPajak() { switchPage(pagePajak, btnNavPajak); }
    @FXML private void navToTradeIn() { switchPage(pageTradeIn, btnNavTradeIn); }
    @FXML private void navToRiwayat() { switchPage(pageRiwayat, btnNavRiwayat); }
    @FXML private void navToRewards() { switchPage(pageRewards, btnNavRewards); }
    @FXML private void navToAdmin() { switchPage(pageAdmin, btnNavAdmin); }

    private void switchPage(VBox activePage, Button activeBtn) {
        VBox[] allPages = {pageShowroom, pageGarasi, pageServis, pagePajak,
                pageTradeIn, pageRiwayat, pageRewards, pageAdmin};
        Button[] allBtns = {btnNavShowroom, btnNavGarasi, btnNavServis, btnNavPajak,
                btnNavTradeIn, btnNavRiwayat, btnNavRewards, btnNavAdmin};

        for (int i = 0; i < allPages.length; i++) {
            if (allPages[i] == activePage) {
                allPages[i].setVisible(true);
                allPages[i].setOpacity(0);
                allPages[i].setTranslateY(8);
                FadeTransition ft = new FadeTransition(Duration.millis(220), allPages[i]);
                ft.setToValue(1);
                TranslateTransition tt = new TranslateTransition(Duration.millis(220), allPages[i]);
                tt.setToY(0);
                new ParallelTransition(ft, tt).play();
                if (!allBtns[i].getStyleClass().contains("active")) allBtns[i].getStyleClass().add("active");
            } else {
                allPages[i].setVisible(false);
                allBtns[i].getStyleClass().remove("active");
            }
        }
    }

    private void showModalAnimasi(String processText, String titleText, Runnable onFinish) {
        modalOverlay.setVisible(true);
        modalBox.setVisible(true);
        checkoutBox.setVisible(false);
        receiptBox.setVisible(false);
        gameBox.setVisible(false);
        lblModalTitle.setText(titleText);
        lblModalDesc.setText(processText);
        progressBar.setProgress(0);
        Timeline timeline = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(progressBar.progressProperty(), 0)),
                new KeyFrame(Duration.seconds(1.2), new KeyValue(progressBar.progressProperty(), 1, Interpolator.EASE_BOTH)));
        timeline.setOnFinished(e -> onFinish.run());
        timeline.play();
    }

    // =============================================================== VIEW SYNC

    private void updateSemuaData() {
        refreshSessionViewsAfterTransaction();
        refreshAuditAndAdminViews();
    }

    /**
     * Memperbarui komponen sesi pengguna setelah transaksi.
     * Panel audit dan inventaris admin diperbarui secara otomatis oleh Observer ({@link DealershipEventListener}).
     */
    private void refreshSessionViewsAfterTransaction() {
        if (activeUser == null) return;

        String name = activeUser.getName();
        lblSidebarUser.setText(name);
        lblSidebarAvatar.setText(name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase());
        lblSidebarTier.setText(activeUser.getRoleLabel());

        if (activeCustomer != null) {
            lblSidebarBalanceCaption.setText("SALDO");
            lblSidebarSaldo.setText("Rp " + String.format("%,.0f", activeCustomer.getBankBalance()));
            syncRewardStatusUi();
        } else if (activeAdmin != null) {
            lblSidebarBalanceCaption.setText("DEPARTEMEN");
            lblSidebarSaldo.setText(activeAdmin.getDepartment());
        }

        renderShowroomCards();
        renderGarasiCards();
        refreshCustomerPortfolioViews();
        updateServicePreview();
        updateTradeInPreview();
    }

    private void syncRewardStatusUi() {
        if (activeCustomer == null) return;
        if (activeCustomer.isDailyRewardClaimed()) {
            lblTierReward.setText("Sudah diklaim · Rp " + String.format("%,.0f", activeCustomer.getDailyRewardAmount()));
            if (!lblTierReward.getStyleClass().contains("pill-success")) {
                lblTierReward.getStyleClass().add("pill-success");
            }
            btnKlaimReward.setDisable(true);
            btnKlaimReward.setText("Sudah Diklaim");
        } else {
            lblTierReward.setText("Siap diklaim: Rp " + String.format("%,.0f", activeCustomer.getDailyRewardAmount()));
            lblTierReward.getStyleClass().remove("pill-success");
            btnKlaimReward.setDisable(false);
            btnKlaimReward.setText("Klaim Bonus");
        }
    }

    private void refreshCustomerPortfolioViews() {
        chartAset.getData().clear();
        listPajak.getItems().clear();
        listServis.getItems().clear();
        listTradeIn.getItems().clear();

        if (activeCustomer == null) {
            lblTotalUnit.setText("0 Unit");
            lblTotalAset.setText("Rp 0");
            lblSummaryPajak.setText("Rp 0");
            lblTotalPajak.setText("Rp 0");
            return;
        }

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        Map<String, Double> assetByModel = new LinkedHashMap<>();
        Map<String, Integer> countByModel = new LinkedHashMap<>();
        for (Vehicle v : activeCustomer.getGarageVehicles()) {
            assetByModel.merge(v.getModel(), v.getPrice(), Double::sum);
            countByModel.merge(v.getModel(), 1, Integer::sum);
            listPajak.getItems().add(String.format("Pajak %-4s  %-20s Rp %,.0f",
                    ITaxable.formatRate(v.getTaxRate()), v.getModel(), v.calculateTax()));
            String item = v.getFullName() + "  [" + v.getCategory().getPillLabel() + "]";
            listServis.getItems().add(item);
            listTradeIn.getItems().add(item);
        }
        for (Map.Entry<String, Double> entry : assetByModel.entrySet()) {
            int qty = countByModel.getOrDefault(entry.getKey(), 1);
            String label = qty > 1 ? entry.getKey() + " (" + qty + "x)" : entry.getKey();
            series.getData().add(new XYChart.Data<>(label, entry.getValue()));
        }
        chartAset.getData().add(series);

        double totalAset = activeCustomer.getTotalAssetValue();
        double totalPajak = activeCustomer.getTotalEstimatedTax();

        lblTotalUnit.setText(activeCustomer.getGarageSize() + " Unit");
        lblTotalAset.setText("Rp " + String.format("%,.0f", totalAset));
        lblSummaryPajak.setText("Rp " + String.format("%,.0f", totalPajak));
        lblTotalPajak.setText("Rp " + String.format("%,.0f", totalPajak));
    }

    private void refreshAuditAndAdminViews() {
        listRiwayat.getItems().clear();
        for (Transaction tx : dealershipService.getAuditLogService().getHistoryNewestFirst()) {
            listRiwayat.getItems().add(tx.toFormattedLogLine());
        }

        lblAdminTotalModels.setText(dealershipService.getCatalogCount() + " Model");
        lblAdminTotalStock.setText(dealershipService.getTotalPhysicalStock() + " Unit");
        lblAdminTotalRevenue.setText(String.format("Rp %,.0f",
                dealershipService.getAuditLogService().getTotalDealershipRevenue()));

        listAdminInventory.getItems().clear();
        for (Vehicle v : dealershipService.getCatalog()) {
            listAdminInventory.getItems().add(v.toString());
        }
    }

    private void showToast(String message, boolean isError) {
        lblToast.setText((isError ? "✕  " : "✓  ") + message);
        toastPane.setStyle(isError ? "-fx-background-color: #dc2626;" : "-fx-background-color: #0f172a;");
        if (toastAnim != null) toastAnim.stop();
        TranslateTransition slideDown = new TranslateTransition(Duration.millis(300), toastPane);
        slideDown.setToY(0);
        slideDown.setInterpolator(Interpolator.EASE_OUT);
        TranslateTransition slideUp = new TranslateTransition(Duration.millis(300), toastPane);
        slideUp.setToY(-120);
        slideUp.setInterpolator(Interpolator.EASE_IN);
        toastAnim = new SequentialTransition(slideDown, new PauseTransition(Duration.seconds(2.8)), slideUp);
        toastAnim.play();
    }
}
