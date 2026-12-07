package eepisauto.service;

import eepisauto.exception.DealershipException;
import eepisauto.exception.InvalidTransactionException;
import eepisauto.model.finance.ServicePackage;
import eepisauto.model.finance.Transaction;
import eepisauto.model.finance.TransactionType;
import eepisauto.model.user.Customer;
import eepisauto.model.user.DealerAdmin;
import eepisauto.model.vehicle.Vehicle;
import eepisauto.model.vehicle.VehicleCategory;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * Layanan orkestrasi domain utama (Service Layer) yang memisahkan logika bisnis dari JavaFX Controller.
 * Bergantung pada abstraksi {@link Repository} (Dependency Inversion Principle) serta mengoordinasikan
 * {@link AuditLogService} dan daftar {@link DealershipEventListener} (Observer Pattern).
 * <p>
 * Konsep OOP: <b>Dependency Inversion Principle</b>, <b>Observer Pattern</b>, <b>Method Overloading</b>,
 * &amp; <b>Separation of Concerns</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.1
 */
public class DealershipService {

    /** Nilai bonus saldo untuk setiap koin yang dikumpulkan pada simulasi Test Drive. */
    public static final double TEST_DRIVE_REWARD_PER_COIN = 100_000.0;

    private final Repository<Vehicle> repository;
    private final AuditLogService auditLogService;
    private final List<DealershipEventListener> listeners = new ArrayList<>();

    /**
     * Konstruktor default yang mengisi katalog showroom standar dari {@link VehicleFactory}.
     */
    public DealershipService() {
        this(VehicleFactory.createDefaultCatalog());
    }

    /**
     * Overloaded constructor yang menerima daftar katalog kustom.
     *
     * @param initialCatalog daftar kendaraan awal
     */
    public DealershipService(List<Vehicle> initialCatalog) {
        this(createInventoryFromList(initialCatalog));
    }

    /**
     * Dependency Injection constructor yang bergantung pada abstraksi {@link Repository} (DIP).
     * Memungkinkan penggantian media penyimpanan (memori, CSV, atau SQL) tanpa mengubah logika bisnis.
     *
     * @param repository implementasi repositori kendaraan
     */
    public DealershipService(Repository<Vehicle> repository) {
        this.repository = Objects.requireNonNull(repository, "Repository tidak boleh null");
        this.auditLogService = new AuditLogService();
        addEventListener(this.auditLogService);
    }

    private static VehicleInventory<Vehicle> createInventoryFromList(List<Vehicle> initialCatalog) {
        VehicleInventory<Vehicle> inv = new VehicleInventory<>();
        if (initialCatalog != null) {
            initialCatalog.forEach(inv::add);
        }
        return inv;
    }

    /**
     * Mengembalikan seluruh daftar katalog showroom secara read-only.
     */
    public List<Vehicle> getCatalog() {
        return repository.findAll();
    }

    /**
     * Mengembalikan jumlah model kendaraan yang terdaftar di katalog.
     */
    public int getCatalogCount() {
        return repository.count();
    }

    /**
     * Menghitung total stok fisik seluruh kendaraan yang tersedia di showroom.
     */
    public int getTotalPhysicalStock() {
        return repository.findAll().stream().mapToInt(Vehicle::getStock).sum();
    }

    /**
     * Menyaring dan mengurutkan katalog melalui kontrak {@link Repository#findBy(java.util.function.Predicate)}
     * dan strategi {@link Comparator}.
     */
    public List<Vehicle> queryCatalog(
            String keyword,
            VehicleCategory categoryFilter,
            Double maxPriceExclusive,
            Double minPriceInclusive,
            Comparator<Vehicle> sortStrategy) {
        String normalizedQuery = (keyword == null) ? "" : keyword.trim().toLowerCase();
        List<Vehicle> matched = new ArrayList<>(repository.findBy(v ->
                (normalizedQuery.isEmpty()
                        || v.getBrand().toLowerCase().contains(normalizedQuery)
                        || v.getModel().toLowerCase().contains(normalizedQuery))
                && (categoryFilter == null || v.getCategory() == categoryFilter)
                && (maxPriceExclusive == null || v.getPrice() < maxPriceExclusive)
                && (minPriceInclusive == null || v.getPrice() >= minPriceInclusive)));

        if (sortStrategy != null && sortStrategy != VehicleSortStrategy.DEFAULT) {
            matched.sort(sortStrategy);
        }
        return matched;
    }

