package eepisauto.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Implementasi in-memory dari {@link Repository} berbasis koleksi Java dan Stream API.
 * <p>
 * Konsep OOP: <b>Generics</b> &amp; <b>Encapsulation</b>.
 *
 * @param <T> tipe entitas yang disimpan
 * @author Kelompok 3 (Mustofa Barakbah &amp; Reza Ali Muhammad)
 * @version 3.1
 */
public class InMemoryRepository<T> implements Repository<T> {

    private final List<T> items = new ArrayList<>();

    @Override
    public void add(T item) {
        items.add(Objects.requireNonNull(item, "Item repositori tidak boleh null"));
    }

    @Override
    public boolean remove(T item) {
        return items.remove(item);
    }

    @Override
    public List<T> findAll() {
        return Collections.unmodifiableList(items);
    }

    @Override
    public List<T> findBy(Predicate<T> predicate) {
        Objects.requireNonNull(predicate, "Predicate tidak boleh null");
        return items.stream().filter(predicate).collect(Collectors.toList());
    }

    @Override
    public int count() {
        return items.size();
    }
}
