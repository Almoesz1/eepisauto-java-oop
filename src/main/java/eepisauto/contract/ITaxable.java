package eepisauto.contract;

/**
 * Kontrak perpajakan untuk setiap entitas kena pajak di ekosistem EEPIS Auto.
 * <p>
 * Konsep OOP: <b>Interface</b>, <b>Polymorphism</b>, serta <b>Default &amp; Static Interface Methods</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.1
 */
public interface ITaxable {

    /**
     * Mengembalikan rasio tarif pajak (misalnya 0.05 untuk EV 5%, 0.08 untuk Hybrid 8%, 0.11 untuk Bensin 11%).
     *
     * @return rasio pajak dalam bentuk desimal
     */
    double getTaxRate();

    /**
     * Menghitung nominal pajak terhadap nilai dasar yang diberikan.
     *
     * @param baseAmount harga dasar / harga setelah diskon
     * @return nominal pajak dalam rupiah
     */
    default double calculateTax(double baseAmount) {
        return Math.max(0.0, baseAmount) * getTaxRate();
    }

    /**
     * Memformat rasio pajak desimal menjadi teks persentase yang mudah dibaca.
     *
     * @param rate rasio pajak desimal
     * @return label persentase, misalnya {@code "11%"}
     */
    static String formatRate(double rate) {
        return String.format("%.0f%%", rate * 100.0);
    }
}
