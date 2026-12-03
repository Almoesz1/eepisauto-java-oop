package eepisauto.model.vehicle;

import eepisauto.contract.IRefuelable;
import java.util.Objects;

/**
 * Subclass konkret Kendaraan Turbo Diesel bertorsi besar (SUV &amp; 4x4 tangguh).
 * Mengomposisikan {@link DieselEngine} dan mengimplementasikan {@link IRefuelable}
 * dengan <b>Covariant Return Type</b> pada {@link #getCombustionEngine()}.
 * <p>
 * Konsep OOP: <b>Inheritance</b>, <b>Composition</b>, <b>Liskov Substitution Principle</b>,
 * <b>Covariant Return Type</b>, &amp; <b>Polymorphism</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.1
 */
public class DieselCar extends Vehicle implements IRefuelable {

    private static final DrivingProfile DIESEL_PROFILE = new DrivingProfile(
            33.0, 665.0, "#475569", false, "MODE DIESEL", "Torsi badak 4x4");

    private final DieselEngine dieselEngine;

    public DieselCar(
            String brand,
            String model,
            double price,
            int stock,
            String color,
            int engineCapacityCc,
            int torqueNm,
            String transmission,
            String drivetrain) {
        this(brand, model, price, stock, color,
                new DieselEngine(engineCapacityCc, torqueNm, transmission, drivetrain));
    }

    public DieselCar(
            String brand,
            String model,
            double price,
            int stock,
            String color,
            DieselEngine dieselEngine) {
        super(brand, model, price, stock, color, DIESEL_PROFILE);
        this.dieselEngine = Objects.requireNonNull(dieselEngine, "DieselEngine tidak boleh null");
    }

    @Override
    public VehicleCategory getCategory() {
        return VehicleCategory.DIESEL;
    }

    @Override
    public double getTaxRate() {
        return 0.11; // PPN standar 11%
    }

    @Override
    public double calculateBaseServiceCost() {
        return 2_750_000.0;
    }

    @Override
    public String getServiceChecklist() {
        return "Ganti oli diesel sintetis, filter solar & pembersihan DPF, kalibrasi injektor "
                + dieselEngine.getDisplacementCc() + "cc (" + dieselEngine.getTorqueNm()
                + " Nm), & pelumasan gardan " + dieselEngine.getDrivetrain() + ".";
    }

    @Override
    public double getDepreciationRate() {
        return 0.26; // SUV diesel 4x4 menjaga nilai jual kembali lebih baik (26%)
    }

    @Override
    public String testDrive() {
        return "🚙💨 GRRRUMBLE! Torsi badak " + dieselEngine.getTorqueNm()
                + " Nm melibas segala medan dengan " + dieselEngine.getDrivetrain() + "!";
    }

    @Override
    public String getSpecs() {
        return dieselEngine.toString();
    }

    /**
     * Covariant Return Type: mengembalikan {@link DieselEngine} (subtipe dari {@link CombustionEngine}).
     */
    @Override
    public DieselEngine getCombustionEngine() {
        return dieselEngine;
    }

    @Override
    public String getRefuelInfo() {
        return "Pertamina Dex CN53 · " + dieselEngine.getDisplacementCc() + "cc (" + dieselEngine.getTorqueNm() + " Nm)";
    }
}
