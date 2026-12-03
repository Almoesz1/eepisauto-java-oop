package eepisauto.model.vehicle;

/**
 * Enum 6 kategori kendaraan yang membawa metadata tampilan UI dan deskripsi berkendara.
 * Menghapus ketergantungan pada pengecekan {@code instanceof} di lapisan Controller.
 * <p>
 * Konsep OOP: <b>Rich Enum Types</b> &amp; <b>Polymorphism</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.1
 */
public enum VehicleCategory {

    ELECTRIC(
            "ELECTRIC",
            "Listrik Murni (EV)",
            "car-img-ev",
            "car-brand-ev",
            "pill-ev",
            "Mode EV: akselerasi instan tanpa emisi"),

    GASOLINE(
            "GASOLINE",
            "Bensin (ICE)",
            "car-img-gas",
            "car-brand-gas",
            "pill-gas",
            "Mode Bensin: top speed lebih tinggi"),

    HYBRID(
            "HYBRID",
            "Plug-in Hybrid (PHEV)",
            "car-img-hybrid",
            "car-brand-hybrid",
            "pill-hybrid",
            "Mode Hybrid: torsi EV + performa mesin bensin"),

    DIESEL(
            "DIESEL",
            "Turbo Diesel (4x4)",
            "car-img-diesel",
            "car-brand-diesel",
            "pill-diesel",
            "Mode Diesel: torsi besar & jelajah segala medan"),

    HYDROGEN(
            "HYDROGEN",
            "Hidrogen (FCEV)",
            "car-img-hydrogen",
            "car-brand-hydrogen",
            "pill-hydrogen",
            "Mode Hidrogen: nol emisi uap air & isi cepat 5 menit"),

    SUPERCAR(
            "SUPERCAR",
            "Supercar (Track)",
            "car-img-supercar",
            "car-brand-supercar",
            "pill-supercar",
            "Mode Track: akselerasi brutal & top speed sirkuit");

    private final String pillLabel;
    private final String displayName;
    private final String cardImageStyleClass;
    private final String brandStyleClass;
    private final String pillStyleClass;
    private final String testDriveSubtitle;

    VehicleCategory(
            String pillLabel,
            String displayName,
            String cardImageStyleClass,
            String brandStyleClass,
            String pillStyleClass,
            String testDriveSubtitle) {
        this.pillLabel = pillLabel;
        this.displayName = displayName;
        this.cardImageStyleClass = cardImageStyleClass;
        this.brandStyleClass = brandStyleClass;
        this.pillStyleClass = pillStyleClass;
        this.testDriveSubtitle = testDriveSubtitle;
    }

    public String getPillLabel() {
        return pillLabel;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getCardImageStyleClass() {
        return cardImageStyleClass;
    }

    public String getBrandStyleClass() {
        return brandStyleClass;
    }

    public String getPillStyleClass() {
        return pillStyleClass;
    }

    public String getTestDriveSubtitle() {
        return testDriveSubtitle;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
