package eepisauto.model.vehicle;

/**
 * Subclass konkret Supercar berperforma sirkuit yang mewarisi {@link GasCar}
 * (<b>Multi-Level Inheritance</b> pada hierarki kendaraan: {@code Vehicle -> GasCar -> Supercar}).
 * <p>
 * Menambahkan metrik performa trek ({@code topSpeedKmh} &amp; {@code zeroToHundredSec}),
 * tarif pajak barang mewah (15% PPN + PPnBM), perawatan standar sirkuit, serta depresiasi kolektor rendah (18%).
 * <p>
 * Konsep OOP: <b>Multi-Level Inheritance</b>, <b>Method Overriding</b>, &amp; <b>Strict Encapsulation</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.1
 */
public class Supercar extends GasCar {

    private static final DrivingProfile SUPERCAR_PROFILE = new DrivingProfile(
            52.0, 800.0, "#e11d48", false, "MODE TRACK", "Performa Sirkuit");

    private final int topSpeedKmh;
    private final double zeroToHundredSec;

    public Supercar(
            String brand,
            String model,
            double price,
            int stock,
            String color,
            int engineCapacityCc,
            String transmission,
            int topSpeedKmh,
            double zeroToHundredSec) {
        this(brand, model, price, stock, color,
                new CombustionEngine(engineCapacityCc, transmission),
                topSpeedKmh, zeroToHundredSec);
    }

    public Supercar(
            String brand,
            String model,
            double price,
            int stock,
            String color,
            CombustionEngine engine,
            int topSpeedKmh,
            double zeroToHundredSec) {
        super(brand, model, price, stock, color, engine, SUPERCAR_PROFILE);
        if (topSpeedKmh <= 0) {
            throw new IllegalArgumentException("Top speed supercar (km/h) harus lebih besar dari 0.");
        }
        if (zeroToHundredSec <= 0) {
            throw new IllegalArgumentException("Akselerasi 0-100 km/h (detik) harus lebih besar dari 0.");
        }
        this.topSpeedKmh = topSpeedKmh;
        this.zeroToHundredSec = zeroToHundredSec;
    }

    public int getTopSpeedKmh() {
        return topSpeedKmh;
    }

    public double getZeroToHundredSec() {
        return zeroToHundredSec;
    }

    @Override
    public VehicleCategory getCategory() {
        return VehicleCategory.SUPERCAR;
    }

    @Override
    public double getTaxRate() {
        return 0.15; // PPN + PPnBM Supercar Barang Mewah (15%)
    }

    @Override
    public double calculateBaseServiceCost() {
        return 5_500_000.0; // Perawatan eksklusif standar sirkuit
    }

    @Override
    public String getServiceChecklist() {
        return "Servis sirkuit eksklusif: oli racing sintetis, inspeksi rem carbon-ceramic, "
                + "kalibrasi aerodinamika aktif & telemetri ECU mesin " + getEngineCapacity() + "cc.";
    }

    @Override
    public double getDepreciationRate() {
        return 0.18; // Supercar edisi kolektor memiliki depresiasi terendah (18%)
    }

    @Override
    public String testDrive() {
        return String.format("🏁🔥 SCREAMING %dcc! 0-100 km/h dalam %.1f detik menuju %d km/h!",
                getEngineCapacity(), zeroToHundredSec, topSpeedKmh);
    }

    @Override
    public String getSpecs() {
        return String.format("Supercar | %dcc | %s | 0-100: %.1fs | Max %d km/h",
                getEngineCapacity(), getTransmission(), zeroToHundredSec, topSpeedKmh);
    }
}
