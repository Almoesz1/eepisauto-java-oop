package eepisauto.service;

import eepisauto.model.vehicle.Vehicle;
import java.util.Comparator;

/**
 * Strategi pengurutan katalog showroom yang mengimplementasikan {@link Comparator}.
 * <p>
 * Konsep OOP: <b>Strategy Pattern</b> &amp; <b>Comparable/Comparator</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.0
 */
public enum VehicleSortStrategy implements Comparator<Vehicle> {

    DEFAULT("Urutan Default") {
        @Override
        public int compare(Vehicle a, Vehicle b) {
            return 0;
        }
    },

    PRICE_ASC("Harga Terendah") {
        @Override
        public int compare(Vehicle a, Vehicle b) {
            return a.compareTo(b); // Memanfaatkan natural ordering Comparable<Vehicle>
        }
    },

    PRICE_DESC("Harga Tertinggi") {
        @Override
        public int compare(Vehicle a, Vehicle b) {
            return Double.compare(b.getPrice(), a.getPrice());
        }
    },

    BRAND_ASC("Merek (A - Z)") {
        @Override
        public int compare(Vehicle a, Vehicle b) {
            int cmp = a.getBrand().compareToIgnoreCase(b.getBrand());
            return (cmp != 0) ? cmp : a.getModel().compareToIgnoreCase(b.getModel());
        }
    },

    STOCK_DESC("Stok Terbanyak") {
        @Override
        public int compare(Vehicle a, Vehicle b) {
            int cmp = Integer.compare(b.getStock(), a.getStock());
            return (cmp != 0) ? cmp : a.compareTo(b);
        }
    };

    private final String label;

    VehicleSortStrategy(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    @Override
    public String toString() {
        return label;
    }
}
