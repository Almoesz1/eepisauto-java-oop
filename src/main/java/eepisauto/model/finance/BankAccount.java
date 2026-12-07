package eepisauto.model.finance;

import eepisauto.exception.DealershipException;
import eepisauto.exception.InsufficientBalanceException;
import eepisauto.exception.InvalidTransactionException;

/**
 * Entitas rekening bank yang terenkapsulasi ketat dan dikomposisikan di dalam {@code Customer}.
 * Menjamin saldo tidak pernah negatif dan setiap mutasi melewati validasi ketat.
 * <p>
 * Konsep OOP: <b>Encapsulation (Strict Data Hiding)</b> &amp; <b>Composition</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.0
 */
public class BankAccount {

    private double balance;

    /**
     * Mengonstruksi rekening bank baru dengan saldo awal non-negatif.
     *
     * @param initialBalance saldo awal rekening dalam rupiah
     * @throws IllegalArgumentException jika saldo awal bernilai negatif
     */
    public BankAccount(double initialBalance) {
        if (!Double.isFinite(initialBalance) || initialBalance < 0) {
            throw new IllegalArgumentException("Saldo awal harus berupa angka valid dan tidak negatif.");
        }
        this.balance = initialBalance;
    }

    /**
     * Mengambil sisa saldo terkini (read-only).
     *
     * @return saldo dalam rupiah
     */
    public double getBalance() {
        return balance;
    }

    /**
     * Menambahkan dana ke rekening secara aman.
     *
     * @param amount nominal kredit (harus &gt; 0)
     * @throws InvalidTransactionException jika nominal tidak positif
     */
    public void deposit(double amount) throws InvalidTransactionException {
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new InvalidTransactionException("Nominal deposit harus berupa angka valid dan lebih besar dari Rp 0.");
        }
        this.balance += amount;
    }

    /**
     * Mendebet dana dari rekening dengan validasi kecukupan saldo.
     *
     * @param amount nominal debet (harus &gt; 0)
     * @throws DealershipException {@link InvalidTransactionException} jika nominal &lt;= 0,
     *                             atau {@link InsufficientBalanceException} jika saldo kurang
     */
    public void withdraw(double amount) throws DealershipException {
        if (!Double.isFinite(amount) || amount <= 0) {
            throw new InvalidTransactionException("Nominal penarikan harus berupa angka valid dan lebih besar dari Rp 0.");
        }
        if (this.balance < amount) {
            throw new InsufficientBalanceException(amount, this.balance);
        }
        this.balance -= amount;
    }
}
