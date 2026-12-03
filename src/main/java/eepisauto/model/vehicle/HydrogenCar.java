package eepisauto.model.vehicle;

import eepisauto.contract.IZeroEmission;
import java.util.Objects;

/**
 * Subclass konkret Kendaraan Hidrogen (Fuel-Cell Electric Vehicle / FCEV) yang hanya menghasilkan uap air (H2O).
 * Mengomposisikan {@link FuelCellStack} dan mengimplementasikan {@link IZeroEmission}.
 * Mendapatkan insentif pajak terendah (3%) untuk mendukung energi hijau masa depan.
 * <p>
 * Konsep OOP: <b>Inheritance</b>, <b>Composition</b>, <b>Interface Realization</b>, &amp; <b>Polymorphism</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.1
 */
public class HydrogenCar extends Vehicle implements IZeroEmission {

    private static final DrivingProfile HYDROGEN_PROFILE = new DrivingProfile(
            40.0, 660.0, "#0284c7", true, "MODE FCEV", "Nol emisi H2O");

    private final FuelCellStack fuelCellStack;

    public HydrogenCar(
            String brand,
            String model,
            double price,
            int stock,
            String color,
            double tankCapacityKg,
            int rangeKm) {
        this(brand, model, price, stock, color, new FuelCellStack(tankCapacityKg, rangeKm));
    }

    public HydrogenCar(
            String brand,
            String model,
            double price,
            int stock,
            String color,
            FuelCellStack fuelCellStack) {
        super(brand, model, price, stock, color, HYDROGEN_PROFILE);
        this.fuelCellStack = Objects.requireNonNull(fuelCellStack, "FuelCellStack tidak boleh null");
    }

    @Override
    public VehicleCategory getCategory() {
        return VehicleCategory.HYDROGEN;
    }

    @Override
    public double getTaxRate() {
        return 0.03; // Insentif pajak khusus energi hidrogen nol emisi (3%)
    }

    @Override
    public double calculateBaseServiceCost() {
        return 2_200_000.0;
    }

    @Override
    public String getServiceChecklist() {
        return "Inspeksi membran fuel-cell H2, uji katup tangki karbon 700 bar ("
                + String.format("%.1f kg", fuelCellStack.getTankCapacityKg())
                + "), filter udara katoda, & kalibrasi sistem pendingin.";
    }

    @Override
    public double getDepreciationRate() {
        return 0.24;
    }

    @Override
    public String testDrive() {
        return "💧⚡ H2-WHOOSH! Meluncur halus bertenaga sel hidrogen — hanya menghasilkan uap air murni!";
    }

    @Override
    public String getSpecs() {
        return "Hidrogen (FCEV) | " + fuelCellStack;
    }

    public FuelCellStack getFuelCellStack() {
        return fuelCellStack;
    }

    @Override
    public String getZeroEmissionBadge() {
        return "Zero-Emission FCEV (H2O Vapor Only · 0 g CO2/km)";
    }
}
