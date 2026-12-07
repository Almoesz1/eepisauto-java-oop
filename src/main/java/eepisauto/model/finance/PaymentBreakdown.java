package eepisauto.model.finance;

/**
 * Value Object imutabel yang menyimpan rincian kalkulasi finansial dari transaksi pembelian kendaraan.
 * <p>
 * Konsep OOP: <b>Immutability</b> &amp; <b>Composition</b> (dimiliki oleh {@link Transaction}).
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.1
 */
public final class PaymentBreakdown {

    private final double basePrice;
    private final double tierDiscount;
    private final String promoCodeUsed;
    private final double promoDiscount;
    private final double taxRate;
    private final double taxAmount;
    private final double finalTotal;
    private final String bonusDescription;

    /**
     * Membangun objek rincian pembayaran imutabel dengan validasi nilai moneter non-negatif.
     *
     * @param basePrice harga dasar kendaraan sebelum diskon dalam rupiah
     * @param tierDiscount potongan harga berdasarkan tier pelanggan dalam rupiah
     * @param promoCodeUsed kode promo yang digunakan (boleh null)
     * @param promoDiscount potongan harga dari kode promo dalam rupiah
     * @param taxRate tarif pajak progresif (rentang {@code 0.0} hingga {@code 1.0})
     * @param taxAmount nominal pajak dalam rupiah
     * @param finalTotal total akhir yang harus dibayar pelanggan
     * @param bonusDescription keterangan bonus yang diperoleh (misalnya asuransi atau cashback)
     */
    public PaymentBreakdown(
            double basePrice,
            double tierDiscount,
            String promoCodeUsed,
            double promoDiscount,
            double taxRate,
            double taxAmount,
            double finalTotal,
            String bonusDescription) {
        if (!Double.isFinite(basePrice) || basePrice < 0
                || !Double.isFinite(tierDiscount) || tierDiscount < 0
                || !Double.isFinite(promoDiscount) || promoDiscount < 0
                || !Double.isFinite(taxRate) || taxRate < 0 || taxRate > 1.0
                || !Double.isFinite(taxAmount) || taxAmount < 0
                || !Double.isFinite(finalTotal) || finalTotal < 0) {
            throw new IllegalArgumentException("Nilai moneter dan tarif pajak pada PaymentBreakdown harus valid dan non-negatif.");
        }
        this.basePrice = basePrice;
        this.tierDiscount = tierDiscount;
        this.promoCodeUsed = promoCodeUsed;
        this.promoDiscount = promoDiscount;
        this.taxRate = taxRate;
        this.taxAmount = taxAmount;
        this.finalTotal = finalTotal;
        this.bonusDescription = bonusDescription != null ? bonusDescription : "-";
    }

    /** @return harga dasar kendaraan dalam rupiah */
    public double getBasePrice() {
        return basePrice;
    }

    /** @return nominal diskon berdasarkan tier pelanggan dalam rupiah */
    public double getTierDiscount() {
        return tierDiscount;
    }

    /** @return kode promo yang dipakai (atau {@code null} jika tanpa promo) */
    public String getPromoCodeUsed() {
        return promoCodeUsed;
    }

    /** @return nominal diskon kode promo dalam rupiah */
    public double getPromoDiscount() {
        return promoDiscount;
    }

    /** @return tarif pajak kendaraan (misalnya {@code 0.05} untuk 5%) */
    public double getTaxRate() {
        return taxRate;
    }

    /** @return nominal pajak yang dibebankan dalam rupiah */
    public double getTaxAmount() {
        return taxAmount;
    }

    /** @return total akhir pembayaran setelah diskon dan pajak */
    public double getFinalTotal() {
        return finalTotal;
    }

    /** @return deskripsi bonus transaksi */
    public String getBonusDescription() {
        return bonusDescription;
    }

    /**
     * Menghitung harga bersih setelah potongan diskon tier dan promo sebelum pajak.
     *
     * @return harga bersih sebelum pajak (minimum {@code 0.0})
     */
    public double getNetPriceBeforeTax() {
        return Math.max(0.0, basePrice - tierDiscount - promoDiscount);
    }

    /**
     * Memeriksa apakah transaksi menggunakan kode promo yang menghasilkan potongan harga.
     *
     * @return {@code true} jika promo aktif dan bernilai positif
     */
    public boolean hasPromo() {
        return promoCodeUsed != null && !promoCodeUsed.isEmpty() && promoDiscount > 0;
    }
}
