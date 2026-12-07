package eepisauto.model.vehicle;

import eepisauto.contract.IRefuelable;
import java.util.Objects;

/**
 * Subclass konkret Kendaraan Bensin Konvensional (Internal Combustion Engine / ICE).
 * Mengomposisikan {@link CombustionEngine} dan mengimplementasikan {@link IRefuelable}.
 * Dikenakan PPN standar 11%, perawatan mesin lengkap, dan kecepatan puncak tinggi pada Test Drive.
 * <p>
 * Konsep OOP: <b>Inheritance</b>, <b>Composition</b>, <b>Interface Realization</b>,
 * <b>Constructor Overloading</b>, &amp; <b>Polymorphism</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.1
 */
public class GasCar extends Vehicle implements IRefuelable {

    private static final DrivingProfile GAS_PROFILE = new DrivingProfile(
            30.0, 725.0, "#f97316", false, "MODE BENSIN", "Top speed tinggi");

    private final CombustionEngine engine;

    public GasCar(
            String brand,
            String model,
            double price,
            int stock,
            String color,
            int engineCapacityCc,
            String transmission) {
        this(brand, model, price, stock, color, new CombustionEngine(engineCapacityCc, transmission));
    }

    /**
     * Overloaded constructor yang menerima objek {@link CombustionEngine} secara langsung.
     */
    public GasCar(
            String brand,
            String model,
            double price,
            int stock,
            String color,
            CombustionEngine engine) {
        this(brand, model, price, stock, color, engine, GAS_PROFILE);
    }

    /**
     * Konstruktor terproteksi bagi subclass seperti {@link Supercar} untuk menyuntikkan {@link DrivingProfile} khusus.
     */
    protected GasCar(
            String brand,
            String model,
            double price,
            int stock,
            String color,
            CombustionEngine engine,
            DrivingProfile profile) {
        super(brand, model, price, stock, color, profile);
        this.engine = Objects.requireNonNull(engine, "CombustionEngine tidak boleh null");
    }

    @Override
    public VehicleCategory getCategory() {
        return VehicleCategory.GASOLINE;
    }

    @Override
    public double getTaxRate() {
        return 0.11; // PPN standar nasional 11%
    }

    @Override
    public double calculateBaseServiceCost() {
        return 2_500_000.0;
    }

    @Override
    public String getServiceChecklist() {
        return "Ganti oli sintetis penuh, busi & filter udara mesin " + engine.getDisplacementCc()
                + "cc, inspeksi 40 titik, & cuci detailing.";
    }

    @Override
    public double getDepreciationRate() {
        return 0.30; // Depresiasi 30%
    }

    @Override
    public String testDrive() {
        return "🏎️💨 VROOOM! Suara mesin " + engine.getDisplacementCc() + "cc menderu kencang!";
    }

    @Override
    public String getSpecs() {
        return "Bahan Bakar Bensin | " + engine;
    }

    @Override
    public CombustionEngine getCombustionEngine() {
        return engine;
    }

    @Override
    public String getRefuelInfo() {
        return "Bensin RON 98 · " + engine.getDisplacementCc() + "cc (" + engine.getTransmission() + ")";
    }

    public int getEngineCapacity() {
        return engine.getDisplacementCc();
    }

    public String getTransmission() {
        return engine.getTransmission();
    }
}
