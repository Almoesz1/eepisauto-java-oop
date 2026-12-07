package eepisauto.model.finance;

import eepisauto.contract.IChargeable;
import eepisauto.contract.IRefuelable;
import eepisauto.contract.ITaxable;
import eepisauto.contract.IZeroEmission;
import eepisauto.model.user.Customer;
import eepisauto.model.vehicle.Vehicle;

/**
 * Kelas utilitas pencetak faktur resmi EEPIS Auto VIP Dealership.
 * Menggunakan komposisi {@link Transaction} dan {@link PaymentBreakdown} serta memanfaatkan
 * kontrak kemampuan {@link IChargeable}, {@link IRefuelable}, dan {@link IZeroEmission} secara polimorfis.
 * <p>
 * Konsep OOP: <b>Association</b> &amp; <b>Interface Polymorphism</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.1
 */
public final class TransactionReceipt {

    private TransactionReceipt() {
        // Utility class tidak perlu diinstansiasi
    }

    /**
     * Menghasilkan teks faktur pembelian resmi berdasarkan objek {@link Transaction}.
     *
     * @param customer pelanggan pembeli
     * @param vehicle kendaraan yang dibeli
     * @param transaction rekaman transaksi beserta {@link PaymentBreakdown}
     * @return teks faktur pembelian lengkap
     */
    public static String generateReceipt(Customer customer, Vehicle vehicle, Transaction transaction) {
        PaymentBreakdown b = transaction.getBreakdown();
        StringBuilder sb = new StringBuilder();
        sb.append("=======================================================\n");
        sb.append("          FAKTUR PEMBELIAN - EEPIS AUTO VIP v3.1       \n");
        sb.append("=======================================================\n");
        sb.append("No. Faktur : ").append(transaction.getInvoiceId()).append("\n");
        sb.append("Tanggal    : ").append(transaction.getFormattedTimestamp()).append("\n");
        sb.append("-------------------------------------------------------\n");
        sb.append("DATA PELANGGAN\n");
        sb.append("Nama / ID  : ").append(customer.getName()).append(" (").append(customer.getId()).append(")\n");
        sb.append("Status VIP : ").append(customer.getTierName()).append("\n");
        sb.append("-------------------------------------------------------\n");
        sb.append("DETAIL KENDARAAN\n");
        sb.append("Unit       : ").append(vehicle.getFullName()).append("\n");
        sb.append("Kategori   : ").append(vehicle.getCategory().getDisplayName()).append("\n");
        sb.append("Warna      : ").append(vehicle.getColor()).append("\n");
        sb.append("Spesifikasi: ").append(vehicle.getSpecs()).append("\n");
        if (vehicle instanceof IChargeable) {
            sb.append("Pengisian  : ").append(((IChargeable) vehicle).getChargingInfo()).append("\n");
        }
        if (vehicle instanceof IRefuelable) {
            sb.append("Bahan Bakar: ").append(((IRefuelable) vehicle).getRefuelInfo()).append("\n");
        }
        if (vehicle instanceof IZeroEmission) {
            sb.append("Sertifikasi: ").append(((IZeroEmission) vehicle).getZeroEmissionBadge()).append("\n");
        }
        sb.append("-------------------------------------------------------\n");
        sb.append("RINCIAN PEMBAYARAN\n");
        if (b != null) {
            sb.append(String.format("Harga OTR  : Rp %,.0f\n", b.getBasePrice()));
            sb.append(String.format("Diskon Tier: -Rp %,.0f\n", b.getTierDiscount()));
            if (b.hasPromo()) {
                sb.append(String.format("Promo (%s): -Rp %,.0f\n", b.getPromoCodeUsed(), b.getPromoDiscount()));
            }
            sb.append(String.format("Pajak (%s) : +Rp %,.0f\n", ITaxable.formatRate(b.getTaxRate()), b.getTaxAmount()));
            sb.append(String.format("TOTAL BAYAR: Rp %,.0f\n", b.getFinalTotal()));
            sb.append("-------------------------------------------------------\n");
            sb.append("BONUS & HADIAH (Sesuai Tier)\n");
            sb.append(">> ").append(b.getBonusDescription()).append("\n");
        } else {
            sb.append(String.format("TOTAL BAYAR: Rp %,.0f\n", transaction.getAmount()));
        }
        sb.append("-------------------------------------------------------\n");
        sb.append(String.format("Sisa Saldo : Rp %,.0f\n", customer.getBankBalance()));
        sb.append("=======================================================\n");
        sb.append("    Terima kasih telah berbelanja di EEPIS AUTO!       \n");

        return sb.toString();
    }
}
