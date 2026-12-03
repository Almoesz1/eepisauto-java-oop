package eepisauto.service;

import eepisauto.exception.DealershipException;
import eepisauto.exception.InvalidTransactionException;
import eepisauto.model.finance.ServicePackage;
import eepisauto.model.finance.Transaction;
import eepisauto.model.finance.TransactionType;
import eepisauto.model.user.Customer;
import eepisauto.model.user.DealerAdmin;
import eepisauto.model.vehicle.Vehicle;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Layanan orkestrasi domain utama (Service Layer) yang memisahkan logika bisnis dari JavaFX Controller.
 * Mengagregasi {@link VehicleInventory}, {@link AuditLogService}, dan daftar {@link DealershipEventListener}.
 * <p>
 * Konsep OOP: <b>Aggregation</b>, <b>Observer Pattern</b>, <b>Method Overloading</b>,
 * &amp; <b>Separation of Concerns</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.0
 */
public class DealershipService {

    private final VehicleInventory<Vehicle> inventory;
    private final AuditLogService auditLogService;
    private final List<DealershipEventListener> listeners = new ArrayList<>();

    /**
     * Konstruktor default yang mengisi katalog showroom standar dari {@link VehicleFactory}.
     */
    public DealershipService() {
        this(VehicleFactory.createDefaultCatalog());
    }

    /**
     * Overloaded constructor yang menerima daftar katalog kustom (berguna untuk Dependency Injection &amp; Unit Test).
     *
     * @param initialCatalog daftar kendaraan awal
     */
    public DealershipService(List<Vehicle> initialCatalog) {
        this.inventory = new VehicleInventory<>();
        if (initialCatalog != null) {
            initialCatalog.forEach(this.inventory::add);
        }
        this.auditLogService = new AuditLogService();
        addEventListener(this.auditLogService);
    }

    public VehicleInventory<Vehicle> getInventory() {
        return inventory;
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
     */
    public Transaction purchaseVehicle(Customer customer, Vehicle vehicle, String promoCode) throws DealershipException {
        Objects.requireNonNull(customer, "Customer tidak boleh null");
        Transaction tx = (promoCode == null || promoCode.trim().isEmpty())
                ? customer.buyVehicle(vehicle)
                : customer.buyVehicle(vehicle, promoCode);
        notifyListeners(tx);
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
        inventory.add(newVehicle);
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
