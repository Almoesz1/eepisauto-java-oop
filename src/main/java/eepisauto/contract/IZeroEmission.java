package eepisauto.contract;

/**
 * Kontrak khusus kendaraan tanpa emisi gas buang (Zero-Emission Vehicle / ZEV),
 * diimplementasikan oleh {@code ElectricCar} (BEV) dan {@code HydrogenCar} (FCEV).
 * <p>
 * Konsep OOP: <b>Interface Segregation</b> &amp; <b>Polymorphism</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.1
 */
public interface IZeroEmission {

    /**
     * Emisi karbon langsung knalpot (selalu 0.0 g/km untuk ZEV).
     *
     * @return emisi CO2 dalam gram per kilometer
     */
    default double getCo2GramsPerKm() {
        return 0.0;
    }

    /**
     * Mengembalikan label sertifikasi ramah lingkungan kendaraan.
     *
     * @return teks badge nol emisi
     */
    String getZeroEmissionBadge();
}
