package com.cakrana.controller;

import com.cakrana.core.DataManager;
import com.cakrana.model.*;
import com.cakrana.service.StatistikKebiasaan;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;
import java.util.Set;

public class KebiasaanController {
    private final DataManager dataManager;
    private final StatistikKebiasaan statistik;

    public KebiasaanController() {
        this.dataManager = DataManager.getInstance();
        this.statistik = new StatistikKebiasaan();
    }

    // --- Aksi CRUD & Centang (Kontrak A2 ke A1) ---

    public Kebiasaan tambahKebiasaan(String nama, Frekuensi frekuensi, LocalDate tanggalMulai) {
        Kebiasaan baru = AktivitasFactory.buatKebiasaan(nama, frekuensi, tanggalMulai);
        dataManager.tambahKebiasaan(baru); // Otomatis memanggil beritahu()
        return baru;
    }

    public Kebiasaan tambahKebiasaanSetiapHari(String nama, LocalDate tanggalMulai) {
        return tambahKebiasaan(nama, new SetiapHari(), tanggalMulai);
    }

    public Kebiasaan tambahKebiasaanHariTertentu(String nama, Set<DayOfWeek> hari, LocalDate tanggalMulai) {
        return tambahKebiasaan(nama, new HariTertentu(hari), tanggalMulai);
    }

    public Kebiasaan tambahKebiasaanTargetMingguan(String nama, int targetPerMinggu, LocalDate tanggalMulai) {
        return tambahKebiasaan(nama, new TargetMingguan(targetPerMinggu), tanggalMulai);
    }

    public void ubahKebiasaan(Kebiasaan kebiasaan, String namaBaru, Frekuensi frekuensiBaru, LocalDate hariIni) {
        if (kebiasaan == null) {
            throw new IllegalArgumentException("Kebiasaan yang diubah tidak boleh kosong.");
        }
        if (namaBaru != null && !namaBaru.isBlank()) {
            kebiasaan.setNama(namaBaru);
        }
        if (frekuensiBaru != null) {
            kebiasaan.ubahFrekuensi(frekuensiBaru, hariIni);
        }
        dataManager.beritahu();
    }

    public void toggleCentang(Kebiasaan kebiasaan, LocalDate tanggal, LocalDate hariIni) {
        if (kebiasaan == null) {
            throw new IllegalArgumentException("Kebiasaan tidak ditemukan.");
        }
        kebiasaan.toggleSelesai(tanggal, hariIni);
        dataManager.beritahu();
    }

    public void arsipkanKebiasaan(Kebiasaan kebiasaan) {
        if (kebiasaan != null && !kebiasaan.isArsip()) {
            kebiasaan.setArsip(true);
            dataManager.beritahu();
        }
    }

    public void aktifkanKembaliKebiasaan(Kebiasaan kebiasaan) {
        if (kebiasaan != null && kebiasaan.isArsip()) {
            kebiasaan.setArsip(false);
            dataManager.beritahu();
        }
    }

    public void hapusPermanen(Kebiasaan kebiasaan) {
        dataManager.hapusKebiasaan(kebiasaan); // Otomatis memanggil beritahu()
    }

    // --- Data Siap Tampil untuk View (Kontrak A2 ke A1) ---

    public List<Kebiasaan> getDaftarKebiasaanAktif() {
        return dataManager.getDaftarKebiasaan().stream()
                .filter(k -> !k.isArsip())
                .toList();
    }

    public List<Kebiasaan> getDaftarKebiasaanArsip() {
        return dataManager.getDaftarKebiasaan().stream()
                .filter(Kebiasaan::isArsip)
                .toList();
    }

    public List<Kebiasaan> getKebiasaanHariIni(LocalDate hariIni) {
        return getDaftarKebiasaanAktif().stream()
                .filter(k -> {
                    Frekuensi f = k.getFrekuensiPada(hariIni);
                    return f != null && (f.isWajibPada(hariIni) || f.isBerbasisMingguan());
                })
                .toList();
    }

    public List<Kebiasaan> getDaftarTargetMingguan(LocalDate hariIni) {
        return getDaftarKebiasaanAktif().stream()
                .filter(k -> k.getFrekuensiAktif(hariIni).isBerbasisMingguan())
                .toList();
    }

    public String getTeksCapaianMingguan(Kebiasaan kebiasaan, LocalDate hariIni) {
        Frekuensi f = kebiasaan.getFrekuensiAktif(hariIni);
        if (f instanceof TargetMingguan tm) {
            int capaian = tm.hitungCapaianPekan(hariIni, kebiasaan.getTanggalSelesai());
            return capaian + "/" + tm.getTargetPerMinggu();
        }
        return "-";
    }

    public OptionalDouble getPersenHarian(LocalDate tanggal) {
        return statistik.hitungPersenHarian(dataManager.getDaftarKebiasaan(), tanggal);
    }

    public Map<LocalDate, OptionalDouble> getKurva7Hari(LocalDate hariIni) {
        return statistik.hitungKurva7Hari(dataManager.getDaftarKebiasaan(), hariIni);
    }

    public OptionalDouble getPersenKebiasaan(Kebiasaan kebiasaan, LocalDate hariIni) {
        return statistik.hitungPersenKebiasaan(kebiasaan, hariIni);
    }

    public int getStreak(Kebiasaan kebiasaan, LocalDate hariIni) {
        return statistik.hitungStreak(kebiasaan, hariIni);
    }
}
