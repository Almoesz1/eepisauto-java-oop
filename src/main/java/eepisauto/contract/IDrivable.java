package eepisauto.contract;

import eepisauto.model.vehicle.DrivingProfile;

/**
 * Kontrak perilaku berkendara untuk modul simulasi Test Drive 2D.
 * Memutus ketergantungan pada pengecekan {@code instanceof} di game engine.
 * <p>
 * Konsep OOP: <b>Abstraction</b> &amp; <b>Polymorphism</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.0
 */
public interface IDrivable {

    /**
     * Mengembalikan nama lengkap entitas berkendara untuk ditampilkan pada antarmuka simulasi.
     *
     * @return nama lengkap kendaraan
     */
    String getFullName();

    /**
     * Menghasilkan kutipan karakteristik dan suara khas kendaraan saat uji coba.
     *
     * @return teks deskripsi pengalaman test drive
     */
    String testDrive();

    /**
     * Mengembalikan profil fisika dan visual kendaraan untuk simulasi Test Drive.
     *
     * @return objek {@link DrivingProfile} yang terenkapsulasi
     */
    DrivingProfile getDrivingProfile();
}
