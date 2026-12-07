package eepisauto.exception;

/**
 * Exception khusus ketika saldo rekening pelanggan tidak mencukupi untuk menyelesaikan transaksi.
 * <p>
 * Konsep OOP: <b>Inheritance (Exception Hierarchy)</b> &amp; <b>Encapsulation</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.1
 */
public class InsufficientBalanceException extends DealershipException {

    private final double requiredAmount;
    private final double availableBalance;

    /**
     * Mengonstruksi exception kekurangan saldo beserta nominal yang dibutuhkan dan tersedia.
     *
     * @param requiredAmount total dana yang dibutuhkan
     * @param availableBalance saldo yang tersedia saat ini
     */
    public InsufficientBalanceException(double requiredAmount, double availableBalance) {
        super("Saldo Anda tidak mencukupi! Kekurangan: Rp "
                + String.format("%,.0f", Math.max(0.0, requiredAmount - availableBalance)));
        this.requiredAmount = requiredAmount;
        this.availableBalance = availableBalance;
    }

    public double getRequiredAmount() {
        return requiredAmount;
    }

    public double getAvailableBalance() {
        return availableBalance;
    }

    public double getShortfall() {
        return Math.max(0.0, requiredAmount - availableBalance);
    }
}
