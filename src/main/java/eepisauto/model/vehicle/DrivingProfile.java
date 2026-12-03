package eepisauto.model.vehicle;

import java.util.Objects;

/**
 * Value object imutabel yang menyimpan parameter fisika dan visual simulasi Test Drive
 * tanpa bergantung pada pustaka UI JavaFX (menjaga kemurnian lapisan Model).
 * <p>
 * Konsep OOP: <b>Composition</b> &amp; <b>Immutability</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.0
 */
public final class DrivingProfile {

    private final double acceleration;
    private final double maxSpeed;
    private final String bodyHexColor;
    private final boolean electricAccent;
    private final String hudModeLabel;
    private final String hudTraitLabel;

    public DrivingProfile(
            double acceleration,
            double maxSpeed,
            String bodyHexColor,
            boolean electricAccent,
            String hudModeLabel,
            String hudTraitLabel) {
        if (acceleration <= 0 || maxSpeed <= 0) {
            throw new IllegalArgumentException("Akselerasi dan kecepatan maksimal harus bernilai positif.");
        }
        this.acceleration = acceleration;
        this.maxSpeed = maxSpeed;
        this.bodyHexColor = Objects.requireNonNull(bodyHexColor, "Warna bodi tidak boleh null");
        this.electricAccent = electricAccent;
        this.hudModeLabel = Objects.requireNonNull(hudModeLabel, "Label mode HUD tidak boleh null");
        this.hudTraitLabel = Objects.requireNonNull(hudTraitLabel, "Label karakter HUD tidak boleh null");
    }

    public double getAcceleration() {
        return acceleration;
    }

    public double getMaxSpeed() {
        return maxSpeed;
    }

    public String getBodyHexColor() {
        return bodyHexColor;
    }

    public boolean hasElectricAccent() {
        return electricAccent;
    }

    public String getHudModeLabel() {
        return hudModeLabel;
    }

    public String getHudTraitLabel() {
        return hudTraitLabel;
    }
}
