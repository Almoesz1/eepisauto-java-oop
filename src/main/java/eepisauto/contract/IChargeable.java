package eepisauto.contract;

import eepisauto.model.vehicle.BatteryPack;

/**
 * Kontrak khusus kendaraan bertenaga baterai yang mendukung pengisian daya listrik (EV &amp; Hybrid).
 * <p>
 * Konsep OOP: <b>Interface Segregation</b> &amp; <b>Multiple Interface Implementation</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.0
 */
public interface IChargeable {

    /**
     * Mengambil komponen paket baterai yang terkomposisi di dalam kendaraan.
     *
     * @return objek {@link BatteryPack}
     */
    BatteryPack getBatteryPack();

    /**
     * Mengembalikan informasi ringkas pengisian daya listrik kendaraan.
     *
     * @return teks informasi charging
     */
    default String getChargingInfo() {
        BatteryPack pack = getBatteryPack();
        return "Fast Charging DC · " + pack.getCapacityKwh() + " kWh (Jarak EV: " + pack.getRangeKm() + " km)";
    }
}
