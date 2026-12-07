package eepisauto.service;

import eepisauto.model.vehicle.Vehicle;
import eepisauto.model.vehicle.VehicleCategory;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Repositori khusus katalog kendaraan dengan Bounded Type Parameter ({@code <T extends Vehicle>}).
 * Menyediakan pencarian teks, penyaringan kategori/harga, dan pengurutan berbasis strategi {@link Comparator}.
 * <p>
 * Konsep OOP: <b>Bounded Generics</b>, <b>Aggregation</b>, &amp; <b>Strategy Pattern</b>.
 *
 * @param <T> subtipe dari {@link Vehicle}
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.1
 */
public class VehicleInventory<T extends Vehicle> extends InMemoryRepository<T> {

    /**
     * Mencari kendaraan berdasarkan kata kunci merek/model, kategori opsional, dan strategi urutan.
     *
     * @param keyword kata kunci pencarian (boleh null/kosong)
     * @param categoryFilter filter kategori (null berarti semua kategori)
     * @param maxPriceExclusive batas harga maksimal eksklusif (null jika tanpa batas)
     * @param minPriceInclusive batas harga minimal inklusif (null jika tanpa batas)
     * @param sortStrategy strategi pengurutan ({@link Comparator})
     * @return daftar kendaraan hasil penyaringan dan pengurutan
     */
    public List<T> query(
            String keyword,
            VehicleCategory categoryFilter,
            Double maxPriceExclusive,
            Double minPriceInclusive,
            Comparator<Vehicle> sortStrategy) {
        String normalizedQuery = (keyword == null) ? "" : keyword.trim().toLowerCase();

        List<T> result = findAll().stream()
                .filter(v -> normalizedQuery.isEmpty()
                        || v.getBrand().toLowerCase().contains(normalizedQuery)
                        || v.getModel().toLowerCase().contains(normalizedQuery))
                .filter(v -> categoryFilter == null || v.getCategory() == categoryFilter)
                .filter(v -> maxPriceExclusive == null || v.getPrice() < maxPriceExclusive)
                .filter(v -> minPriceInclusive == null || v.getPrice() >= minPriceInclusive)
                .collect(Collectors.toCollection(ArrayList::new));

        if (sortStrategy != null && sortStrategy != VehicleSortStrategy.DEFAULT) {
            result.sort(sortStrategy);
        }
        return result;
    }

    /**
     * Menghitung total seluruh unit fisik yang tersedia di showroom.
     *
     * @return akumulasi stok seluruh model
     */
    public int getTotalPhysicalStock() {
        return findAll().stream().mapToInt(Vehicle::getStock).sum();
    }
}
