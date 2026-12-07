package com.cakrana.model;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

public class Kebiasaan extends Aktivitas {
    private final List<PeriodeFrekuensi> daftarPeriode;
    private final Set<LocalDate> tanggalSelesai;
    private boolean arsip;

    // Konstruktor untuk membuat kebiasaan baru
    public Kebiasaan(String nama, Frekuensi frekuensiAwal, LocalDate tanggalMulai) {
        super(nama);
        if (frekuensiAwal == null || tanggalMulai == null) {
            throw new IllegalArgumentException("Frekuensi awal dan tanggal mulai tidak boleh kosong.");
        }
        this.daftarPeriode = new ArrayList<>();
        this.daftarPeriode.add(new PeriodeFrekuensi(tanggalMulai, frekuensiAwal));
        this.tanggalSelesai = new HashSet<>();
        this.arsip = false;
    }

    // Konstruktor untuk memuat data lama dari file CSV
    public Kebiasaan(String id, String nama, List<PeriodeFrekuensi> daftarPeriode,
                     Set<LocalDate> tanggalSelesai, boolean arsip) {
        super(id, nama);
        if (daftarPeriode == null || daftarPeriode.isEmpty()) {
            throw new IllegalArgumentException("Kebiasaan harus memiliki minimal satu periode frekuensi.");
        }
        this.daftarPeriode = new ArrayList<>(daftarPeriode);
        this.daftarPeriode.sort(Comparator.comparing(PeriodeFrekuensi::getTanggalMulai));
        this.tanggalSelesai = (tanggalSelesai != null) ? new HashSet<>(tanggalSelesai) : new HashSet<>();
        this.arsip = arsip;
    }

    @Override
    public String jenis() {
        return "Kebiasaan";
    }

    public LocalDate getTanggalMulai() {
        return daftarPeriode.getFirst().getTanggalMulai();
    }

    // Mencari frekuensi yang berlaku pada tanggal tertentu (untuk perhitungan riwayat & statistik)
    public Frekuensi getFrekuensiPada(LocalDate tanggal) {
        if (tanggal == null) {
            return null;
        }
        for (int i = daftarPeriode.size() - 1; i >= 0; i--) {
            PeriodeFrekuensi periode = daftarPeriode.get(i);
            if (periode.berlakuPada(tanggal)) {
                return periode.getFrekuensi();
            }
        }
        return null; // Tanggal berada sebelum kebiasaan ini dibuat
    }

    public Frekuensi getFrekuensiAktif(LocalDate hariIni) {
        Frekuensi aktif = getFrekuensiPada(hariIni);
        return (aktif != null) ? aktif : daftarPeriode.getLast().getFrekuensi();
    }

    // Aturan Bagian 4.1: mengubah frekuensi berlaku mulai Senin berikutnya
    public void ubahFrekuensi(Frekuensi frekuensiBaru, LocalDate hariIni) {
        if (frekuensiBaru == null || hariIni == null) {
            throw new IllegalArgumentException("Frekuensi baru dan tanggal acuan tidak boleh kosong.");
        }
        LocalDate seninBerikutnya = hariIni.with(TemporalAdjusters.next(DayOfWeek.MONDAY));
        PeriodeFrekuensi terakhir = daftarPeriode.getLast();

        // Jika sudah ada jadwal perubahan untuk Senin berikutnya, timpa jadwal tersebut
        if (terakhir.getTanggalMulai().equals(seninBerikutnya)) {
            daftarPeriode.removeLast();
            if (!daftarPeriode.isEmpty() && daftarPeriode.getLast().getFrekuensi().equals(frekuensiBaru)) {
                return;
            }
            daftarPeriode.add(new PeriodeFrekuensi(seninBerikutnya, frekuensiBaru));
            return;
        }

        // Tambahkan periode baru hanya jika frekuensinya memang berbeda dari yang aktif
        if (!terakhir.getFrekuensi().equals(frekuensiBaru)) {
            daftarPeriode.add(new PeriodeFrekuensi(seninBerikutnya, frekuensiBaru));
        }
    }

    // Mengecek apakah kotak pada tanggal tertentu boleh dicentang pada hariIni
    public boolean bolehDicentang(LocalDate tanggal, LocalDate hariIni) {
        if (tanggal == null || hariIni == null || tanggal.isAfter(hariIni)) {
            return false; // Hari depan terkunci
        }
        Frekuensi frekuensi = getFrekuensiPada(tanggal);
        if (frekuensi == null) {
            frekuensi = getFrekuensiAktif(hariIni);
        }
        return frekuensi != null && frekuensi.bolehDicentangPada(tanggal);
    }

    public void tandaiSelesai(LocalDate tanggal, LocalDate hariIni) {
        if (!bolehDicentang(tanggal, hariIni)) {
            throw new IllegalArgumentException("Tanggal " + tanggal + " tidak dapat dicentang.");
        }
        tanggalSelesai.add(tanggal);
    }

    public void batalSelesai(LocalDate tanggal) {
        tanggalSelesai.remove(tanggal);
    }

    public void toggleSelesai(LocalDate tanggal, LocalDate hariIni) {
        if (tanggalSelesai.contains(tanggal)) {
            batalSelesai(tanggal);
        } else {
            tandaiSelesai(tanggal, hariIni);
        }
    }

    public boolean isSelesaiPada(LocalDate tanggal) {
        return tanggalSelesai.contains(tanggal);
    }

    public boolean isArsip() {
        return arsip;
    }

    public void setArsip(boolean arsip) {
        this.arsip = arsip;
    }

    public List<PeriodeFrekuensi> getDaftarPeriode() {
        return Collections.unmodifiableList(daftarPeriode);
    }

    public Set<LocalDate> getTanggalSelesai() {
        return Collections.unmodifiableSet(tanggalSelesai);
    }
}
