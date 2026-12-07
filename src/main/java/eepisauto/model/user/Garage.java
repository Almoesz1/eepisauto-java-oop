package eepisauto.model.user;

import eepisauto.exception.InvalidTransactionException;
import eepisauto.model.vehicle.Vehicle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Koleksi garasi pribadi yang terenkapsulasi dan dikomposisikan di dalam {@link Customer}.
 * Melindungi daftar aset kendaraan dari modifikasi langsung luar kelas melalui
 * {@link Collections#unmodifiableList(List)}.
 * <p>
 * Konsep OOP: <b>Composition</b> &amp; <b>Defensive Encapsulation</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.1
 */
public class Garage {

    private final List<Vehicle> vehicles = new ArrayList<>();

    /**
     * Mengembalikan daftar kendaraan milik pelanggan yang bersifat read-only (tidak dapat dimutasi langsung).
     *
     * @return unmodifiable list berisi kendaraan di garasi
     */
    public List<Vehicle> getVehicles() {
        return Collections.unmodifiableList(vehicles);
    }

    /**
     * Memeriksa apakah garasi belum menyimpan satu pun kendaraan.
     *
     * @return {@code true} jika garasi kosong
     */
    public boolean isEmpty() {
        return vehicles.isEmpty();
    }

    /**
     * Mengembalikan jumlah kendaraan yang tersimpan di dalam garasi.
     *
     * @return jumlah unit kendaraan di garasi
     */
    public int size() {
        return vehicles.size();
    }

    /**
     * Memeriksa apakah kendaraan tertentu tersimpan di garasi.
     *
     * @param vehicle kendaraan yang diperiksa
     * @return {@code true} jika kendaraan ditemukan
     */
    public boolean contains(Vehicle vehicle) {
        return vehicles.contains(vehicle);
    }

    /**
     * Mengambil kendaraan pada indeks tertentu di garasi.
     *
     * @param index posisi indeks kendaraan (berbasis 0)
     * @return objek {@link Vehicle} pada posisi {@code index}
     * @throws InvalidTransactionException jika indeks berada di luar rentang garasi
     */
    public Vehicle get(int index) throws InvalidTransactionException {
        if (index < 0 || index >= vehicles.size()) {
            throw new InvalidTransactionException("Indeks kendaraan di garasi tidak valid.");
        }
        return vehicles.get(index);
    }

    void addVehicle(Vehicle vehicle) {
        vehicles.add(Objects.requireNonNull(vehicle, "Kendaraan tidak boleh null"));
    }

    Vehicle removeAt(int index) throws InvalidTransactionException {
        if (index < 0 || index >= vehicles.size()) {
            throw new InvalidTransactionException("Pilih kendaraan yang valid dari garasi.");
        }
        return vehicles.remove(index);
    }

    boolean removeVehicle(Vehicle vehicle) {
        return vehicles.remove(vehicle);
    }

    /**
     * Menghitung total nilai aset seluruh kendaraan di garasi berdasarkan harga OTR.
     *
     * @return total nilai aset dalam rupiah
     */
    public double getTotalAssetValue() {
        return vehicles.stream().mapToDouble(Vehicle::getPrice).sum();
    }

    /**
     * Menghitung akumulasi estimasi pajak tahunan/PPN seluruh unit di garasi secara polimorfis.
     *
     * @return total beban pajak dalam rupiah
     */
    public double getTotalEstimatedTax() {
        return vehicles.stream().mapToDouble(Vehicle::calculateTax).sum();
    }
}
