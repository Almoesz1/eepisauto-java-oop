package eepisauto.service;

import eepisauto.model.finance.Transaction;

/**
 * Antarmuka Observer untuk menerima notifikasi setiap kali transaksi atau aktivitas dealer berhasil dieksekusi.
 * <p>
 * Konsep OOP: <b>Observer Design Pattern</b> &amp; <b>Functional Interface</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.1
 */
@FunctionalInterface
public interface DealershipEventListener {

    /**
     * Dipanggil otomatis ketika transaksi baru tercatat di {@link DealershipService}.
     *
     * @param transaction rekaman transaksi yang baru terjadi
     */
    void onTransactionRecorded(Transaction transaction);
}
