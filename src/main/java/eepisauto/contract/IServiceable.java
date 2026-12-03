package eepisauto.contract;

import eepisauto.model.finance.ServicePackage;

/**
 * Kontrak layanan perawatan berkala untuk kendaraan.
 * Memungkinkan setiap jenis kendaraan (EV, Gas, Hybrid) menentukan biaya dasar dan daftar inspeksi uniknya.
 * <p>
 * Konsep OOP: <b>Interface Segregation Principle</b> &amp; <b>Polymorphism</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.0
 */
public interface IServiceable {

    /**
     * Mengembalikan biaya servis dasar (paket standar) dalam rupiah.
     *
     * @return biaya servis dasar
     */
    double calculateBaseServiceCost();

    /**
     * Mengembalikan daftar item inspeksi khusus sesuai teknologi penggerak kendaraan.
     *
     * @return deskripsi rincian servis
     */
    String getServiceChecklist();

    /**
     * Menghitung biaya servis berdasarkan paket servis yang dipilih.
     *
     * @param servicePackage paket layanan servis (jika null menggunakan {@link ServicePackage#STANDARD})
     * @return total biaya servis dalam rupiah
     */
    default double calculateServiceCost(ServicePackage servicePackage) {
        ServicePackage pkg = (servicePackage != null) ? servicePackage : ServicePackage.STANDARD;
        return calculateBaseServiceCost() * pkg.getCostMultiplier();
    }
}
