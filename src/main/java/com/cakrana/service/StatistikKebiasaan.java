package com.cakrana.service;

import com.cakrana.model.Frekuensi;
import com.cakrana.model.Kebiasaan;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalDouble;

public class StatistikKebiasaan {

    // 1. Persen harian untuk satu tanggal tertentu (empty jika tidak ada kewajiban)
    public OptionalDouble hitungPersenHarian(List<Kebiasaan> daftarKebiasaan, LocalDate tanggal) {
        if (daftarKebiasaan == null || tanggal == null) {
            return OptionalDouble.empty();
        }

        int wajib = 0;
        int selesai = 0;

        for (Kebiasaan k : daftarKebiasaan) {
            if (k.isArsip() || tanggal.isBefore(k.getTanggalMulai())) {
                continue;
            }
            Frekuensi f = k.getFrekuensiPada(tanggal);
            if (f != null && !f.isBerbasisMingguan() && f.isWajibPada(tanggal)) {
                wajib++;
                if (k.isSelesaiPada(tanggal)) {
                    selesai++;
                }
            }
        }

        if (wajib == 0) {
            return OptionalDouble.empty(); // Kosong, bukan 0%
        }
        return OptionalDouble.of((double) selesai / wajib * 100.0);
    }

    // Data kurva 7 hari terakhir (hariIni - 6 hari sampai hariIni)
    public Map<LocalDate, OptionalDouble> hitungKurva7Hari(List<Kebiasaan> daftarKebiasaan, LocalDate hariIni) {
        Map<LocalDate, OptionalDouble> kurva = new LinkedHashMap<>();
        if (hariIni == null) {
            return kurva;
        }
        for (int i = 6; i >= 0; i--) {
            LocalDate tgl = hariIni.minusDays(i);
            kurva.put(tgl, hitungPersenHarian(daftarKebiasaan, tgl));
        }
        return kurva;
    }

    // 2. Persen kebiasaan keseluruhan (mengecualikan pekan pertama)
    public OptionalDouble hitungPersenKebiasaan(Kebiasaan kebiasaan, LocalDate hariIni) {
        if (kebiasaan == null || hariIni == null) {
            return OptionalDouble.empty();
        }

        // Pekan pertama (Senin-Minggu saat dibuat) tidak masuk riwayat
        LocalDate mulaiHitung = awalPekan(kebiasaan.getTanggalMulai()).plusWeeks(1);
        if (hariIni.isBefore(mulaiHitung)) {
            return OptionalDouble.empty();
        }

        Frekuensi frekuensiAktif = kebiasaan.getFrekuensiAktif(hariIni);
        if (frekuensiAktif.isBerbasisMingguan()) {
            return hitungPersenMingguan(kebiasaan, mulaiHitung, hariIni);
        }
        return hitungPersenHarianKebiasaan(kebiasaan, mulaiHitung, hariIni);
    }

    private OptionalDouble hitungPersenHarianKebiasaan(Kebiasaan k, LocalDate mulaiHitung, LocalDate hariIni) {
        int totalWajib = 0;
        int totalSelesai = 0;

        for (LocalDate tgl = mulaiHitung; !tgl.isAfter(hariIni); tgl = tgl.plusDays(1)) {
            Frekuensi f = k.getFrekuensiPada(tgl);
            if (f != null && !f.isBerbasisMingguan() && f.isWajibPada(tgl)) {
                totalWajib++;
                if (k.isSelesaiPada(tgl)) {
                    totalSelesai++;
                }
            }
        }

        if (totalWajib == 0) {
            return OptionalDouble.empty();
        }
        return OptionalDouble.of((double) totalSelesai / totalWajib * 100.0);
    }

    private OptionalDouble hitungPersenMingguan(Kebiasaan k, LocalDate mulaiHitung, LocalDate hariIni) {
        int pekanPenuh = 0;
        int pekanTerpenuhi = 0;

        // Pekan penuh yang sudah lewat: hari Minggunya sudah sebelum hariIni
        for (LocalDate senin = mulaiHitung; senin.plusDays(6).isBefore(hariIni); senin = senin.plusWeeks(1)) {
            Frekuensi f = k.getFrekuensiPada(senin);
            if (f != null) {
                pekanPenuh++;
                if (f.isTercapaiPada(senin, k.getTanggalSelesai())) {
                    pekanTerpenuhi++;
                }
            }
        }

        if (pekanPenuh == 0) {
            return OptionalDouble.empty();
        }
        return OptionalDouble.of((double) pekanTerpenuhi / pekanPenuh * 100.0);
    }

    // 3. Streak beruntun (mengecualikan pekan pertama)
    public int hitungStreak(Kebiasaan kebiasaan, LocalDate hariIni) {
        if (kebiasaan == null || hariIni == null) {
            return 0;
        }

        LocalDate mulaiHitung = awalPekan(kebiasaan.getTanggalMulai()).plusWeeks(1);
        if (hariIni.isBefore(mulaiHitung)) {
            return 0;
        }

        Frekuensi frekuensiAktif = kebiasaan.getFrekuensiAktif(hariIni);
        if (frekuensiAktif.isBerbasisMingguan()) {
            return hitungStreakMingguan(kebiasaan, mulaiHitung, hariIni);
        }
        return hitungStreakHarian(kebiasaan, mulaiHitung, hariIni);
    }

    private int hitungStreakHarian(Kebiasaan k, LocalDate mulaiHitung, LocalDate hariIni) {
        int streak = 0;

        // Cek hariIni dulu: jika wajib & sudah selesai, tambah streak; jika belum selesai, jangan memutus dulu
        Frekuensi fHariIni = k.getFrekuensiPada(hariIni);
        if (fHariIni != null && !fHariIni.isBerbasisMingguan() && fHariIni.isWajibPada(hariIni)) {
            if (k.isSelesaiPada(hariIni)) {
                streak++;
            }
        }

        // Telusuri mundur dari kemarin sampai batas mulaiHitung
        for (LocalDate tgl = hariIni.minusDays(1); !tgl.isBefore(mulaiHitung); tgl = tgl.minusDays(1)) {
            Frekuensi f = k.getFrekuensiPada(tgl);
            if (f == null || f.isBerbasisMingguan()) {
                break;
            }
            if (!f.isWajibPada(tgl)) {
                continue; // Hari non-jadwal tidak memutus streak
            }
            if (k.isSelesaiPada(tgl)) {
                streak++;
            } else {
                break;
            }
        }
        return streak;
    }

    private int hitungStreakMingguan(Kebiasaan k, LocalDate mulaiHitung, LocalDate hariIni) {
        int streak = 0;
        LocalDate seninBerjalan = awalPekan(hariIni);

        // Pekan berjalan menambah streak jika sudah tercapai, tapi tidak memutus jika belum
        Frekuensi fBerjalan = k.getFrekuensiPada(seninBerjalan);
        if (fBerjalan != null && fBerjalan.isTercapaiPada(seninBerjalan, k.getTanggalSelesai())) {
            streak++;
        }

        // Telusuri pekan-pekan penuh sebelumnya
        for (LocalDate senin = seninBerjalan.minusWeeks(1); !senin.isBefore(mulaiHitung); senin = senin.minusWeeks(1)) {
            Frekuensi f = k.getFrekuensiPada(senin);
            if (f != null && f.isTercapaiPada(senin, k.getTanggalSelesai())) {
                streak++;
            } else {
                break;
            }
        }
        return streak;
    }

    private LocalDate awalPekan(LocalDate tanggal) {
        return tanggal.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }
}