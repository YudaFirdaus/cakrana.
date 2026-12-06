package com.cakrana.repository;

import com.cakrana.exception.DataTidakValidException;
import com.cakrana.model.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.*;

public class KonverterKebiasaan implements Konverter<Kebiasaan> {

    private final Map<String, Set<LocalDate>> catatanPerId;

    public KonverterKebiasaan() {
        this(Collections.emptyMap());
    }

    public KonverterKebiasaan(Map<String, Set<LocalDate>> catatanPerId) {
        this.catatanPerId = (catatanPerId != null) ? catatanPerId : Collections.emptyMap();
    }

    @Override
    public String keBaris(Kebiasaan b) {
        List<String> periode = new ArrayList<>();
        for (PeriodeFrekuensi p : b.getDaftarPeriode()) {
            periode.add(p.getTanggalMulai() + ":" + kodeFrekuensi(p.getFrekuensi()));
        }
        return CsvUtil.gabung(b.getId(), CsvUtil.bersih(b.getNama()), b.isArsip(), String.join(",", periode));
    }

    @Override
    public Kebiasaan dariBaris(String baris) {
        String[] k = CsvUtil.pisah(baris, 4, "kebiasaan");
        String id = k[0];
        String nama = k[1];
        boolean arsip = CsvUtil.keBoolean(k[2], "arsip");

        List<PeriodeFrekuensi> daftarPeriode = new ArrayList<>();
        if (!k[3].isBlank()) {
            for (String bagian : k[3].split(",")) {
                String[] pasangan = bagian.split(":", 2);
                if (pasangan.length < 2) {
                    throw new DataTidakValidException("Periode frekuensi salah: \"" + bagian + "\".");
                }
                daftarPeriode.add(new PeriodeFrekuensi(
                        CsvUtil.keTanggal(pasangan[0], "tanggalMulai"),
                        frekuensiDariKode(pasangan[1])
                ));
            }
        }

        Set<LocalDate> selesai = catatanPerId.getOrDefault(id, Collections.emptySet());
        return new Kebiasaan(id, nama, daftarPeriode, selesai, arsip);
    }

    private static String kodeFrekuensi(Frekuensi f) {
        if (f instanceof SetiapHari) return "HARIAN";
        if (f instanceof HariTertentu h) {
            Set<Integer> nomor = new TreeSet<>();
            for (DayOfWeek d : h.getHariTerjadwal()) nomor.add(d.getValue());
            StringBuilder sb = new StringBuilder("HARI");
            for (int n : nomor) sb.append('-').append(n);
            return sb.toString();
        }
        if (f instanceof TargetMingguan t) return "TARGET-" + t.getTargetPerMinggu();
        throw new DataTidakValidException("Jenis frekuensi tidak dikenal: " + f);
    }

    private static Frekuensi frekuensiDariKode(String kode) {
        String[] bagian = kode.trim().split("-");
        switch (bagian[0]) {
            case "HARIAN":
                return new SetiapHari();
            case "HARI": {
                Set<DayOfWeek> hari = new TreeSet<>();
                for (int i = 1; i < bagian.length; i++) {
                    int n = CsvUtil.keInt(bagian[i], "nomor hari");
                    if (n < 1 || n > 7) {
                        throw new DataTidakValidException("Nomor hari harus 1 sampai 7, isinya " + n + ".");
                    }
                    hari.add(DayOfWeek.of(n));
                }
                return new HariTertentu(hari);
            }
            case "TARGET":
                if (bagian.length < 2) {
                    throw new DataTidakValidException("Kode TARGET butuh angka: \"" + kode + "\".");
                }
                return new TargetMingguan(CsvUtil.keInt(bagian[1], "target"));
            default:
                throw new DataTidakValidException("Kode frekuensi tidak dikenal: \"" + kode + "\".");
        }
    }
}