    /**
     * Mengembalikan layanan pencatatan audit transaksi ({@link AuditLogService}) yang terhubung ke service ini.
     *
     * @return instance {@link AuditLogService}
     */
    public AuditLogService getAuditLogService() {
        return auditLogService;
    }

    /**
     * Mendaftarkan listener Observer baru untuk menerima notifikasi setiap kali transaksi tercatat.
     *
     * @param listener listener {@link DealershipEventListener} yang didaftarkan (diabaikan jika null/duplikat)
     */
    public void addEventListener(DealershipEventListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    /**
     * Menghapus listener Observer yang sudah terdaftar dari daftar notifikasi transaksi.
     *
     * @param listener listener {@link DealershipEventListener} yang dihapus
     */
    public void removeEventListener(DealershipEventListener listener) {
        listeners.remove(listener);
    }

    private void notifyListeners(Transaction transaction) {
        for (DealershipEventListener listener : new ArrayList<>(listeners)) {
            listener.onTransactionRecorded(transaction);
        }
    }

    /**
     * Method Overloading: membeli kendaraan tanpa kode promo.
     *
     * @param customer pembeli yang melakukan transaksi
     * @param vehicle kendaraan target pembelian
     * @return rekaman {@link Transaction} pembelian yang berhasil dibuat
     * @throws DealershipException jika stok habis, saldo tidak cukup, atau input tidak valid
     */
    public Transaction purchaseVehicle(Customer customer, Vehicle vehicle) throws DealershipException {
        return purchaseVehicle(customer, vehicle, null);
    }

    /**
     * Menjalankan pembelian kendaraan dengan kode promo opsional dan memberitahu seluruh Observer.
     * Jika pelanggan berhak atas cashback (seperti Gold VVIP), catatan cashback turut diaudit.
     *
     * @param customer pembeli yang melakukan transaksi
     * @param vehicle kendaraan target pembelian
     * @param promoCode kode promo opsional (boleh null atau kosong)
     * @return rekaman {@link Transaction} pembelian yang berhasil dibuat
     * @throws DealershipException jika validasi transaksi gagal
     */
    public Transaction purchaseVehicle(Customer customer, Vehicle vehicle, String promoCode) throws DealershipException {
        Objects.requireNonNull(customer, "Customer tidak boleh null");
        Transaction tx = (promoCode == null || promoCode.trim().isEmpty())
                ? customer.buyVehicle(vehicle)
                : customer.buyVehicle(vehicle, promoCode);
        notifyListeners(tx);

        double cashback = customer.calculateCashback(tx.getAmount());
        if (cashback > 0) {
            Transaction cashbackTx = new Transaction(
                    TransactionType.CASHBACK,
                    customer.getName(),
                    "Cashback " + customer.getTierName() + " · " + vehicle.getFullName(),
                    cashback);
            notifyListeners(cashbackTx);
        }
        return tx;
    }

    /**
     * Method Overloading: servis kendaraan dengan paket default {@link ServicePackage#STANDARD}.
     *
     * @param customer pemilik kendaraan
     * @param vehicle kendaraan yang diservis
     * @return rekaman {@link Transaction} layanan servis
     * @throws DealershipException jika validasi kepemilikan atau saldo gagal
     */
    public Transaction serviceVehicle(Customer customer, Vehicle vehicle) throws DealershipException {
        return serviceVehicle(customer, vehicle, ServicePackage.STANDARD);
    }

    /**
     * Menjalankan servis berkala untuk kendaraan milik pelanggan dengan paket servis tertentu dan menyiarkan event ke Observer.
     *
     * @param customer pemilik kendaraan
     * @param vehicle kendaraan yang diservis
     * @param pkg paket servis berkala yang dipilih
     * @return rekaman {@link Transaction} layanan servis
     * @throws DealershipException jika validasi kepemilikan, saldo, atau paket servis gagal
     */
    public Transaction serviceVehicle(Customer customer, Vehicle vehicle, ServicePackage pkg) throws DealershipException {
        Objects.requireNonNull(customer, "Customer tidak boleh null");
        Transaction tx = customer.serviceVehicle(vehicle, pkg);
        notifyListeners(tx);
        return tx;
    }

    /**
     * Menjalankan transaksi trade-in kendaraan di garasi berdasarkan indeks dan mencatatnya ke Observer.
     *
     * @param customer pemilik kendaraan
     * @param garageIndex indeks kendaraan di garasi (berbasis 0)
     * @return rekaman {@link Transaction} hasil trade-in
     * @throws DealershipException jika indeks tidak valid atau kendaraan tidak memenuhi kontrak {@link eepisauto.contract.ITradeable}
     */
    public Transaction tradeInVehicle(Customer customer, int garageIndex) throws DealershipException {
        Objects.requireNonNull(customer, "Customer tidak boleh null");
        Transaction tx = customer.tradeInVehicle(garageIndex);
        notifyListeners(tx);
        return tx;
    }

    /**
     * Mengklaim reward harian VIP pelanggan dan mencatat transaksi reward ke Observer.
     *
     * @param customer pelanggan yang mengklaim reward harian
     * @return rekaman {@link Transaction} klaim reward harian
     * @throws DealershipException jika reward harian sudah pernah diklaim
     */
    public Transaction claimDailyReward(Customer customer) throws DealershipException {
        Objects.requireNonNull(customer, "Customer tidak boleh null");
        Transaction tx = customer.claimDailyReward();
        notifyListeners(tx);
        return tx;
    }

    /**
     * Mengonversi koin yang dikumpulkan pada mini-game Test Drive 2D menjadi bonus saldo rekening pelanggan.
     *
     * @param customer pelanggan peserta Test Drive
     * @param vehicle kendaraan yang diuji coba
     * @param coins jumlah koin yang berhasil dikumpulkan (harus &gt; 0)
     * @return rekaman {@link Transaction} bonus Test Drive
     * @throws DealershipException jika jumlah koin &lt;= 0 atau transaksi tidak valid
     */
    public Transaction awardTestDriveCoins(Customer customer, Vehicle vehicle, int coins) throws DealershipException {
        if (coins <= 0) {
            throw new InvalidTransactionException("Jumlah koin bonus harus lebih besar dari 0.");
        }
        return awardTestDriveBonus(customer, vehicle, coins * TEST_DRIVE_REWARD_PER_COIN);
    }

    /**
     * Mengkreditkan nominal bonus Test Drive ke saldo pelanggan serta menerbitkan event ke Observer.
     *
     * @param customer pelanggan penerima bonus
     * @param vehicle kendaraan yang diuji coba
     * @param bonus nominal bonus dalam rupiah
     * @return rekaman {@link Transaction} bonus Test Drive
     * @throws DealershipException jika nominal bonus tidak valid
     */
    public Transaction awardTestDriveBonus(Customer customer, Vehicle vehicle, double bonus) throws DealershipException {
        Objects.requireNonNull(customer, "Customer tidak boleh null");
        Transaction tx = customer.creditTestDriveBonus(vehicle, bonus);
        notifyListeners(tx);
        return tx;
    }

    /**
     * Operasi khusus {@link DealerAdmin}: menambah stok unit showroom.
     *
     * @param admin staf {@link DealerAdmin} pelaksana restock
     * @param vehicle kendaraan yang ditambah stoknya
     * @param quantity jumlah unit tambahan
     * @return rekaman {@link Transaction} aktivitas restock
     * @throws DealershipException jika parameter restock tidak valid
     */
    public Transaction restockVehicle(DealerAdmin admin, Vehicle vehicle, int quantity) throws DealershipException {
        Objects.requireNonNull(admin, "DealerAdmin tidak boleh null");
        Transaction tx = admin.restockVehicle(vehicle, quantity);
        notifyListeners(tx);
        return tx;
    }

    /**
     * Operasi khusus {@link DealerAdmin}: menambahkan unit kendaraan baru ke katalog showroom.
     *
     * @param admin staf {@link DealerAdmin} penambah unit baru
     * @param newVehicle entitas kendaraan baru yang didaftarkan ke repositori
     * @return rekaman {@link Transaction} penambahan unit baru
     * @throws DealershipException jika unit null atau duplikat di katalog
     */
    public Transaction addNewVehicle(DealerAdmin admin, Vehicle newVehicle) throws DealershipException {
        Objects.requireNonNull(admin, "DealerAdmin tidak boleh null");
        if (newVehicle == null) {
            throw new InvalidTransactionException("Data kendaraan baru tidak valid.");
        }
        if (repository.findAll().contains(newVehicle)) {
            throw new InvalidTransactionException("Unit " + newVehicle.getFullName() + " (" + newVehicle.getColor() + ") sudah ada di katalog.");
        }
        repository.add(newVehicle);
        Transaction tx = new Transaction(
                TransactionType.RESTOCK,
                admin.getName(),
                "Unit Baru: " + newVehicle.getFullName() + " [" + newVehicle.getCategory().getPillLabel()
                        + "] · Stok " + newVehicle.getStock(),
                0.0);
        notifyListeners(tx);
        return tx;
    }
}
