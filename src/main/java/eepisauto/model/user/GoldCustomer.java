package eepisauto.model.user;

/**
 * Pelanggan Kasta Tertinggi (Gold VVIP).
 * Mendapatkan diskon 8%, cashback saldo instan 2% melalui hook terenkapsulasi {@link #creditCashback(double)},
 * asuransi all-risk 3 tahun, dan reward harian Rp 50.000.000.
 * <p>
 * Konsep OOP: <b>Inheritance</b>, <b>Encapsulation</b>, &amp; <b>Polymorphism (Method Overriding)</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.1
 */
public class GoldCustomer extends Customer {

    public GoldCustomer(String id, String name, double balance) {
        super(id, name, balance);
    }

    @Override
    public String getTierName() {
        return "Gold VVIP";
    }

    @Override
    public double calculateDiscount(double price) {
        return price * 0.08;
    }

    @Override
    public double getDailyRewardAmount() {
        return 50_000_000.0;
    }

    @Override
    public double calculateCashback(double finalPrice) {
        return finalPrice * 0.02;
    }

    @Override
    protected String applyBonus(double finalPrice) {
        double cashback = calculateCashback(finalPrice);
        creditCashback(cashback);
        return "Cashback Saldo Rp " + String.format("%,.0f", cashback) + " & Asuransi All-Risk 3 Thn";
    }

    @Override
    public void displayProfile() {
        System.out.println("Login: Gold VVIP [" + getName() + "]");
    }
}
