package eepisauto.model.finance;

/**
 * Value Object imutabel yang menyimpan rincian kalkulasi finansial dari transaksi pembelian kendaraan.
 * <p>
 * Konsep OOP: <b>Immutability</b> &amp; <b>Composition</b> (dimiliki oleh {@link Transaction}).
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.0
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

    public double getBasePrice() {
        return basePrice;
    }

    public double getTierDiscount() {
        return tierDiscount;
    }

    public String getPromoCodeUsed() {
        return promoCodeUsed;
    }

    public double getPromoDiscount() {
        return promoDiscount;
    }

    public double getTaxRate() {
        return taxRate;
    }

    public double getTaxAmount() {
        return taxAmount;
    }

    public double getFinalTotal() {
        return finalTotal;
    }

    public String getBonusDescription() {
        return bonusDescription;
    }

    public double getNetPriceBeforeTax() {
        return Math.max(0.0, basePrice - tierDiscount - promoDiscount);
    }

    public boolean hasPromo() {
        return promoCodeUsed != null && !promoCodeUsed.isEmpty() && promoDiscount > 0;
    }
}
