package eepisauto.service;

import eepisauto.exception.InvalidTransactionException;
import eepisauto.model.vehicle.Vehicle;
import eepisauto.model.vehicle.VehicleCategory;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Loader dataset CSV untuk mengimpor katalog kendaraan dari berkas sumber daya
 * {@code /data/vehicles.csv} ke dalam objek domain {@link Vehicle} melalui {@link VehicleFactory}.
 * <p>
 * Konsep OOP: <b>Single Responsibility Principle</b>, <b>File I/O Resource Loading</b>,
 * <b>Factory Delegation</b>, &amp; <b>Method Overloading</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.1
 */
public final class VehicleDatasetLoader {

    public static final String DEFAULT_RESOURCE_PATH = "/data/vehicles.csv";

    private VehicleDatasetLoader() {
        // Utility loader class
    }

    /**
     * Memuat dataset default dari classpath ({@value #DEFAULT_RESOURCE_PATH}).
     *
     * @return daftar kendaraan hasil parsing CSV
     * @throws InvalidTransactionException jika berkas dataset tidak ditemukan atau formatnya rusak
     */
    public static List<Vehicle> loadDefaultDataset() throws InvalidTransactionException {
        return loadFromResource(DEFAULT_RESOURCE_PATH);
    }

    /**
     * Method Overloading: memuat dataset kendaraan dari jalur resource classpath tertentu.
     *
     * @param resourcePath lokasi file CSV di classpath (misal {@code "/data/vehicles.csv"})
     * @return daftar objek {@link Vehicle}
     * @throws InvalidTransactionException jika resource tidak ada atau gagal dibaca
     */
    public static List<Vehicle> loadFromResource(String resourcePath) throws InvalidTransactionException {
        InputStream stream = VehicleDatasetLoader.class.getResourceAsStream(resourcePath);
        if (stream == null) {
            throw new InvalidTransactionException("Berkas dataset tidak ditemukan: " + resourcePath);
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            return loadFromReader(reader);
        } catch (IOException ex) {
            throw new InvalidTransactionException("Gagal membaca dataset kendaraan: " + ex.getMessage(), ex);
        }
    }

    /**
     * Method Overloading: mem-parsing dataset kendaraan langsung dari {@link BufferedReader}.
     *
     * @param reader sumber karakter CSV
     * @return daftar kendaraan konkret hasil instansiasi {@link VehicleFactory}
     * @throws IOException jika terjadi kesalahan pembacaan stream
     * @throws InvalidTransactionException jika terdapat baris CSV dengan format tidak sah
     */
    public static List<Vehicle> loadFromReader(BufferedReader reader) throws IOException, InvalidTransactionException {
        List<Vehicle> vehicles = new ArrayList<>();
        String line;
        int lineNumber = 0;

        while ((line = reader.readLine()) != null) {
            lineNumber++;
            String trimmed = line.trim();
            if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                continue;
            }
            if (trimmed.toLowerCase().startsWith("category,")) {
                continue; // Lewati baris header CSV
            }

            String[] cols = trimmed.split(",", -1);
            if (cols.length < 8) {
                throw new InvalidTransactionException(
                        "Format CSV tidak valid pada baris " + lineNumber + ": kolom kurang dari 8.");
            }

            try {
                VehicleCategory category = VehicleCategory.valueOf(cols[0].trim().toUpperCase());
                String brand = cols[1].trim();
                String model = cols[2].trim();
                double price = Double.parseDouble(cols[3].trim());
                int stock = Integer.parseInt(cols[4].trim());
                String color = cols[5].trim();
                String spec1 = cols[6].trim();
                String spec2 = cols[7].trim();
                String spec3 = cols.length > 8 ? cols[8].trim() : "";
                String spec4 = cols.length > 9 ? cols[9].trim() : "";

                vehicles.add(instantiateFromColumns(category, brand, model, price, stock, color, spec1, spec2, spec3, spec4));
            } catch (IllegalArgumentException ex) {
                throw new InvalidTransactionException(
                        "Gagal mem-parsing baris CSV ke-" + lineNumber + ": " + ex.getMessage(), ex);
            }
        }
        return vehicles;
    }

    private static Vehicle instantiateFromColumns(
            VehicleCategory category,
            String brand,
            String model,
            double price,
            int stock,
            String color,
            String spec1,
            String spec2,
            String spec3,
            String spec4) {
        switch (category) {
            case ELECTRIC:
                return VehicleFactory.createElectric(
                        brand, model, price, stock, color,
                        Integer.parseInt(spec1), Integer.parseInt(spec2));
            case GASOLINE:
                return VehicleFactory.createGas(
                        brand, model, price, stock, color,
                        Integer.parseInt(spec1), spec2);
            case HYBRID:
                return VehicleFactory.createHybrid(
                        brand, model, price, stock, color,
                        Integer.parseInt(spec1), Integer.parseInt(spec2),
                        Integer.parseInt(spec3), spec4);
            case DIESEL:
                return VehicleFactory.createDiesel(
                        brand, model, price, stock, color,
                        Integer.parseInt(spec1), Integer.parseInt(spec2),
                        spec3, spec4);
            case HYDROGEN:
                int refuelMin = spec3.isEmpty() ? 5 : Integer.parseInt(spec3);
                return VehicleFactory.createHydrogen(
                        brand, model, price, stock, color,
                        Double.parseDouble(spec1), Integer.parseInt(spec2), refuelMin);
            case SUPERCAR:
                return VehicleFactory.createSupercar(
                        brand, model, price, stock, color,
                        Integer.parseInt(spec1), spec2,
                        Integer.parseInt(spec3), Double.parseDouble(spec4));
            default:
                throw new IllegalArgumentException("Kategori kendaraan tidak dikenal: " + category);
        }
    }
}
