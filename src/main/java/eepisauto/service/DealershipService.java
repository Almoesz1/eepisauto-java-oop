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

    public AuditLogService getAuditLogService() {
        return auditLogService;
    }

    public void addEventListener(DealershipEventListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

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
     */
    public Transaction purchaseVehicle(Customer customer, Vehicle vehicle) throws DealershipException {
        return purchaseVehicle(customer, vehicle, null);
    }

    /**
     * Menjalankan pembelian kendaraan dengan kode promo opsional dan memberitahu seluruh Observer.
     * Jika pelanggan berhak atas cashback (seperti Gold VVIP), catatan cashback turut diaudit.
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
     */
    public Transaction serviceVehicle(Customer customer, Vehicle vehicle) throws DealershipException {
        return serviceVehicle(customer, vehicle, ServicePackage.STANDARD);
    }

    public Transaction serviceVehicle(Customer customer, Vehicle vehicle, ServicePackage pkg) throws DealershipException {
        Objects.requireNonNull(customer, "Customer tidak boleh null");
        Transaction tx = customer.serviceVehicle(vehicle, pkg);
        notifyListeners(tx);
        return tx;
    }

    public Transaction tradeInVehicle(Customer customer, int garageIndex) throws DealershipException {
        Objects.requireNonNull(customer, "Customer tidak boleh null");
        Transaction tx = customer.tradeInVehicle(garageIndex);
        notifyListeners(tx);
        return tx;
    }

    public Transaction claimDailyReward(Customer customer) throws DealershipException {
        Objects.requireNonNull(customer, "Customer tidak boleh null");
        Transaction tx = customer.claimDailyReward();
        notifyListeners(tx);
        return tx;
    }

    public Transaction awardTestDriveCoins(Customer customer, Vehicle vehicle, int coins) throws DealershipException {
        if (coins <= 0) {
            throw new InvalidTransactionException("Jumlah koin bonus harus lebih besar dari 0.");
        }
        return awardTestDriveBonus(customer, vehicle, coins * TEST_DRIVE_REWARD_PER_COIN);
    }

    public Transaction awardTestDriveBonus(Customer customer, Vehicle vehicle, double bonus) throws DealershipException {
        Objects.requireNonNull(customer, "Customer tidak boleh null");
        Transaction tx = customer.creditTestDriveBonus(vehicle, bonus);
        notifyListeners(tx);
        return tx;
    }

    /**
     * Operasi khusus {@link DealerAdmin}: menambah stok unit showroom.
     */
    public Transaction restockVehicle(DealerAdmin admin, Vehicle vehicle, int quantity) throws DealershipException {
        Objects.requireNonNull(admin, "DealerAdmin tidak boleh null");
        Transaction tx = admin.restockVehicle(vehicle, quantity);
        notifyListeners(tx);
        return tx;
    }

    /**
     * Operasi khusus {@link DealerAdmin}: menambahkan unit kendaraan baru ke katalog showroom.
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
