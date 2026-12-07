package eepisauto.service;

import eepisauto.model.finance.Transaction;
import eepisauto.model.finance.TransactionType;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Layanan Audit Trail yang mengimplementasikan {@link DealershipEventListener} (Observer Pattern).
 * Secara otomatis mencatat setiap transaksi dari {@link DealershipService} dan menghitung omzet dealer.
 * <p>
 * Konsep OOP: <b>Observer Pattern</b>, <b>Encapsulation</b>, &amp; <b>Single Responsibility Principle</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.1
 */
public class AuditLogService implements DealershipEventListener {

    private final List<Transaction> history = new ArrayList<>();

    @Override
    public void onTransactionRecorded(Transaction transaction) {
        if (transaction != null) {
            history.add(transaction);
        }
    }

    /**
     * Mengembalikan seluruh log transaksi secara read-only.
     *
     * @return daftar transaksi yang tidak dapat dimodifikasi
     */
    public List<Transaction> getHistory() {
        return Collections.unmodifiableList(history);
    }

    /**
     * Mengembalikan log transaksi dari yang terbaru ke yang terlama.
     *
     * @return daftar transaksi terurut terbalik secara read-only
     */
    public List<Transaction> getHistoryNewestFirst() {
        List<Transaction> reversed = new ArrayList<>(history);
        Collections.reverse(reversed);
        return Collections.unmodifiableList(reversed);
    }

    /**
     * Menghitung total pendapatan kotor (gross revenue) dealer dari pembelian unit dan layanan servis berkala.
     *
     * @return total pendapatan kotor dalam rupiah
     */
    public double getTotalDealershipRevenue() {
        return history.stream()
                .filter(t -> t.getType() == TransactionType.PURCHASE || t.getType() == TransactionType.SERVICE)
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    /**
     * Menghitung total pengeluaran insentif, cashback, reward harian, bonus test drive, dan pembelian trade-in.
     *
     * @return total pengeluaran insentif dan pembelian kembali dalam rupiah
     */
    public double getTotalDealershipPayouts() {
        return history.stream()
                .filter(t -> t.getType() == TransactionType.TRADE_IN
                        || t.getType() == TransactionType.VIP_REWARD
                        || t.getType() == TransactionType.TEST_DRIVE_BONUS
                        || t.getType() == TransactionType.CASHBACK)
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    /**
     * Menghitung pendapatan bersih (net revenue = gross revenue - payouts) dealer.
     *
     * @return pendapatan bersih dealer dalam rupiah
     */
    public double getNetDealershipRevenue() {
        return getTotalDealershipRevenue() - getTotalDealershipPayouts();
    }

    /**
     * Mengembalikan jumlah total aktivitas transaksi yang tercatat di log audit.
     *
     * @return jumlah rekaman transaksi
     */
    public int getTotalRecordedCount() {
        return history.size();
    }
}
