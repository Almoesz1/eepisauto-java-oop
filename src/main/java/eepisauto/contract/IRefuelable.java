package eepisauto.contract;

import eepisauto.model.vehicle.CombustionEngine;

/**
 * Kontrak khusus kendaraan bermesin pembakaran dalam yang mendukung pengisian bahan bakar
 * (Bensin, Hybrid, Diesel, dan Supercar).
 * <p>
 * Konsep OOP: <b>Interface Segregation</b> &amp; <b>Multiple Interface Implementation</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.1
 */
public interface IRefuelable {

    /**
     * Mengambil komponen mesin pembakaran dalam yang terkomposisi di dalam kendaraan.
     *
     * @return objek {@link CombustionEngine}
     */
    CombustionEngine getCombustionEngine();

    /**
     * Mengembalikan informasi ringkas spesifikasi bahan bakar dan mesin kendaraan.
     * Subclass dengan jenis bahan bakar khusus (seperti Diesel) dapat melakukan override.
     *
     * @return teks informasi pengisian bahan bakar
     */
    default String getRefuelInfo() {
        CombustionEngine engine = getCombustionEngine();
        return "Bahan Bakar Cair · " + engine.getDisplacementCc() + "cc (" + engine.getTransmission() + ")";
    }
}
