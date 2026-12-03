package eepisauto.model.vehicle;

import eepisauto.contract.IChargeable;
import eepisauto.contract.IZeroEmission;
import java.util.Objects;

/**
 * Subclass konkret Kendaraan Listrik Murni (Electric Vehicle / EV).
 * Mengomposisikan {@link BatteryPack} dan mengimplementasikan {@link IChargeable} serta {@link IZeroEmission}.
 * Mendapatkan insentif pajak EV 5%, biaya servis lebih hemat, dan torsi instan pada Test Drive.
 * <p>
 * Konsep OOP: <b>Inheritance</b>, <b>Composition</b>, <b>Multiple Interface Implementation</b>,
 * <b>Constructor Overloading</b>, &amp; <b>Polymorphism</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.1
 */
public class ElectricCar extends Vehicle implements IChargeable, IZeroEmission {

    private static final DrivingProfile EV_PROFILE = new DrivingProfile(
            44.0, 645.0, "#6366f1", true, "MODE EV", "Akselerasi instan");

    private final BatteryPack batteryPack;

    public ElectricCar(
            String brand,
            String model,
            double price,
            int stock,
            String color,
            int batteryCapacityKwh,
            int rangeKm) {
        this(brand, model, price, stock, color, new BatteryPack(batteryCapacityKwh, rangeKm));
    }

    /**
     * Overloaded constructor yang menerima objek {@link BatteryPack} secara langsung.
     */
    public ElectricCar(
            String brand,
            String model,
            double price,
            int stock,
            String color,
            BatteryPack batteryPack) {
        super(brand, model, price, stock, color, EV_PROFILE);
        this.batteryPack = Objects.requireNonNull(batteryPack, "BatteryPack tidak boleh null");
    }

    @Override
    public VehicleCategory getCategory() {
        return VehicleCategory.ELECTRIC;
    }

    @Override
    public double getTaxRate() {
        return 0.05; // Insentif pajak kendaraan listrik 5%
    }

    @Override
    public double calculateBaseServiceCost() {
        return 1_800_000.0; // Tanpa ganti oli mesin -> lebih hemat
    }

    @Override
    public String getServiceChecklist() {
        return "Inspeksi kesehatan baterai HV (" + batteryPack.getCapacityKwh()
                + " kWh), kalibrasi inverter, rem regeneratif, & pembaruan firmware.";
    }

    @Override
    public double getDepreciationRate() {
        return 0.25; // Depresiasi 25%
    }

    @Override
    public String testDrive() {
        return "⚡ Zzzzz... Melaju instan nan senyap bertenaga EV " + batteryPack.getCapacityKwh() + " kWh!";
    }

    @Override
    public String getSpecs() {
        return "Listrik Murni (EV) | " + batteryPack;
    }

    @Override
    public BatteryPack getBatteryPack() {
        return batteryPack;
    }

    @Override
    public String getZeroEmissionBadge() {
        return "Zero-Emission BEV (0 g CO2/km)";
    }

    public int getBatteryCapacity() {
        return batteryPack.getCapacityKwh();
    }

    public int getRange() {
        return batteryPack.getRangeKm();
    }
}
