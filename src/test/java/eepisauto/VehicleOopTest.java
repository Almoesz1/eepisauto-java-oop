package eepisauto;

import static org.junit.jupiter.api.Assertions.*;

import eepisauto.contract.IChargeable;
import eepisauto.contract.IDrivable;
import eepisauto.contract.IRefuelable;
import eepisauto.contract.ITaxable;
import eepisauto.contract.IZeroEmission;
import eepisauto.exception.InvalidTransactionException;
import eepisauto.exception.OutOfStockException;
import eepisauto.model.finance.ServicePackage;
import eepisauto.model.vehicle.BatteryPack;
import eepisauto.model.vehicle.CombustionEngine;
import eepisauto.model.vehicle.DieselCar;
import eepisauto.model.vehicle.DieselEngine;
import eepisauto.model.vehicle.ElectricCar;
import eepisauto.model.vehicle.GasCar;
import eepisauto.model.vehicle.HybridCar;
import eepisauto.model.vehicle.HydrogenCar;
import eepisauto.model.vehicle.Supercar;
import eepisauto.model.vehicle.Vehicle;
import eepisauto.model.vehicle.VehicleCategory;
import eepisauto.service.VehicleFactory;
import org.junit.jupiter.api.Test;

/**
 * Suite uji otomatis JUnit 5 yang memverifikasi pilar OOP pada hierarki {@link Vehicle}:
 * Polymorphism, Multiple Interfaces, Composition, Method Overloading, Encapsulation,
 * kontrak {@code equals}/{@code hashCode}/{@code compareTo}, serta {@link VehicleFactory}.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.1
 */
class VehicleOopTest {

    @Test
    void hybridCarImplementsBothChargeableAndRefuelable() {
        HybridCar hybrid = new HybridCar(
                "Porsche", "Panamera E-Hybrid", 3_400_000_000.0, 2, "Emerald",
                new BatteryPack(26, 90),
                new CombustionEngine(2900, "8-Speed PDK"));

        assertTrue(hybrid instanceof IChargeable);
        assertTrue(hybrid instanceof IRefuelable);
        assertEquals(VehicleCategory.HYBRID, hybrid.getCategory());
        assertEquals(26, hybrid.getBatteryPack().getCapacityKwh());
        assertEquals(2900, hybrid.getCombustionEngine().getDisplacementCc());
        assertTrue(hybrid.getChargingInfo().contains("26 kWh"));
        assertTrue(hybrid.getRefuelInfo().contains("2900cc"));
    }

    @Test
    void polymorphicTaxServiceAndTradeInDifferByVehicleType() {
        Vehicle ev = new ElectricCar("Tesla", "Model S", 2_000_000_000.0, 2, "Black", 100, 600);
        Vehicle gas = new GasCar("BMW", "M3", 2_000_000_000.0, 2, "Green", 3000, "8-Speed Auto");
        Vehicle hybrid = new HybridCar("Ferrari", "296 GTB", 2_000_000_000.0, 2, "Red", 8, 25, 3000, "8-Speed DCT");

        assertEquals(0.05, ev.getTaxRate(), 0.0001);
        assertEquals(0.08, hybrid.getTaxRate(), 0.0001);
        assertEquals(0.11, gas.getTaxRate(), 0.0001);
        assertEquals(100_000_000.0, ev.calculateTax(), 0.01);
        assertEquals(160_000_000.0, hybrid.calculateTax(), 0.01);
        assertEquals(220_000_000.0, gas.calculateTax(), 0.01);
        assertEquals("5%", ITaxable.formatRate(ev.getTaxRate()));

        assertEquals(1_800_000.0, ev.calculateServiceCost(ServicePackage.STANDARD), 0.01);
        assertEquals(3_750_000.0, gas.calculateServiceCost(ServicePackage.PREMIUM), 0.01);
        assertEquals(5_800_000.0, hybrid.calculateServiceCost(ServicePackage.FULL_DIAGNOSTIC), 0.01);

        assertTrue(hybrid.calculateTradeInValue() > ev.calculateTradeInValue());
        assertTrue(ev.calculateTradeInValue() > gas.calculateTradeInValue());

        assertTrue(ev.getDrivingProfile().getAcceleration() > gas.getDrivingProfile().getAcceleration());
        assertTrue(gas.getDrivingProfile().getMaxSpeed() > ev.getDrivingProfile().getMaxSpeed());
        assertEquals("MODE HYBRID", hybrid.getDrivingProfile().getHudModeLabel());
    }

