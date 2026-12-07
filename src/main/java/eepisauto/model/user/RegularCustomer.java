package eepisauto.model.user;

/**
 * Pelanggan Tier Standar (Regular Customer).
 * Tidak mendapatkan diskon pembelian, namun tetap berhak atas reward harian Rp 1.000.000.
 * <p>
 * Konsep OOP: <b>Inheritance</b> &amp; <b>Polymorphism (Method Overriding)</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.1
 */
public class RegularCustomer extends Customer {

    public RegularCustomer(String id, String name, double balance) {
        super(id, name, balance);
    }

    @Override
    public String getTierName() {
        return "Regular Tier";
    }

    @Override
    public double calculateDiscount(double price) {
        return 0.0;
    }

    @Override
    public double getDailyRewardAmount() {
        return 1_000_000.0;
    }

    @Override
    protected String applyBonus(double finalPrice) {
        return "- (Tier Reguler tidak mendapat bonus khusus)";
    }

    @Override
    public void displayProfile() {
        System.out.println("Login: Regular Customer [" + getName() + "]");
    }
}
