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
 * @version 3.0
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

    public boolean isEmpty() {
        return vehicles.isEmpty();
    }

    public int size() {
        return vehicles.size();
    }

    public boolean contains(Vehicle vehicle) {
        return vehicles.contains(vehicle);
    }

    public Vehicle get(int index) throws InvalidTransactionException {
        if (index < 0 || index >= vehicles.size()) {
            throw new InvalidTransactionException("Indeks kendaraan di garasi tidak valid.");
        }
        return vehicles.get(index);
    }

    public void addVehicle(Vehicle vehicle) {
        vehicles.add(Objects.requireNonNull(vehicle, "Kendaraan tidak boleh null"));
    }

    public Vehicle removeAt(int index) throws InvalidTransactionException {
        if (index < 0 || index >= vehicles.size()) {
            throw new InvalidTransactionException("Pilih kendaraan yang valid dari garasi.");
        }
        return vehicles.remove(index);
    }

    public boolean removeVehicle(Vehicle vehicle) {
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