    @Test
    void encapsulationGuardsStockAndInvalidConstructionIncludingNonFinite() throws Exception {
        assertThrows(IllegalArgumentException.class,
                () -> new ElectricCar("Tesla", "Bad", -100.0, 1, "Red", 80, 400));
        assertThrows(IllegalArgumentException.class,
                () -> new ElectricCar("Tesla", "NaNCar", Double.NaN, 1, "Red", 80, 400));
        assertThrows(IllegalArgumentException.class,
                () -> new ElectricCar("Tesla", "InfCar", Double.POSITIVE_INFINITY, 1, "Red", 80, 400));
        assertThrows(IllegalArgumentException.class,
                () -> new GasCar("BMW", "Bad", 1_000_000.0, -2, "Blue", 2000, "MT"));

        Vehicle car = new GasCar("Toyota", "GR Yaris", 850_000_000.0, 1, "Red", 1600, "6-Speed MT");
        car.decreaseStock();
        assertEquals(0, car.getStock());
        assertThrows(OutOfStockException.class, car::decreaseStock);
        assertThrows(InvalidTransactionException.class, () -> car.restock(0));

        car.restock(3);
        assertEquals(3, car.getStock());
    }

    @Test
    void comparableAndEqualsHashCodeAreConsistent() {
        Vehicle cheap = new GasCar("Toyota", "GR Yaris", 850_000_000.0, 4, "Red", 1600, "6-Speed MT");
        Vehicle sameCheap = new GasCar("toyota", "gr yaris", 850_000_000.0, 1, "red", 1600, "6-Speed MT");
        Vehicle diffColor = new GasCar("Toyota", "GR Yaris", 850_000_000.0, 2, "White", 1600, "6-Speed MT");
        Vehicle pricey = new ElectricCar("Porsche", "Taycan", 2_500_000_000.0, 2, "White", 93, 500);

        assertTrue(cheap.compareTo(pricey) < 0);
        assertEquals(cheap, sameCheap);
        assertEquals(0, cheap.compareTo(sameCheap));
        assertEquals(cheap.hashCode(), sameCheap.hashCode());

        assertNotEquals(cheap, diffColor);
        assertNotEquals(0, cheap.compareTo(diffColor));
    }

    @Test
    void combustionEngineAndDieselEngineEqualsIsSymmetric() {
        CombustionEngine ce = new CombustionEngine(2800, "6-Speed AT");
        DieselEngine de = new DieselEngine(2800, 500, "6-Speed AT", "4WD");
        DieselEngine deSame = new DieselEngine(2800, 500, "6-Speed AT", "4WD");

        assertFalse(ce.equals(de));
        assertFalse(de.equals(ce));
        assertEquals(de, deSame);
        assertEquals(de.hashCode(), deSame.hashCode());
    }

