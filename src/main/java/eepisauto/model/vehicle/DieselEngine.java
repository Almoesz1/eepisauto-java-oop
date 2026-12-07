package eepisauto.model.vehicle;

import java.util.Objects;

/**
 * Spesialisasi mesin Turbo Diesel yang mewarisi {@link CombustionEngine} dengan tambahan
 * torsi puncak (Nm) dan konfigurasi penggerak roda (4x4 / AWD).
 * <p>
 * Konsep OOP: <b>Inheritance</b>, <b>Liskov Substitution Principle</b>, &amp; <b>Covariant Return Type</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.1
 */
public final class DieselEngine extends CombustionEngine {

    private final int torqueNm;
    private final String drivetrain;

    public DieselEngine(int displacementCc, int torqueNm, String transmission, String drivetrain) {
        super(displacementCc, transmission);
        if (torqueNm <= 0) {
            throw new IllegalArgumentException("Torsi mesin diesel (Nm) harus lebih besar dari 0.");
        }
        this.torqueNm = torqueNm;
        this.drivetrain = (drivetrain == null || drivetrain.trim().isEmpty()) ? "4WD" : drivetrain.trim();
    }

    public int getTorqueNm() {
        return torqueNm;
    }

    public String getDrivetrain() {
        return drivetrain;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        DieselEngine that = (DieselEngine) o;
        return torqueNm == that.torqueNm && Objects.equals(drivetrain, that.drivetrain);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), torqueNm, drivetrain);
    }

    @Override
    public String toString() {
        return getDisplacementCc() + "cc Turbo Diesel | " + torqueNm + " Nm | " + drivetrain + " " + getTransmission();
    }
}
