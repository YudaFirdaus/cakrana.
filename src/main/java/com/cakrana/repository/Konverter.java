package com.cakrana.repository;

/**
 * Penerjemah dua arah antara objek dan SATU baris teks CSV.
 * Tiap tipe data punya Konverter sendiri; CsvRepository tinggal memakainya.
 *
 * @param <T> tipe objek yang diterjemahkan
 */
public interface Konverter<T> {

    /** Objek menjadi satu baris teks (tanpa tanda pindah baris). */
    String keBaris(T objek);

    /** Satu baris teks menjadi objek. Melempar DataTidakValidException bila isinya salah. */
    T dariBaris(String baris);
}
