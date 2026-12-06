package com.cakrana.repository;

import com.cakrana.exception.DataTidakValidException;
import com.cakrana.model.*;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.*;

public class KonverterPengingat implements Konverter<Pengingat> {

    @Override
    public String keBaris(Pengingat p) {
        AturanPengingat aturan = p.getAturan();
        String kodeAturan = (aturan != null) ? aturan.jenisAturan() : "TANPA";
        String parameter = serialisasiParameter(aturan);
        String jamKebiasaan = (p.getJamKebiasaan() != null) ? p.getJamKebiasaan().toString() : "";

        List<String> daftarBunyi = new ArrayList<>();
        for (LocalDateTime waktu : p.getWaktuSudahBerbunyi()) {
            daftarBunyi.add(waktu.toString());
        }

        return CsvUtil.gabung(
                p.getId(),
                p.getAktivitasId(),
                p.getJenisAktivitas(),
                p.isAktif(),
                kodeAturan,
                CsvUtil.bersih(parameter),
                jamKebiasaan,
                p.getDibuatPada(),
                String.join(",", daftarBunyi)
        );
    }

    @Override
    public Pengingat dariBaris(String baris) {
        String[] k = CsvUtil.pisah(baris, 9, "pengingat");
        String id = k[0];
        String aktivitasId = k[1];
        String jenisAktivitas = k[2];
        boolean aktif = CsvUtil.keBoolean(k[3], "aktif");
        AturanPengingat aturan = deserialisasiAturan(k[4], k[5]);
        LocalTime jamKebiasaan = CsvUtil.keJamAtauNull(k[6], "jamKebiasaan");
        LocalDateTime dibuatPada = keDateTime(k[7], "dibuatPada");

        Set<LocalDateTime> sudahBerbunyi = new HashSet<>();
        if (!k[8].isBlank()) {
            for (String bagian : k[8].split(",")) {
                if (!bagian.isBlank()) {
                    sudahBerbunyi.add(keDateTime(bagian, "waktuSudahBerbunyi"));
                }
            }
        }

        return new Pengingat(id, aktivitasId, jenisAktivitas, aktif, aturan, jamKebiasaan, dibuatPada, sudahBerbunyi);
    }

    private static String serialisasiParameter(AturanPengingat aturan) {
        if (aturan == null || aturan instanceof TanpaPengingat) {
            return "";
        }
        if (aturan instanceof PengingatSekali s) {
            return s.getJumlah() + ":" + s.getSatuan().name();
        }
        if (aturan instanceof PengingatBeberapaKali bk) {
            List<String> menit = new ArrayList<>();
            for (Duration d : bk.getDaftarDurasi()) {
                menit.add(String.valueOf(d.toMinutes()));
            }
            return String.join(",", menit);
        }
        if (aturan instanceof PengingatSetiapHari sh) {
            return sh.getTanggalMulai() + "," + sh.getJamPilihan();
        }
        if (aturan instanceof PengingatJadwalSeharian js) {
            return js.isHariH() + "," + js.isHMin1();
        }
        if (aturan instanceof PengingatJadwalDenganJam jj) {
            return jj.getSebelumAcara().name() + "," + jj.isHMin1();
        }
        return "";
    }

    private static AturanPengingat deserialisasiAturan(String kode, String param) {
        String jenis = kode.trim();
        if (jenis.isEmpty() || "TANPA".equals(jenis)) {
            return new TanpaPengingat();
        }
        if ("SEKALI".equals(jenis)) {
            String[] bagian = param.split(":", 2);
            if (bagian.length < 2) throw new DataTidakValidException("Parameter PengingatSekali salah: " + param);
            int jumlah = CsvUtil.keInt(bagian[0], "jumlah");
            PengingatSekali.Satuan satuan = PengingatSekali.Satuan.valueOf(bagian[1].trim());
            return new PengingatSekali(jumlah, satuan);
        }
        if ("BEBERAPA_KALI".equals(jenis)) {
            List<Duration> durasi = new ArrayList<>();
            for (String m : param.split(",")) {
                if (!m.isBlank()) durasi.add(Duration.ofMinutes(CsvUtil.keLong(m, "durasiMenit")));
            }
            return new PengingatBeberapaKali(durasi);
        }
        if ("SETIAP_HARI".equals(jenis)) {
            String[] bagian = param.split(",", 2);
            if (bagian.length < 2) throw new DataTidakValidException("Parameter PengingatSetiapHari salah: " + param);
            LocalDate mulai = CsvUtil.keTanggal(bagian[0], "tanggalMulai");
            LocalTime jam = CsvUtil.keJam(bagian[1], "jamPilihan");
            return new PengingatSetiapHari(mulai, jam);
        }
        if ("JADWAL_SEHARIAN".equals(jenis)) {
            String[] bagian = param.split(",", 2);
            if (bagian.length < 2) throw new DataTidakValidException("Parameter PengingatJadwalSeharian salah: " + param);
            return new PengingatJadwalSeharian(
                    CsvUtil.keBoolean(bagian[0], "hariH"),
                    CsvUtil.keBoolean(bagian[1], "hMin1")
            );
        }
        if ("JADWAL_DENGAN_JAM".equals(jenis)) {
            String[] bagian = param.split(",", 2);
            if (bagian.length < 2) throw new DataTidakValidException("Parameter PengingatJadwalDenganJam salah: " + param);
            PengingatJadwalDenganJam.SebelumAcara sebelum =
                    PengingatJadwalDenganJam.SebelumAcara.valueOf(bagian[0].trim());
            return new PengingatJadwalDenganJam(sebelum, CsvUtil.keBoolean(bagian[1], "hMin1"));
        }
        return new TanpaPengingat();
    }

    private static LocalDateTime keDateTime(String teks, String namaKolom) {
        try {
            return LocalDateTime.parse(teks.trim());
        } catch (DateTimeParseException e) {
            throw new DataTidakValidException("Kolom " + namaKolom + " bukan waktu yang benar: \"" + teks + "\".");
        }
    }
}