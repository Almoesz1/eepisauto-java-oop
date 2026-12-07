package eepisauto.exception;

/**
 * Superclass Custom Exception untuk seluruh kondisi anomali bisnis pada sistem EEPIS Auto.
 * <p>
 * Konsep OOP: <b>Exception Hierarchy</b> &amp; <b>Constructor Overloading</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.1
 */
public class DealershipException extends Exception {

    /**
     * Membuat exception dengan pesan deskriptif.
     *
     * @param message pesan kesalahan bisnis
     */
    public DealershipException(String message) {
        super(message);
    }

    /**
     * Membuat exception dengan pesan deskriptif serta penyebab asalnya (overloaded constructor).
     *
     * @param message pesan kesalahan bisnis
     * @param cause exception penyebab awal
     */
    public DealershipException(String message, Throwable cause) {
        super(message, cause);
    }
}
