package eepisauto.model.vehicle;

import java.util.Objects;

/**
 * Komponen paket baterai listrik imutabel yang dikomposisikan pada {@link ElectricCar} dan {@link HybridCar}.
 * <p>
 * Konsep OOP: <b>Composition (Strong Has-A)</b> &amp; <b>Immutability</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.0
 */
public final class BatteryPack {

    private final int capacityKwh;
    private final int rangeKm;

    public BatteryPack(int capacityKwh, int rangeKm) {
        if (capacityKwh <= 0) {
            throw new IllegalArgumentException("Kapasitas baterai (kWh) harus lebih besar dari 0.");
        }
        if (rangeKm <= 0) {
            throw new IllegalArgumentException("Jarak tempuh (km) harus lebih besar dari 0.");
        }
        this.capacityKwh = capacityKwh;
        this.rangeKm = rangeKm;
    }

    public int getCapacityKwh() {
        return capacityKwh;
    }

    public int getRangeKm() {
        return rangeKm;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof BatteryPack)) return false;
        BatteryPack that = (BatteryPack) o;
        return capacityKwh == that.capacityKwh && rangeKm == that.rangeKm;
    }

    @Override
    public int hashCode() {
        return Objects.hash(capacityKwh, rangeKm);
    }

    @Override
    public String toString() {
        return capacityKwh + " kWh | Jarak: " + rangeKm + " km";
    }
}
