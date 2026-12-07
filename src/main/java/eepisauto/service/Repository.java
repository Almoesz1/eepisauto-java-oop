package eepisauto.service;

import java.util.List;
import java.util.function.Predicate;

/**
 * Antarmuka repositori generik untuk penyimpanan dan pencarian koleksi entitas.
 * <p>
 * Konsep OOP: <b>Generics</b> &amp; <b>Dependency Inversion Principle</b>.
 *
 * @param <T> tipe entitas yang dikelola
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.1
 */
public interface Repository<T> {

    void add(T item);

    boolean remove(T item);

    List<T> findAll();

    List<T> findBy(Predicate<T> predicate);

    int count();
}
