package eepisauto.model.user;

import eepisauto.exception.DealershipException;
import eepisauto.exception.InvalidTransactionException;
import eepisauto.model.finance.Transaction;
import eepisauto.model.finance.TransactionType;
import eepisauto.model.vehicle.Vehicle;

/**
 * Cabang turunan kedua dari {@link User} yang merepresentasikan Staf / Admin Dealer.
 * Memiliki wewenang operasional untuk menambah stok fisik (restock) dan mendaftarkan unit baru ke showroom.
 * <p>
 * Konsep OOP: <b>Hierarchical Inheritance</b>, <b>Constructor Overloading</b>, &amp; <b>Association</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.0
 */
public class DealerAdmin extends User {

    private final String department;

    /**
     * Overloaded constructor dengan departemen default "Showroom Operations".
     */
    public DealerAdmin(String id, String name) {
        this(id, name, "Showroom Operations");
    }

    public DealerAdmin(String id, String name, String department) {
        super(id, name);
        this.department = (department == null || department.trim().isEmpty())
                ? "Showroom Operations"
                : department.trim();
    }

    public String getDepartment() {
        return department;
    }

    @Override
    public String getRoleLabel() {
        return "Dealer Admin";
    }

    /**
     * Menambahkan stok fisik kendaraan dan mengembalikan log audit restock.
     *
     * @param vehicle kendaraan target
     * @param quantity jumlah unit yang ditambahkan
     * @return rekaman transaksi restock
     * @throws DealershipException jika kendaraan null atau jumlah tidak valid
     */
    public Transaction restockVehicle(Vehicle vehicle, int quantity) throws DealershipException {
        if (vehicle == null) {
            throw new InvalidTransactionException("Pilih kendaraan yang ingin di-restock.");
        }
        vehicle.restock(quantity);
        return new Transaction(
                TransactionType.RESTOCK,
                getName(),
                "Restock +" + quantity + " unit " + vehicle.getFullName() + " (Stok kini: " + vehicle.getStock() + ")",
                0.0);
    }

    @Override
    public void displayProfile() {
        System.out.println("Login: Dealer Admin [" + getName() + " - " + department + "]");
    }
}
