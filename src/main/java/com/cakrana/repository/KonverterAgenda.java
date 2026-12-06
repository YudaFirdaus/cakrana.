package com.cakrana.repository;

import com.cakrana.exception.DataTidakValidException;
import com.cakrana.model.Aktivitas;
import com.cakrana.model.Jadwal;
import com.cakrana.model.Tugas;

/**
 * agenda.csv memuat dua jenis (Tugas dan Jadwal) dalam satu file.
 * Kolom pertama menyebut jenisnya (TUGAS atau JADWAL), lalu baris diserahkan ke konverter yang sesuai.
 */
public class KonverterAgenda implements Konverter<Aktivitas> {

    private final KonverterTugas konverterTugas = new KonverterTugas();
    private final KonverterJadwal konverterJadwal = new KonverterJadwal();

    @Override
    public String keBaris(Aktivitas a) {
        if (a instanceof Tugas t) return konverterTugas.keBaris(t);
        if (a instanceof Jadwal j) return konverterJadwal.keBaris(j);
        throw new DataTidakValidException("Hanya Tugas dan Jadwal yang disimpan di agenda.csv.");
    }

    @Override
    public Aktivitas dariBaris(String baris) {
        String jenis = baris.split(CsvUtil.PEMISAH, -1)[0].trim();
        switch (jenis) {
            case "TUGAS":
                return konverterTugas.dariBaris(baris);
            case "JADWAL":
                return konverterJadwal.dariBaris(baris);
            default:
                throw new DataTidakValidException("Jenis agenda tidak dikenal: \"" + jenis + "\" (harus TUGAS atau JADWAL).");
        }
    }
}
