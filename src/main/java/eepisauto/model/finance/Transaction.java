package eepisauto.model.finance;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Entitas rekaman transaksi imutabel dengan generator nomor faktur otomatis berbasis anggota {@code static}.
 * <p>
 * Konsep OOP: <b>Immutability</b>, <b>Static Members</b>, <b>Composition</b>,
 * <b>Constructor Overloading</b>, serta {@code equals/hashCode/toString}.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.0
 */
public final class Transaction {

    private static final AtomicInteger SEQUENCE = new AtomicInteger(0);
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private final String invoiceId;
    private final LocalDateTime timestamp;
    private final TransactionType type;
    private final String actorName;
    private final String description;
    private final double amount;
    private final PaymentBreakdown breakdown;

    /**
     * Konstruktor ringkas untuk transaksi tanpa rincian faktur pembelian (overloaded constructor).
     */
    public Transaction(TransactionType type, String actorName, String description, double amount) {
        this(type, actorName, description, amount, null);
    }

    /**
     * Konstruktor lengkap untuk transaksi beserta komposisi {@link PaymentBreakdown}.
     */
    public Transaction(
            TransactionType type,
            String actorName,
            String description,
            double amount,
            PaymentBreakdown breakdown) {
        this.invoiceId = generateNextInvoiceId();
        this.timestamp = LocalDateTime.now();
        this.type = Objects.requireNonNull(type, "TransactionType tidak boleh null");
        this.actorName = (actorName == null || actorName.trim().isEmpty()) ? "System" : actorName.trim();
        this.description = (description == null) ? "" : description.trim();
        this.amount = amount;
        this.breakdown = breakdown;
    }

    private static String generateNextInvoiceId() {
        int next = SEQUENCE.incrementAndGet();
        return String.format("INV-%d-%04d", LocalDateTime.now().getYear(), next);
    }

    /**
     * Mengembalikan total transaksi yang telah diterbitkan selama aplikasi berjalan.
     *
     * @return jumlah nomor faktur yang dibuat
     */
    public static int getTotalTransactionsIssued() {
        return SEQUENCE.get();
    }

    public String getInvoiceId() {
        return invoiceId;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getFormattedTimestamp() {
        return timestamp.format(TIME_FORMATTER);
    }

    public TransactionType getType() {
        return type;
    }

    public String getActorName() {
        return actorName;
    }

    public String getDescription() {
        return description;
    }

    public double getAmount() {
        return amount;
    }

    public PaymentBreakdown getBreakdown() {
        return breakdown;
    }

    /**
     * Memformat transaksi menjadi baris log terstruktur untuk tampilan Audit Trail / Riwayat.
     *
     * @return baris log rapi
     */
    public String toFormattedLogLine() {
        String amountPart = amount > 0
                ? String.format(" (%sRp %,.0f)", type.getAmountPrefix(), amount)
                : "";
        return String.format("[%s] %-16s | %s%s", invoiceId, type.getLabel(), description, amountPart);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Transaction)) return false;
        Transaction that = (Transaction) o;
        return Objects.equals(invoiceId, that.invoiceId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(invoiceId);
    }

    @Override
    public String toString() {
        return toFormattedLogLine();
    }
}
