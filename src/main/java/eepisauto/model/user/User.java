package eepisauto.model.user;

import java.util.Objects;

/**
 * Superclass abstrak untuk seluruh entitas Pengguna pada ekosistem EEPIS Auto
 * (baik {@link Customer} maupun {@link DealerAdmin}).
 * <p>
 * Konsep OOP: <b>Abstraction</b>, <b>Strict Encapsulation</b>, &amp; <b>Hierarchical Inheritance</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.1
 */
public abstract class User {

    private final String id;
    private final String name;

    /**
     * Mengonstruksi pengguna dengan nomor identitas dan nama lengkap tervalidasi.
     *
     * @param id nomor identitas unik (NRP/KTP/NIP)
     * @param name nama lengkap pengguna
     */
    protected User(String id, String name) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("ID pengguna tidak boleh kosong.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama pengguna tidak boleh kosong.");
        }
        this.id = id.trim();
        this.name = name.trim();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    /**
     * Mengembalikan label peran atau tier pengguna (misalnya "Gold VVIP" atau "Dealer Admin").
     *
     * @return label peran pengguna
     */
    public abstract String getRoleLabel();

    /**
     * Menampilkan ringkasan profil pengguna ke output konsol standar.
     */
    public abstract void displayProfile();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        User user = (User) o;
        return id.equalsIgnoreCase(user.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getClass(), id.toLowerCase());
    }

    @Override
    public String toString() {
        return name + " (" + id + ") - " + getRoleLabel();
    }
}
