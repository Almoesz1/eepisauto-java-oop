package eepisauto.exception;

/**
 * Exception khusus untuk pelanggaran aturan transaksi seperti kode promo tidak valid,
 * nominal negatif, klaim reward ganda, atau pilihan unit yang tidak sah.
 * <p>
 * Konsep OOP: <b>Inheritance (Exception Hierarchy)</b> &amp; <b>Constructor Overloading</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.0
 */
public class InvalidTransactionException extends DealershipException {

    public InvalidTransactionException(String message) {
        super(message);
    }

    public InvalidTransactionException(String message, Throwable cause) {
        super(message, cause);
    }
}
