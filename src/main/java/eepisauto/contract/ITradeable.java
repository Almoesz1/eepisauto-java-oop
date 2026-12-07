package eepisauto.contract;

/**
 * Kontrak valuasi jual kembali (Trade-In) kendaraan berdasarkan tingkat depresiasi masing-masing tipe.
 * <p>
 * Konsep OOP: <b>Interface Segregation</b> &amp; <b>Default Interface Method</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.1
 */
public interface ITradeable {

    /**
     * Mengembalikan tingkat depresiasi jual kembali dalam bentuk desimal (misal: 0.30 untuk 30%).
     *
     * @return rasio depresiasi antara 0.0 dan 1.0
     */
    double getDepreciationRate();

    /**
     * Menghitung estimasi nilai jual kembali kendaraan.
     *
     * @param basePrice harga OTR awal kendaraan
     * @return nilai taksir trade-in dalam rupiah
     */
    default double calculateTradeInValue(double basePrice) {
        return Math.max(0.0, basePrice) * (1.0 - getDepreciationRate());
    }
}
