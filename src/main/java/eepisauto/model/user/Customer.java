package eepisauto.model.user;

import eepisauto.exception.DealershipException;
import eepisauto.exception.InvalidTransactionException;
import eepisauto.exception.OutOfStockException;
import eepisauto.model.finance.BankAccount;
import eepisauto.model.finance.PaymentBreakdown;
import eepisauto.model.finance.PromoCode;
import eepisauto.model.finance.ServicePackage;
import eepisauto.model.finance.Transaction;
import eepisauto.model.finance.TransactionType;
import eepisauto.model.vehicle.Vehicle;
import java.util.List;

/**
 * Superclass abstrak Pelanggan (Customer) pada sistem EEPIS Auto VIP Dealership.
 * <p>
 * Mengomposisikan {@link BankAccount} dan {@link Garage} secara {@code private} sehingga
 * tidak ada satu pun komponen eksternal yang bisa memodifikasi saldo atau koleksi kendaraan
 * secara langsung. Menyediakan Template Method {@code final} {@link #buyVehicle(Vehicle, String)}
 * serta Method Overloading untuk pembelian, servis, dan trade-in.
 * <p>
 * Konsep OOP: <b>Abstraction</b>, <b>Strict Encapsulation</b>, <b>Composition</b>,
 * <b>Template Method Pattern</b>, <b>Method Overloading</b>, &amp; <b>Runtime Polymorphism</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.1
 */
public abstract class Customer extends User {

    private final BankAccount account;
    private final Garage garage;
    private boolean dailyRewardClaimed;

    /**
     * Konstruktor internal terproteksi untuk menginisialisasi akun pelanggan beserta brankas saldo dan garasi.
     *
     * @param id identitas unik pelanggan
     * @param name nama lengkap pelanggan
     * @param initialBalance saldo awal dalam rupiah
     */
    protected Customer(String id, String name, double initialBalance) {
        super(id, name);
        this.account = new BankAccount(initialBalance);
        this.garage = new Garage();
        this.dailyRewardClaimed = false;
    }

    /**
     * Mengembalikan saldo terkini pada rekening {@link BankAccount} pelanggan.
     *
     * @return saldo aktif dalam rupiah
     */
    public double getBankBalance() {
        return account.getBalance();
    }

    /**
     * Mengembalikan jumlah unit kendaraan yang tersimpan di garasi pelanggan.
     *
     * @return jumlah kendaraan di garasi
     */
    public int getGarageSize() {
        return garage.size();
    }

    /**
     * Memeriksa apakah garasi pelanggan belum memiliki kendaraan.
     *
     * @return {@code true} jika garasi kosong
     */
    public boolean isGarageEmpty() {
        return garage.isEmpty();
    }

    /**
     * Menghitung total nilai aset kendaraan di garasi berdasarkan harga OTR.
     *
     * @return total nilai aset dalam rupiah
     */
    public double getTotalAssetValue() {
        return garage.getTotalAssetValue();
    }

    /**
     * Menghitung akumulasi estimasi pajak seluruh kendaraan di garasi secara polimorfis.
     *
     * @return total estimasi pajak dalam rupiah
     */
    public double getTotalEstimatedTax() {
        return garage.getTotalEstimatedTax();
    }

    /**
     * Memeriksa apakah pelanggan memiliki kendaraan tertentu di dalam garasinya.
     *
     * @param vehicle kendaraan yang dicek kepemilikannya
     * @return {@code true} jika kendaraan ada di garasi
     */
    public boolean ownsVehicle(Vehicle vehicle) {
        return garage.contains(vehicle);
    }

    /**
     * Mengembalikan daftar seluruh kendaraan di garasi secara <i>read-only</i>.
     *
     * @return unmodifiable list berisi daftar kendaraan milik pelanggan
     */
    public List<Vehicle> getGarageVehicles() {
        return garage.getVehicles();
    }

    /**
     * Memeriksa apakah reward harian VIP untuk sesi ini sudah diklaim.
     *
     * @return {@code true} jika reward harian sudah diklaim
     */
    public boolean isDailyRewardClaimed() {
        return dailyRewardClaimed;
    }

    @Override
    public String getRoleLabel() {
        return getTierName();
    }

    /**
     * Hook internal terproteksi bagi subclass (seperti {@link GoldCustomer}) untuk mengkreditkan cashback.
     *
     * @param cashbackAmount nominal cashback yang dikembalikan ke saldo
     */
    protected void creditCashback(double cashbackAmount) {
        if (cashbackAmount > 0) {
            try {
                account.deposit(cashbackAmount);
            } catch (InvalidTransactionException ignored) {
                // Sudah divalidasi cashbackAmount > 0
            }
        }
    }

    /**
     * Mengembalikan nama tier keanggotaan pelanggan (misalnya Regular, Silver, atau Gold VVIP).
     *
     * @return label tier pelanggan
     */
    public abstract String getTierName();

