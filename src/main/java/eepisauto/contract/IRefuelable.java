package eepisauto.contract;

import eepisauto.model.vehicle.CombustionEngine;

/**
 * Kontrak khusus kendaraan bermesin pembakaran dalam yang mendukung pengisian bahan bakar (Gas &amp; Hybrid).
 * <p>
 * Konsep OOP: <b>Interface Segregation</b> &amp; <b>Multiple Interface Implementation</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.0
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
     *
     * @return teks informasi pengisian bahan bakar
     */
    default String getRefuelInfo() {
        CombustionEngine engine = getCombustionEngine();
        return "RON 98 · " + engine.getDisplacementCc() + "cc (" + engine.getTransmission() + ")";
    }
}
