package eepisauto.model.finance;

/**
 * Enum paket layanan servis berkala dengan faktor pengali biaya dan rincian tambahan.
 * <p>
 * Konsep OOP: <b>Rich Enum Types with Behavior</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.1
 */
public enum ServicePackage {

    STANDARD("Standard Care (1.0x)", 1.0, "Paket servis standar resmi pabrikan & cuci premium."),
    PREMIUM("Premium Care (1.5x)", 1.5, "Mencakup detailing interior, coating ringan, & update ECU/software."),
    FULL_DIAGNOSTIC("Full Diagnostic Pro (2.0x)", 2.0, "Kalibrasi penuh, uji sensor/dyno, & garansi perawatan 6 bulan.");

    private final String displayName;
    private final double costMultiplier;
    private final String extraBenefit;

    ServicePackage(String displayName, double costMultiplier, String extraBenefit) {
        this.displayName = displayName;
        this.costMultiplier = costMultiplier;
        this.extraBenefit = extraBenefit;
    }

    public String getDisplayName() {
        return displayName;
    }

    public double getCostMultiplier() {
        return costMultiplier;
    }

    public String getExtraBenefit() {
        return extraBenefit;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
