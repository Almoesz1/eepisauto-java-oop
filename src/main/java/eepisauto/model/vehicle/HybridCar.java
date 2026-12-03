package eepisauto.model.vehicle;

import eepisauto.contract.IChargeable;
import eepisauto.contract.IRefuelable;
import java.util.Objects;

/**
 * Subclass konkret Kendaraan Plug-in Hybrid (PHEV) yang menggabungkan motor listrik dan mesin bensin.
 * <p>
 * Mengomposisikan <b>kedua</b> komponen {@link BatteryPack} dan {@link CombustionEngine},
 * serta mengimplementasikan <b>kedua</b> interface {@link IChargeable} dan {@link IRefuelable}
 * (demonstrasi nyata <i>Multiple Inheritance via Interfaces</i> di Java).
 * <p>
 * Konsep OOP: <b>Multiple Interface Implementation</b>, <b>Dual Composition</b>,
 * <b>Open/Closed Principle</b>, &amp; <b>Polymorphism</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.0
 */
public class HybridCar extends Vehicle implements IChargeable, IRefuelable {

    private static final DrivingProfile HYBRID_PROFILE = new DrivingProfile(
            38.0, 700.0, "#10b981", true, "MODE HYBRID", "Torsi EV + Turbo");

    private final BatteryPack batteryPack;
    private final CombustionEngine engine;

    public HybridCar(
            String brand,
            String model,
            double price,
            int stock,
            String color,
            int batteryCapacityKwh,
            int electricRangeKm,
            int engineCapacityCc,
            String transmission) {
        this(
                brand,
                model,
                price,
                stock,
                color,
                new BatteryPack(batteryCapacityKwh, electricRangeKm),
                new CombustionEngine(engineCapacityCc, transmission));
    }

    /**
     * Overloaded constructor yang menerima langsung komponen {@link BatteryPack} dan {@link CombustionEngine}.
     */
    public HybridCar(
            String brand,
            String model,
            double price,
            int stock,
            String color,
            BatteryPack batteryPack,
            CombustionEngine engine) {
        super(brand, model, price, stock, color, HYBRID_PROFILE);
        this.batteryPack = Objects.requireNonNull(batteryPack, "BatteryPack tidak boleh null");
        this.engine = Objects.requireNonNull(engine, "CombustionEngine tidak boleh null");
    }

    @Override
    public VehicleCategory getCategory() {
        return VehicleCategory.HYBRID;
    }

    @Override
    public double getTaxRate() {
        return 0.08; // Insentif pajak ramah lingkungan Hybrid 8%
    }

    @Override
    public double calculateBaseServiceCost() {
        return 2_900_000.0; // Servis sistem ganda (ICE + EV)
    }

    @Override
    public String getServiceChecklist() {
        return "Servis ganda PHEV: ganti oli mesin " + engine.getDisplacementCc()
                + "cc + kalibrasi motor listrik & baterai " + batteryPack.getCapacityKwh() + " kWh + inspeksi 50 titik.";
    }

    @Override
    public double getDepreciationRate() {
        return 0.22; // Nilai jual kembali tertinggi (depresiasi hanya 22%)
    }

    @Override
    public String testDrive() {
        return "⚡🔥 Senyap saat start EV (" + batteryPack.getCapacityKwh()
                + " kWh), lalu mengaum bertenaga mesin " + engine.getDisplacementCc() + "cc!";
    }

    @Override
    public String getSpecs() {
        return "Plug-in Hybrid | " + engine.getDisplacementCc() + "cc + " + batteryPack.getCapacityKwh()
                + " kWh | " + engine.getTransmission();
    }

    @Override
    public BatteryPack getBatteryPack() {
        return batteryPack;
    }

    @Override
    public CombustionEngine getCombustionEngine() {
        return engine;
    }
}
