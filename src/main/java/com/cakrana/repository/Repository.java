package com.cakrana.repository;

import java.io.IOException;
import java.util.List;

/** Pola GENERIC: satu interface untuk semua tipe data. Pemilik: Anggota 3. */
public interface Repository<T> {
    List<T> muat() throws IOException;
    void simpan(List<T> data) throws IOException;
}