    @Test
    void dieselHydrogenAndSupercarDemonstrateAdvancedOop() {
        DieselCar diesel = new DieselCar(
                "Toyota", "Land Cruiser 300 GR-S", 2_680_000_000.0, 2, "White",
                3346, 700, "10-Speed AT", "Full-Time 4WD");
        GasCar gas = new GasCar("Toyota", "GR Yaris", 850_000_000.0, 2, "Red", 1618, "6-Speed MT");
        HydrogenCar fcev = new HydrogenCar("Toyota", "Mirai FCEV", 1_150_000_000.0, 3, "Blue", 5.6, 647);
        Supercar gt3 = new Supercar("Porsche", "911 GT3 RS", 8_200_000_000.0, 1, "Grey", 3996, "7-Speed PDK", 296, 3.2);

        DieselEngine engine = diesel.getCombustionEngine();
        assertTrue(engine instanceof CombustionEngine);
        assertEquals(700, engine.getTorqueNm());
        assertEquals(VehicleCategory.DIESEL, diesel.getCategory());
        assertTrue(diesel.getRefuelInfo().contains("Pertamina Dex CN53"));
        assertTrue(gas.getRefuelInfo().contains("Bensin RON 98"));

        assertTrue(fcev instanceof IZeroEmission);
        assertEquals(0.0, fcev.getCo2GramsPerKm(), 0.0001);
        assertEquals(0.03, fcev.getTaxRate(), 0.0001);
        assertTrue(fcev.getZeroEmissionBadge().contains("0 g CO2"));
        assertEquals(VehicleCategory.HYDROGEN, fcev.getCategory());

        assertTrue(gt3 instanceof GasCar);
        assertTrue(gt3 instanceof Vehicle);
        assertEquals(VehicleCategory.SUPERCAR, gt3.getCategory());
        assertEquals(0.15, gt3.getTaxRate(), 0.0001);
        assertEquals(0.18, gt3.getDepreciationRate(), 0.0001);
        assertEquals(5_500_000.0, gt3.calculateBaseServiceCost(), 0.01);
        assertEquals(296, gt3.getTopSpeedKmh());
        assertEquals("MODE TRACK", gt3.getDrivingProfile().getHudModeLabel());
    }

    @Test
    void vehicleFactoryCreateByCategoryBuildsAllSixTypesAccurately() {
        Vehicle ev = VehicleFactory.createByCategory(VehicleCategory.ELECTRIC, "BYD", "Seal", 720_000_000, 2, "Blue", 82, 580, "");
        Vehicle gas = VehicleFactory.createByCategory(VehicleCategory.GASOLINE, "Honda", "Civic", 620_000_000, 3, "Red", 1500, 0, "CVT");
        Vehicle hybrid = VehicleFactory.createByCategory(VehicleCategory.HYBRID, "Lexus", "RX 500h", 1_950_000_000, 2, "Silver", 28, 95, "6-Speed AT");
        Vehicle diesel = VehicleFactory.createByCategory(VehicleCategory.DIESEL, "Ford", "Ranger", 1_100_000_000, 2, "Black", 2000, 500, "10-Speed AT");
        Vehicle fcev = VehicleFactory.createByCategory(VehicleCategory.HYDROGEN, "Honda", "CR-V e:FCEV", 1_200_000_000, 1, "White", 5, 600, "");
        Vehicle supercar = VehicleFactory.createByCategory(VehicleCategory.SUPERCAR, "McLaren", "750S", 9_500_000_000.0, 1, "Orange", 4000, 332, "7-Speed SSG");

        assertTrue(ev instanceof ElectricCar);
        assertTrue(gas instanceof GasCar);
        assertTrue(hybrid instanceof HybridCar);
        assertEquals(28, ((HybridCar) hybrid).getBatteryPack().getCapacityKwh());
        assertEquals(95, ((HybridCar) hybrid).getBatteryPack().getRangeKm());
        assertTrue(diesel instanceof DieselCar);
        assertTrue(fcev instanceof HydrogenCar);
        assertTrue(supercar instanceof Supercar);

        assertThrows(NullPointerException.class,
                () -> VehicleFactory.createByCategory(null, "X", "Y", 100_000_000, 1, "White", 0, 0, ""));
    }

    @Test
    void drivableContractProvidesNameProfileAndQuotePolymorphically() {
        IDrivable drivable = new ElectricCar("Porsche", "Taycan", 2_500_000_000.0, 2, "White", 93, 500);
        assertEquals("Porsche Taycan", drivable.getFullName());
        assertNotNull(drivable.getDrivingProfile());
        assertFalse(drivable.testDrive().isEmpty());
    }
}
