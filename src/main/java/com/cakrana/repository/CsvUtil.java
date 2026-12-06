package com.cakrana.repository;

import com.cakrana.exception.DataTidakValidException;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

/** Alat bantu untuk semua Konverter: aturan pemisah dan pengubahan teks ke angka/tanggal/jam. */
public final class CsvUtil {

    public static final String PEMISAH = ";";

    private CsvUtil() { }

    /** Tanda titik koma di dalam teks diganti koma (aturan bagian 7). Pindah baris diganti spasi. */
    public static String bersih(String teks) {
        if (teks == null) return "";
        return teks.replace(";", ",").replace("\r", " ").replace("\n", " ");
    }

    /** Memecah satu baris menjadi kolom. Gagal bila kolomnya kurang dari yang dibutuhkan. */
    public static String[] pisah(String baris, int jumlahKolom, String namaData) {
        String[] kolom = baris.split(PEMISAH, -1);
        if (kolom.length < jumlahKolom) {
            throw new DataTidakValidException("Data " + namaData + " butuh " + jumlahKolom
                    + " kolom, tetapi hanya ada " + kolom.length + ".");
        }
        return kolom;
    }

    public static String gabung(Object... kolom) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < kolom.length; i++) {
            if (i > 0) sb.append(PEMISAH);
            sb.append(kolom[i] == null ? "" : kolom[i].toString());
        }
        return sb.toString();
    }

    public static int keInt(String teks, String namaKolom) {
        try {
            return Integer.parseInt(teks.trim());
        } catch (NumberFormatException e) {
            throw new DataTidakValidException("Kolom " + namaKolom + " harus angka bulat, isinya \"" + teks + "\".");
        }
    }

    public static long keLong(String teks, String namaKolom) {
        try {
            return Long.parseLong(teks.trim());
        } catch (NumberFormatException e) {
            throw new DataTidakValidException("Kolom " + namaKolom + " harus angka, isinya \"" + teks + "\".");
        }
    }

    public static boolean keBoolean(String teks, String namaKolom) {
        String t = teks.trim();
        if (t.equals("true")) return true;
        if (t.equals("false")) return false;
        throw new DataTidakValidException("Kolom " + namaKolom + " harus true atau false, isinya \"" + teks + "\".");
    }

    /** Tanggal ISO, misalnya 2026-11-12. */
    public static LocalDate keTanggal(String teks, String namaKolom) {
        try {
            return LocalDate.parse(teks.trim());
        } catch (DateTimeParseException e) {
            throw new DataTidakValidException("Kolom " + namaKolom + " bukan tanggal yang benar (contoh 2026-11-12), isinya \"" + teks + "\".");
        }
    }

    /** Tanggal boleh kosong (menghasilkan null). */
    public static LocalDate keTanggalAtauNull(String teks, String namaKolom) {
        return teks.isBlank() ? null : keTanggal(teks, namaKolom);
    }

    /** Jam, misalnya 14:00. */
    public static LocalTime keJam(String teks, String namaKolom) {
        try {
            return LocalTime.parse(teks.trim());
        } catch (DateTimeParseException e) {
            throw new DataTidakValidException("Kolom " + namaKolom + " bukan jam yang benar (contoh 14:00), isinya \"" + teks + "\".");
        }
    }

    public static LocalTime keJamAtauNull(String teks, String namaKolom) {
        return teks.isBlank() ? null : keJam(teks, namaKolom);
    }
}
