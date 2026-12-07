package eepisauto.model.finance;

/**
 * Enum kategori aktivitas finansial dan operasional pada sistem EEPIS Auto.
 * <p>
 * Konsep OOP: <b>Rich Enum Types</b> (menggantikan magic strings).
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.0
 */
public enum TransactionType {

    PURCHASE("PEMBELIAN", "-"),
    SERVICE("SERVIS", "-"),
    TRADE_IN("TRADE-IN", "+"),
    TEST_DRIVE_BONUS("BONUS TEST DRIVE", "+"),
    VIP_REWARD("KLAIM VIP BONUS", "+"),
    CASHBACK("CASHBACK VIP", "+"),
    RESTOCK("RESTOCK ADMIN", "");

    private final String label;
    private final String amountPrefix;

    TransactionType(String label, String amountPrefix) {
        this.label = label;
        this.amountPrefix = amountPrefix;
    }

    public String getLabel() {
        return label;
    }

    public String getAmountPrefix() {
        return amountPrefix;
    }
}
