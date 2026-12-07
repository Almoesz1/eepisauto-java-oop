package eepisauto.service;

import eepisauto.exception.InvalidTransactionException;
import eepisauto.model.vehicle.DieselCar;
import eepisauto.model.vehicle.ElectricCar;
import eepisauto.model.vehicle.FuelCellStack;
import eepisauto.model.vehicle.GasCar;
import eepisauto.model.vehicle.HybridCar;
import eepisauto.model.vehicle.HydrogenCar;
import eepisauto.model.vehicle.Supercar;
import eepisauto.model.vehicle.Vehicle;
import eepisauto.model.vehicle.VehicleCategory;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * Simple Factory / Static Factory class untuk merakit seluruh 6 subtipe {@link Vehicle}
 * (Electric, Gasoline, Hybrid, Diesel, Hydrogen, dan Supercar)
 * serta memuat katalog awal showroom dari dataset CSV {@code /data/vehicles.csv}.
 * <p>
 * Konsep OOP: <b>Simple Factory (Static Factory Methods)</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.1
 */
public final class VehicleFactory {

    private VehicleFactory() {
        // Factory utility class
    }

    /**
     * Merakit instance kendaraan listrik murni ({@link ElectricCar}).
     *
     * @param brand merek kendaraan
     * @param model nama model
     * @param price harga OTR dalam rupiah
     * @param stock jumlah stok awal
     * @param color warna eksterior
     * @param batteryKwh kapasitas baterai dalam kWh
     * @param rangeKm jarak tempuh dalam kilometer
     * @return objek {@link ElectricCar} siap pakai
     */
    public static ElectricCar createElectric(
            String brand, String model, double price, int stock, String color, int batteryKwh, int rangeKm) {
        return new ElectricCar(brand, model, price, stock, color, batteryKwh, rangeKm);
    }

    /**
     * Merakit instance kendaraan bensin konvensional ({@link GasCar}).
     *
     * @param brand merek kendaraan
     * @param model nama model
     * @param price harga OTR dalam rupiah
     * @param stock jumlah stok awal
     * @param color warna eksterior
     * @param engineCc kapasitas silinder mesin dalam cc
     * @param transmission tipe transmisi
     * @return objek {@link GasCar} siap pakai
     */
    public static GasCar createGas(
            String brand, String model, double price, int stock, String color, int engineCc, String transmission) {
        return new GasCar(brand, model, price, stock, color, engineCc, transmission);
    }

    /**
     * Merakit instance kendaraan hibrida ({@link HybridCar}) dengan komponen baterai dan mesin bensin.
     *
     * @param brand merek kendaraan
     * @param model nama model
     * @param price harga OTR dalam rupiah
     * @param stock jumlah stok awal
     * @param color warna eksterior
     * @param batteryKwh kapasitas baterai listrik dalam kWh
     * @param evRangeKm jarak tempuh mode EV dalam kilometer
     * @param engineCc kapasitas mesin pembakaran dalam cc
     * @param transmission tipe transmisi
     * @return objek {@link HybridCar} siap pakai
     */
    public static HybridCar createHybrid(
            String brand, String model, double price, int stock, String color,
            int batteryKwh, int evRangeKm, int engineCc, String transmission) {
        return new HybridCar(brand, model, price, stock, color, batteryKwh, evRangeKm, engineCc, transmission);
    }

    /**
     * Merakit instance kendaraan diesel ({@link DieselCar}) dengan mesin {@link eepisauto.model.vehicle.DieselEngine}.
     *
     * @param brand merek kendaraan
     * @param model nama model
     * @param price harga OTR dalam rupiah
     * @param stock jumlah stok awal
     * @param color warna eksterior
     * @param engineCc kapasitas mesin diesel dalam cc
     * @param torqueNm torsi puncak mesin dalam Nm
     * @param transmission tipe transmisi
     * @param drivetrain konfigurasi penggerak (misalnya {@code 4WD})
     * @return objek {@link DieselCar} siap pakai
     */
    public static DieselCar createDiesel(
            String brand, String model, double price, int stock, String color,
            int engineCc, int torqueNm, String transmission, String drivetrain) {
        return new DieselCar(brand, model, price, stock, color, engineCc, torqueNm, transmission, drivetrain);
    }

    /**
     * Merakit instance kendaraan hidrogen ({@link HydrogenCar}) beserta komponen {@link FuelCellStack}.
     *
     * @param brand merek kendaraan
     * @param model nama model
     * @param price harga OTR dalam rupiah
     * @param stock jumlah stok awal
     * @param color warna eksterior
     * @param tankKg kapasitas tangki hidrogen dalam kilogram
     * @param rangeKm jarak tempuh dalam kilometer
     * @param refuelMinutes estimasi durasi pengisian hidrogen dalam menit
     * @return objek {@link HydrogenCar} siap pakai
     */
    public static HydrogenCar createHydrogen(
            String brand, String model, double price, int stock, String color,
            double tankKg, int rangeKm, int refuelMinutes) {
        return new HydrogenCar(brand, model, price, stock, color, new FuelCellStack(tankKg, rangeKm, refuelMinutes));
    }

