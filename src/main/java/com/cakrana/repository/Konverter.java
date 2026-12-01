package com.cakrana.repository;

/** Mengubah objek T menjadi satu baris teks, dan sebaliknya. Pemilik: Anggota 3. */
public interface Konverter<T> {
    String keBaris(T objek);
    T dariBaris(String baris);
}
