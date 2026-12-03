package eepisauto.exception;

/**
 * Exception khusus ketika pelanggan mencoba membeli unit kendaraan yang stok fisiknya habis.
 * <p>
 * Konsep OOP: <b>Inheritance (Exception Hierarchy)</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.0
 */
public class OutOfStockException extends DealershipException {

    private final String vehicleName;

    /**
     * Mengonstruksi exception stok habis untuk nama kendaraan tertentu.
     *
     * @param vehicleName merek dan model kendaraan yang habis
     */
    public OutOfStockException(String vehicleName) {
        super("Stok " + vehicleName + " sedang kosong!");
        this.vehicleName = vehicleName;
    }

    public String getVehicleName() {
        return vehicleName;
    }
}
