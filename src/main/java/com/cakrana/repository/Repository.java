package com.cakrana.repository;

import java.util.List;
import java.util.function.Predicate;

/**
 * Kontrak "tempat penyimpanan" untuk tipe apa pun (Generic). CRUD = Create, Read, Update, Delete.
 *
 * @param <T> tipe data yang disimpan
 */
public interface Repository<T> {

    /** Read: baca semua data. File belum ada berarti daftar kosong. */
    List<T> muatSemua();

    /** Tulis ulang seluruh isi dengan daftar ini. */
    void simpanSemua(List<T> data);

    /** Create: tambahkan satu data di akhir. */
    void tambah(T item);

    /** Update: ganti data pertama yang cocok dengan {@code baru}. Mengembalikan false bila tidak ketemu. */
    boolean ubah(Predicate<T> cocok, T baru);

    /** Delete: hapus semua data yang cocok. Mengembalikan jumlah yang terhapus. */
    int hapus(Predicate<T> cocok);
}