    /**
     * Merakit instance kendaraan performa tinggi ({@link Supercar}).
     *
     * @param brand merek kendaraan
     * @param model nama model
     * @param price harga OTR dalam rupiah
     * @param stock jumlah stok awal
     * @param color warna eksterior
     * @param engineCc kapasitas mesin dalam cc
     * @param transmission tipe transmisi
     * @param topSpeedKmh kecepatan puncak dalam km/jam
     * @param zeroToHundredSec waktu akselerasi 0–100 km/jam dalam detik
     * @return objek {@link Supercar} siap pakai
     */
    public static Supercar createSupercar(
            String brand, String model, double price, int stock, String color,
            int engineCc, String transmission, int topSpeedKmh, double zeroToHundredSec) {
        return new Supercar(brand, model, price, stock, color, engineCc, transmission, topSpeedKmh, zeroToHundredSec);
    }

    /**
     * Factory method terpadu berdasarkan enum {@link VehicleCategory} (digunakan oleh form Dealer Admin).
     *
     * @param category kategori kendaraan
     * @param brand merek kendaraan
     * @param model nama model
     * @param price harga OTR dalam rupiah
     * @param stock stok awal unit
     * @param color warna kendaraan
     * @param primarySpec spesifikasi utama (cc/kWh/kapasitas tangki)
     * @param secondarySpec spesifikasi sekunder (jarak tempuh/torsi/top speed)
     * @param transmission tipe transmisi
     * @return instance subtipe {@link Vehicle} sesuai kategori
     */
    public static Vehicle createByCategory(
            VehicleCategory category,
            String brand,
            String model,
            double price,
            int stock,
            String color,
            int primarySpec,
            int secondarySpec,
            String transmission) {
        Objects.requireNonNull(category, "Kategori kendaraan tidak boleh null");
        String safeTrans = (transmission == null || transmission.trim().isEmpty()) ? "8-Speed Auto" : transmission.trim();
        switch (category) {
            case ELECTRIC:
                return createElectric(brand, model, price, stock, color,
                        primarySpec > 0 ? primarySpec : 85,
                        secondarySpec > 0 ? secondarySpec : 480);
            case HYBRID:
                return createHybrid(brand, model, price, stock, color,
                        primarySpec > 0 ? primarySpec : 25,
                        secondarySpec > 0 ? secondarySpec : 80,
                        2500,
                        safeTrans);
            case DIESEL:
                return createDiesel(brand, model, price, stock, color,
                        primarySpec > 0 ? primarySpec : 2800,
                        secondarySpec > 0 ? secondarySpec : 500,
                        safeTrans,
                        "4WD");
            case HYDROGEN:
                double tankKg = primarySpec > 0 ? primarySpec : 6.0;
                return createHydrogen(brand, model, price, stock, color,
                        tankKg,
                        secondarySpec > 0 ? secondarySpec : 620,
                        5);
            case SUPERCAR:
                return createSupercar(brand, model, price, stock, color,
                        primarySpec > 0 ? primarySpec : 4000,
                        safeTrans,
                        secondarySpec > 0 ? secondarySpec : 320,
                        3.1);
            case GASOLINE:
            default:
                return createGas(brand, model, price, stock, color,
                        primarySpec > 0 ? primarySpec : 2500,
                        safeTrans);
        }
    }

    /**
     * Memuat katalog showroom utama dari dataset CSV {@code /data/vehicles.csv}.
     * Jika berkas tidak tersedia, menggunakan fallback katalog mini 6 kategori.
     *
     * @return daftar awal {@link Vehicle}
     */
    public static List<Vehicle> createDefaultCatalog() {
        try {
            List<Vehicle> loaded = VehicleDatasetLoader.loadDefaultDataset();
            if (!loaded.isEmpty()) {
                return loaded;
            }
        } catch (InvalidTransactionException ex) {
            System.err.println("Peringatan: gagal memuat dataset CSV (" + ex.getMessage() + "), memakai katalog fallback.");
        }
        return Arrays.asList(
                createElectric("Porsche", "Taycan Turbo S", 3_500_000_000.0, 3, "Carrera White", 93, 500),
                createGas("BMW", "M3 Competition", 2_300_000_000.0, 2, "Isle of Man Green", 3000, "8-Speed Auto"),
                createHybrid("Porsche", "Panamera E-Hybrid", 3_400_000_000.0, 2, "Emerald Metallic", 26, 90, 2900, "8-Speed PDK"),
                createDiesel("Toyota", "Land Cruiser 300 GR-S", 2_680_000_000.0, 2, "Precious White", 3346, 700, "10-Speed AT", "Full-Time 4WD"),
                createHydrogen("Toyota", "Mirai FCEV", 1_150_000_000.0, 3, "Hydro Blue", 5.6, 647, 5),
                createSupercar("Porsche", "911 GT3 RS", 8_200_000_000.0, 1, "Ice Grey Metallic", 3996, "7-Speed PDK", 296, 3.2)
        );
    }
}
