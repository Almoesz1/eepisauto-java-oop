package eepisauto.model.user;

/**
 * Pelanggan Tier Prioritas Menengah (Silver VIP).
 * Mendapatkan diskon 3%, bonus servis 1 tahun, dan reward harian Rp 10.000.000.
 * <p>
 * Konsep OOP: <b>Inheritance</b> &amp; <b>Polymorphism (Method Overriding)</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.0
 */
public class SilverCustomer extends Customer {

    public SilverCustomer(String id, String name, double balance) {
        super(id, name, balance);
    }

    @Override
    public String getTierName() {
        return "Silver VIP";
    }

    @Override
    public double calculateDiscount(double price) {
        return price * 0.03;
    }

    @Override
    public double getDailyRewardAmount() {
        return 10_000_000.0;
    }

    @Override
    protected String applyBonus(double finalPrice) {
        return "Gratis Servis 1 Tahun & Merchandise Jaket EepisAuto";
    }

    @Override
    public void displayProfile() {
        System.out.println("Login: Silver VIP [" + getName() + "]");
    }
}