    /**
     * Menghitung nominal diskon tier pelanggan terhadap harga dasar kendaraan.
     *
     * @param price harga dasar kendaraan dalam rupiah
     * @return nominal diskon dalam rupiah
     */
    public abstract double calculateDiscount(double price);

    /**
     * Menghitung nominal cashback saldo instan setelah transaksi pembelian (default 0 untuk tier non-cashback).
     *
     * @param finalPrice total akhir yang dibayarkan pelanggan
     * @return nominal cashback dalam rupiah
     */
    public double calculateCashback(double finalPrice) {
        return 0.0;
    }

    /**
     * Hook terproteksi untuk menerapkan bonus pasca-pembelian sesuai tier (misalnya cashback atau asuransi VIP).
     *
     * @param finalPrice total akhir yang dibayarkan pelanggan
     * @return deskripsi bonus yang diberikan kepada pelanggan
     */
    protected abstract String applyBonus(double finalPrice);

    /**
     * Mengembalikan besaran bonus harian VIP sesuai tier pelanggan (polimorfis, tanpa {@code instanceof}).
     *
     * @return nominal reward harian dalam rupiah
     */
    public abstract double getDailyRewardAmount();

    /**
     * Menghitung simulasi rincian pembayaran sebelum transaksi dieksekusi (tidak mengubah saldo/stok).
     *
     * @param vehicle kendaraan yang akan dibeli
     * @param rawPromoCode kode promo opsional (boleh null atau kosong)
     * @return objek {@link PaymentBreakdown} berisi estimasi rincian harga
     * @throws InvalidTransactionException jika kode promo tidak valid atau tidak memenuhi syarat
     */
    public PaymentBreakdown previewPurchase(Vehicle vehicle, String rawPromoCode) throws InvalidTransactionException {
        if (vehicle == null) {
            throw new InvalidTransactionException("Kendaraan tidak valid.");
        }
        double basePrice = vehicle.getPrice();
        double tierDiscount = calculateDiscount(basePrice);

        String appliedPromoName = null;
        double promoDiscount = 0.0;
        if (rawPromoCode != null && !rawPromoCode.trim().isEmpty()) {
            PromoCode promo = PromoCode.parse(rawPromoCode);
            promoDiscount = promo.calculateDiscount(vehicle);
            appliedPromoName = promo.name();
        }

        double netBeforeTax = Math.max(0.0, basePrice - tierDiscount - promoDiscount);
        double tax = vehicle.calculateTax(netBeforeTax);
        double finalTotal = netBeforeTax + tax;

        return new PaymentBreakdown(
                basePrice,
                tierDiscount,
                appliedPromoName,
                promoDiscount,
                vehicle.getTaxRate(),
                tax,
                finalTotal,
                "Sesuai tier " + getTierName());
    }

    /**
     * Method Overloading (Compile-Time Polymorphism): membeli kendaraan tanpa kode promo.
     *
     * @param vehicle kendaraan yang dibeli
     * @return objek {@link Transaction} beserta rincian pembayaran
     * @throws DealershipException jika stok habis atau saldo tidak mencukupi
     */
    public final Transaction buyVehicle(Vehicle vehicle) throws DealershipException {
        return buyVehicle(vehicle, null);
    }

    /**
     * Template Method ({@code final}) untuk proses pembelian kendaraan atomik dengan kode promo opsional.
     * Alur validasi dan transaksi dikunci di superclass, sementara diskon &amp; bonus ditentukan secara polimorfis oleh subclass.
     *
     * @param vehicle kendaraan yang dibeli
     * @param rawPromoCode kode promo opsional (null/kosong jika tidak memakai promo)
     * @return objek {@link Transaction} yang tercatat lengkap dengan {@link PaymentBreakdown}
     * @throws DealershipException jika stok habis, promo invalid, atau saldo kurang
     */
    public final Transaction buyVehicle(Vehicle vehicle, String rawPromoCode) throws DealershipException {
        if (vehicle == null) {
            throw new InvalidTransactionException("Kendaraan yang dipilih tidak boleh null.");
        }
        if (vehicle.getStock() <= 0) {
            throw new OutOfStockException(vehicle.getFullName());
        }

        PaymentBreakdown preview = previewPurchase(vehicle, rawPromoCode);

        // 1. Validasi & autodebet saldo (melempar InsufficientBalanceException jika dana kurang)
        account.withdraw(preview.getFinalTotal());

        // 2. Kurangi stok fisik dan tambahkan unit ke garasi terenkapsulasi
        vehicle.decreaseStock();
        garage.addVehicle(vehicle);

        // 3. Terapkan bonus tier secara polimorfis SETELAH transaksi sukses
        String bonusDescription = applyBonus(preview.getFinalTotal());

        PaymentBreakdown finalBreakdown = new PaymentBreakdown(
                preview.getBasePrice(),
                preview.getTierDiscount(),
                preview.getPromoCodeUsed(),
                preview.getPromoDiscount(),
                preview.getTaxRate(),
                preview.getTaxAmount(),
                preview.getFinalTotal(),
                bonusDescription);

        String desc = vehicle.getFullName()
                + (finalBreakdown.hasPromo() ? " [Promo: " + finalBreakdown.getPromoCodeUsed() + "]" : "");

        return new Transaction(
                TransactionType.PURCHASE,
                getName(),
                desc,
                finalBreakdown.getFinalTotal(),
                finalBreakdown);
    }

