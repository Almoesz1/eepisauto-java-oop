package eepisauto.model.vehicle;

import java.util.Objects;

/**
 * Komponen sel bahan bakar hidrogen (Hydrogen Fuel Cell Stack) imutabel untuk {@link HydrogenCar}.
 * <p>
 * Konsep OOP: <b>Composition (Strong Has-A)</b> &amp; <b>Immutability</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.1
 */
public final class FuelCellStack {

    private final double tankCapacityKg;
    private final int rangeKm;
    private final int refuelMinutes;

    public FuelCellStack(double tankCapacityKg, int rangeKm, int refuelMinutes) {
        if (tankCapacityKg <= 0) {
            throw new IllegalArgumentException("Kapasitas tangki hidrogen (kg) harus lebih besar dari 0.");
        }
        if (rangeKm <= 0) {
            throw new IllegalArgumentException("Jarak tempuh FCEV (km) harus lebih besar dari 0.");
        }
        if (refuelMinutes <= 0) {
            throw new IllegalArgumentException("Waktu pengisian hidrogen harus lebih besar dari 0.");
        }
        this.tankCapacityKg = tankCapacityKg;
        this.rangeKm = rangeKm;
        this.refuelMinutes = refuelMinutes;
    }

    /**
     * Overloaded constructor dengan waktu pengisian hidrogen default 5 menit.
     */
    public FuelCellStack(double tankCapacityKg, int rangeKm) {
        this(tankCapacityKg, rangeKm, 5);
    }

    public double getTankCapacityKg() {
        return tankCapacityKg;
    }

    public int getRangeKm() {
        return rangeKm;
    }

    public int getRefuelMinutes() {
        return refuelMinutes;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FuelCellStack)) return false;
        FuelCellStack that = (FuelCellStack) o;
        return Double.compare(that.tankCapacityKg, tankCapacityKg) == 0
                && rangeKm == that.rangeKm
                && refuelMinutes == that.refuelMinutes;
    }

    @Override
    public int hashCode() {
        return Objects.hash(tankCapacityKg, rangeKm, refuelMinutes);
    }

    @Override
    public String toString() {
        return String.format("%.1f kg H2 | Jarak: %d km | Isi ~%d mnt", tankCapacityKg, rangeKm, refuelMinutes);
    }
}
