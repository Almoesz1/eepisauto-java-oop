package eepisauto.model.vehicle;

import eepisauto.contract.IDrivable;
import eepisauto.contract.IServiceable;
import eepisauto.contract.ITaxable;
import eepisauto.contract.ITradeable;
import eepisauto.exception.InvalidTransactionException;
import eepisauto.exception.OutOfStockException;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Superclass abstrak untuk seluruh entitas Kendaraan di showroom EEPIS Auto.
 * <p>
 * Seluruh atribut dienkapsulasi ketat dengan modifier {@code private} dan validasi konstruktor.
 * Mengimplementasikan 5 kontrak sekaligus: {@link ITaxable}, {@link IServiceable},
 * {@link ITradeable}, {@link IDrivable}, dan {@link Comparable}.
 * <p>
 * Konsep OOP: <b>Abstraction</b>, <b>Strict Encapsulation</b>, <b>Multiple Interfaces</b>,
 * <b>Composition</b> ({@link DrivingProfile}), <b>Overloading</b>, &amp; <b>Polymorphism</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.1
 */
public abstract class Vehicle implements ITaxable, IServiceable, ITradeable, IDrivable, Comparable<Vehicle> {

    private static final AtomicInteger TOTAL_UNITS_CREATED = new AtomicInteger(0);

    private final String brand;
    private final String model;
    private final String color;
    private final double price;
    private final DrivingProfile drivingProfile;
    private int stock;

    /**
     * Konstruktor lengkap untuk kendaraan dengan spesifikasi stok dan warna kustom.
     *
     * @param brand merek pabrikan kendaraan
     * @param model varian model kendaraan
     * @param price harga OTR kendaraan dalam rupiah (harus &gt; 0)
     * @param stock jumlah stok awal (harus &gt;= 0)
     * @param color warna eksterior kendaraan
     * @param drivingProfile profil fisika test drive
     */
    protected Vehicle(
            String brand,
            String model,
            double price,
            int stock,
            String color,
            DrivingProfile drivingProfile) {
        if (brand == null || brand.trim().isEmpty()) {
            throw new IllegalArgumentException("Merek kendaraan tidak boleh kosong.");
        }
        if (model == null || model.trim().isEmpty()) {
            throw new IllegalArgumentException("Model kendaraan tidak boleh kosong.");
        }
        if (!Double.isFinite(price) || price <= 0) {
            throw new IllegalArgumentException("Harga kendaraan harus berupa angka valid dan lebih besar dari 0.");
        }
        if (stock < 0) {
            throw new IllegalArgumentException("Stok kendaraan tidak boleh negatif.");
        }
        this.brand = brand.trim();
        this.model = model.trim();
        this.price = price;
        this.stock = stock;
        this.color = (color == null || color.trim().isEmpty()) ? "Pearl White" : color.trim();
        this.drivingProfile = Objects.requireNonNull(drivingProfile, "DrivingProfile tidak boleh null");
        TOTAL_UNITS_CREATED.incrementAndGet();
    }

    /**
     * Konstruktor ringkas (overloaded constructor) dengan stok default 1 dan warna Pearl White.
     */
    protected Vehicle(String brand, String model, double price, DrivingProfile drivingProfile) {
        this(brand, model, price, 1, "Pearl White", drivingProfile);
    }

    public static int getTotalUnitsCreated() {
        return TOTAL_UNITS_CREATED.get();
    }

    public String getBrand() {
        return brand;
    }

    public String getModel() {
        return model;
    }

    public String getFullName() {
        return brand + " " + model;
    }

    public double getPrice() {
        return price;
    }

    public int getStock() {
        return stock;
    }

    public String getColor() {
        return color;
    }

    @Override
    public DrivingProfile getDrivingProfile() {
        return drivingProfile;
    }

    /**
     * Mengurangi stok fisik kendaraan sebanyak 1 unit secara terenkapsulasi.
     *
     * @throws OutOfStockException jika stok sudah habis (0)
     */
    public void decreaseStock() throws OutOfStockException {
        if (this.stock <= 0) {
            throw new OutOfStockException(getFullName());
        }
        this.stock--;
    }

    /**
     * Menambahkan jumlah stok fisik kendaraan (biasanya dipanggil oleh {@code DealerAdmin}).
     *
     * @param quantity jumlah unit tambahan (harus &gt; 0)
     * @throws InvalidTransactionException jika jumlah tidak positif
     */
    public void restock(int quantity) throws InvalidTransactionException {
        if (quantity <= 0) {
            throw new InvalidTransactionException("Jumlah restock harus minimal 1 unit.");
        }
        this.stock += quantity;
    }

    /**
     * Method Overloading: menghitung pajak langsung terhadap harga OTR standar kendaraan.
     *
     * @return nominal pajak OTR dalam rupiah
     */
    public double calculateTax() {
        return calculateTax(this.price);
    }

    /**
     * Method Overloading: menghitung estimasi nilai trade-in langsung terhadap harga OTR kendaraan.
     *
     * @return estimasi nilai jual kembali dalam rupiah
     */
    public double calculateTradeInValue() {
        return calculateTradeInValue(this.price);
    }

    /**
     * Mengembalikan kategori enum kendaraan (6 kategori: EV, Bensin, Hybrid, Diesel, Hidrogen, Supercar)
     * untuk kebutuhan polimorfis.
     *
     * @return kategori kendaraan
     */
    public abstract VehicleCategory getCategory();

    /**
     * Mengembalikan ringkasan spesifikasi teknis kendaraan.
     *
     * @return string rincian spesifikasi
     */
    public abstract String getSpecs();

    /**
     * Urutan alami (natural ordering) kendaraan berdasarkan harga OTR termurah, lalu merek, model,
     * warna, dan tipe kelas agar selaras dengan kontrak {@link #equals(Object)}.
     */
    @Override
    public int compareTo(Vehicle other) {
        int byPrice = Double.compare(this.price, other.price);
        if (byPrice != 0) return byPrice;
        int byBrand = this.brand.compareToIgnoreCase(other.brand);
        if (byBrand != 0) return byBrand;
        int byModel = this.model.compareToIgnoreCase(other.model);
        if (byModel != 0) return byModel;
        int byColor = this.color.compareToIgnoreCase(other.color);
        if (byColor != 0) return byColor;
        return this.getClass().getName().compareTo(other.getClass().getName());
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Vehicle vehicle = (Vehicle) o;
        return Double.compare(price, vehicle.price) == 0
                && brand.equalsIgnoreCase(vehicle.brand)
                && model.equalsIgnoreCase(vehicle.model)
                && color.equalsIgnoreCase(vehicle.color);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), Double.valueOf(price), brand.toLowerCase(), model.toLowerCase(), color.toLowerCase());
    }

    @Override
    public String toString() {
        return String.format("%s [%s] - Rp %,.0f (Stok: %d)", getFullName(), getCategory().getPillLabel(), price, stock);
    }
}