    /**
     * Method Overloading: melakukan servis berkala dengan paket default {@link ServicePackage#STANDARD}.
     */
    public final Transaction serviceVehicle(Vehicle vehicle) throws DealershipException {
        return serviceVehicle(vehicle, ServicePackage.STANDARD);
    }

    /**
     * Melakukan servis berkala terenkapsulasi dengan paket layanan tertentu.
     * Biaya servis dihitung secara polimorfis berdasarkan tipe kendaraan dan paket servis.
     *
     * @param vehicle kendaraan di garasi milik pelanggan
     * @param servicePackage paket servis yang dipilih
     * @return rekaman {@link Transaction} servis
     * @throws DealershipException jika kendaraan tidak dimiliki atau saldo tidak mencukupi
     */
    public final Transaction serviceVehicle(Vehicle vehicle, ServicePackage servicePackage) throws DealershipException {
        if (vehicle == null || !garage.contains(vehicle)) {
            throw new InvalidTransactionException("Kendaraan tidak ditemukan di garasi Anda.");
        }
        ServicePackage pkg = (servicePackage != null) ? servicePackage : ServicePackage.STANDARD;
        double cost = vehicle.calculateServiceCost(pkg);
        account.withdraw(cost);
        return new Transaction(
                TransactionType.SERVICE,
                getName(),
                vehicle.getFullName() + " · " + pkg.getDisplayName(),
                cost);
    }

    /**
     * Menjual kembali (Trade-In) kendaraan berdasarkan indeks di garasi.
     */
    public final Transaction tradeInVehicle(int garageIndex) throws DealershipException {
        Vehicle carToSell = garage.get(garageIndex);
        double resaleValue = carToSell.calculateTradeInValue();
        garage.removeAt(garageIndex);
        account.deposit(resaleValue);
        return new Transaction(
                TransactionType.TRADE_IN,
                getName(),
                carToSell.getFullName() + " (Depresiasi " + String.format("%.0f%%", carToSell.getDepreciationRate() * 100) + ")",
                resaleValue);
    }

    /**
     * Method Overloading: menjual kembali (Trade-In) kendaraan berdasarkan referensi objeknya.
     */
    public final Transaction tradeInVehicle(Vehicle vehicle) throws DealershipException {
        if (vehicle == null || !garage.contains(vehicle)) {
            throw new InvalidTransactionException("Kendaraan tidak ditemukan di garasi Anda.");
        }
        double resaleValue = vehicle.calculateTradeInValue();
        garage.removeVehicle(vehicle);
        account.deposit(resaleValue);
        return new Transaction(
                TransactionType.TRADE_IN,
                getName(),
                vehicle.getFullName() + " (Depresiasi " + String.format("%.0f%%", vehicle.getDepreciationRate() * 100) + ")",
                resaleValue);
    }

    /**
     * Mengklaim bonus harian VIP satu kali per sesi secara polimorfis tanpa {@code instanceof}.
     *
     * @return rekaman {@link Transaction} klaim reward
     * @throws DealershipException jika bonus sudah pernah diklaim
     */
    public final Transaction claimDailyReward() throws DealershipException {
        if (dailyRewardClaimed) {
            throw new InvalidTransactionException("Bonus harian VIP sudah diklaim pada sesi ini.");
        }
        double reward = getDailyRewardAmount();
        account.deposit(reward);
        dailyRewardClaimed = true;
        return new Transaction(
                TransactionType.VIP_REWARD,
                getName(),
                "Reward Harian " + getTierName(),
                reward);
    }

    /**
     * Menambahkan hadiah koin dari simulasi Test Drive ke rekening secara terenkapsulasi.
     *
     * @param vehicle kendaraan yang diuji coba
     * @param bonusAmount nominal bonus dalam rupiah
     * @return rekaman {@link Transaction} bonus test drive
     * @throws DealershipException jika nominal tidak valid
     */
    public final Transaction creditTestDriveBonus(Vehicle vehicle, double bonusAmount) throws DealershipException {
        if (vehicle == null) {
            throw new InvalidTransactionException("Kendaraan uji coba tidak valid.");
        }
        account.deposit(bonusAmount);
        return new Transaction(
                TransactionType.TEST_DRIVE_BONUS,
                getName(),
                vehicle.getFullName(),
                bonusAmount);
    }
}
