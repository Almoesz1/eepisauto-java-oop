package eepisauto.service;

import eepisauto.exception.InvalidTransactionException;
import eepisauto.model.user.Customer;
import eepisauto.model.user.DealerAdmin;
import eepisauto.model.user.GoldCustomer;
import eepisauto.model.user.RegularCustomer;
import eepisauto.model.user.SilverCustomer;

/**
 * Factory class untuk menginstansiasi objek {@link Customer} berdasarkan saldo awal
 * serta {@link DealerAdmin} tanpa mencemari lapisan Controller dengan logika pembuatan objek.
 * <p>
 * Konsep OOP: <b>Factory Design Pattern</b> &amp; <b>Single Responsibility Principle</b>.
 *
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.0
 */
public final class CustomerFactory {

    public static final double SILVER_THRESHOLD = 1_000_000_000.0;
    public static final double GOLD_THRESHOLD = 3_000_000_000.0;

    private CustomerFactory() {
        // Factory utility class
    }

    /**
     * Membuat instance {@link Customer} konkret (Gold, Silver, atau Regular) secara otomatis
     * berdasarkan saldo awal rekening.
     *
     * @param id nomor identitas pelanggan
     * @param name nama lengkap pelanggan
     * @param balance saldo awal rekening
     * @return instance konkret {@link Customer}
     * @throws InvalidTransactionException jika nama kosong atau saldo negatif
     */
    public static Customer createCustomer(String id, String name, double balance) throws InvalidTransactionException {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidTransactionException("Nama pelanggan wajib diisi.");
        }
        if (balance < 0) {
            throw new InvalidTransactionException("Saldo rekening tidak boleh negatif.");
        }
        if (balance >= GOLD_THRESHOLD) {
            return new GoldCustomer(id, name, balance);
        } else if (balance >= SILVER_THRESHOLD) {
            return new SilverCustomer(id, name, balance);
        } else {
            return new RegularCustomer(id, name, balance);
        }
    }

    /**
     * Membuat instance {@link DealerAdmin} tervalidasi.
     */
    public static DealerAdmin createAdmin(String id, String name, String department) throws InvalidTransactionException {
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidTransactionException("Nama staff admin wajib diisi.");
        }
        return new DealerAdmin(id, name, department);
    }
}
