package eepisauto.model.vehicle;

import java.util.Objects;

/**
 * Komponen mesin pembakaran dalam imutabel yang dikomposisikan pada {@link GasCar}, {@link HybridCar},
 * dan dispesialisasikan oleh {@link DieselEngine} untuk {@link DieselCar}.
 * <p>
 * Konsep OOP: <b>Composition (Strong Has-A)</b>, <b>Immutability</b>, &amp; <b>Liskov Substitution Principle</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.1
 */
public class CombustionEngine {

    private final int displacementCc;
    private final String transmission;

    public CombustionEngine(int displacementCc, String transmission) {
        if (displacementCc <= 0) {
            throw new IllegalArgumentException("Kapasitas mesin (cc) harus lebih besar dari 0.");
        }
        if (transmission == null || transmission.trim().isEmpty()) {
            throw new IllegalArgumentException("Jenis transmisi tidak boleh kosong.");
        }
        this.displacementCc = displacementCc;
        this.transmission = transmission.trim();
    }

    public int getDisplacementCc() {
        return displacementCc;
    }

    public String getTransmission() {
        return transmission;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CombustionEngine that = (CombustionEngine) o;
        return displacementCc == that.displacementCc && Objects.equals(transmission, that.transmission);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), displacementCc, transmission);
    }

    @Override
    public String toString() {
        return displacementCc + "cc | " + transmission;
    }
}
