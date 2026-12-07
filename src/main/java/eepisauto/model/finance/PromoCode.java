package eepisauto.model.finance;

import eepisauto.contract.IChargeable;
import eepisauto.contract.IZeroEmission;
import eepisauto.exception.InvalidTransactionException;
import eepisauto.model.vehicle.Vehicle;
import eepisauto.model.vehicle.VehicleCategory;

/**
 * Enum kode promo resmi EEPIS Auto dengan perilaku perhitungan diskon polimorfis per konstanta enum.
 * <p>
 * Konsep OOP: <b>Rich Enum Polymorphism</b>, <b>Strategy Pattern</b>, &amp; <b>Interface Capability Check</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.1
 */
public enum PromoCode {

    EEPIS10("Diskon ekstra 10% untuk semua unit") {
        @Override
        public double calculateDiscount(Vehicle vehicle) {
            return vehicle.getPrice() * 0.10;
        }

        @Override
        public double calculateDiscount(double basePrice, VehicleCategory category) {
            return basePrice * 0.10;
        }
    },

    GREENEV("Insentif ramah lingkungan Rp 50 Juta (khusus kendaraan IZeroEmission / IChargeable)") {
        @Override
        public double calculateDiscount(Vehicle vehicle) throws InvalidTransactionException {
            if (!(vehicle instanceof IZeroEmission) && !(vehicle instanceof IChargeable)) {
                throw new InvalidTransactionException(
                        "Kode promo GREENEV hanya berlaku untuk kendaraan Listrik (EV), Hybrid, atau Hidrogen (FCEV)!");
            }
            return Math.min(50_000_000.0, vehicle.getPrice() * 0.25);
        }

        @Override
        public double calculateDiscount(double basePrice, VehicleCategory category) throws InvalidTransactionException {
            if (category != VehicleCategory.ELECTRIC
                    && category != VehicleCategory.HYBRID
                    && category != VehicleCategory.HYDROGEN) {
                throw new InvalidTransactionException(
                        "Kode promo GREENEV hanya berlaku untuk kendaraan Listrik (EV), Hybrid, atau Hidrogen (FCEV)!");
            }
            return Math.min(50_000_000.0, basePrice * 0.25);
        }
    },

    VIP50JT("Potongan langsung Rp 50 Juta (min. OTR Rp 2 Miliar)") {
        @Override
        public double calculateDiscount(Vehicle vehicle) throws InvalidTransactionException {
            return calculateDiscount(vehicle.getPrice(), vehicle.getCategory());
        }

        @Override
        public double calculateDiscount(double basePrice, VehicleCategory category) throws InvalidTransactionException {
            if (basePrice < 2_000_000_000.0) {
                throw new InvalidTransactionException(
                        "Kode promo VIP50JT hanya berlaku untuk unit dengan harga minimal Rp 2.000.000.000!");
            }
            return 50_000_000.0;
        }
    };

    private final String description;

    PromoCode(String description) {
        this.description = description;
    }

    /**
     * Mengembalikan deskripsi singkat manfaat dan syarat kode promo.
     *
     * @return teks deskripsi promo
     */
    public String getDescription() {
        return description;
    }

    /**
     * Menghitung nominal diskon promo secara polimorfis terhadap kontrak kemampuan {@link Vehicle}.
     *
     * @param vehicle kendaraan target pembelian
     * @return nominal potongan promo dalam rupiah
     * @throws InvalidTransactionException jika syarat kode promo tidak terpenuhi
     */
    public abstract double calculateDiscount(Vehicle vehicle) throws InvalidTransactionException;

    /**
     * Overload: menghitung nominal diskon promo berdasarkan harga dasar dan kategori kendaraan.
     *
     * @param basePrice harga dasar kendaraan
     * @param category kategori kendaraan
     * @return nominal potongan promo dalam rupiah
     * @throws InvalidTransactionException jika syarat kode promo tidak terpenuhi
     */
    public abstract double calculateDiscount(double basePrice, VehicleCategory category) throws InvalidTransactionException;

    /**
     * Mem-parsing input teks kode promo menjadi konstanta enum {@link PromoCode}.
     *
     * @param rawCode teks kode promo dari pengguna
     * @return konstanta {@link PromoCode} yang sesuai
     * @throws InvalidTransactionException jika kode promo tidak dikenali
     */
    public static PromoCode parse(String rawCode) throws InvalidTransactionException {
        if (rawCode == null || rawCode.trim().isEmpty()) {
            throw new InvalidTransactionException("Kode promo tidak boleh kosong.");
        }
        String normalized = rawCode.trim().toUpperCase();
        for (PromoCode code : values()) {
            if (code.name().equals(normalized)) {
                return code;
            }
        }
        throw new InvalidTransactionException(
                "Kode promo '" + rawCode.trim() + "' tidak valid! Coba: EEPIS10, GREENEV, atau VIP50JT.");
    }
}
