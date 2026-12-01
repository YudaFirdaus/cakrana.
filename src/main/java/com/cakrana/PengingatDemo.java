package com.cakrana;

import com.cakrana.core.DataManager;
import com.cakrana.core.PengingatService;
import com.cakrana.model.Pengingat;
import com.cakrana.model.Pengulangan;
import com.cakrana.repository.CsvRepository;
import com.cakrana.repository.PengingatKonverter;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Uji konsol logika pengingat dengan waktu palsu (tanpa JavaFX). */
public class PengingatDemo {
    static PengingatService svc = PengingatService.getInstance();

    static LocalDateTime t(String s) { return LocalDateTime.parse(s); }

    static void cek(String ket, String waktu) {
        List<Pengingat> hasil = svc.periksa(t(waktu));
        System.out.println(waktu.replace('T', ' ') + "  " + ket + " -> " + (hasil.isEmpty() ? "diam" : "BERDERING x" + hasil.size()));
    }

    public static void main(String[] args) throws Exception {
        svc.daftarkan(p -> System.out.println("      [dering] " + p.getJudul() + " (" + p.getPengulangan() + ")"));

        System.out.println("== 1. Tugas: sekali, 13.00 ==");
        Pengingat tugas = new Pengingat(1, 10, "Revisi class diagram", t("2026-11-12T13:00:00"), Pengulangan.SEKALI);
        svc.tambah(tugas);
        cek("sebelum waktunya", "2026-11-12T12:59:59");
        cek("tepat waktu     ", "2026-11-12T13:00:00");
        cek("setelahnya      ", "2026-11-12T13:00:20");

        System.out.println("\n== 2. Kebiasaan: harian 07.00, lalu aplikasi tertutup beberapa hari ==");
        Pengingat harian = new Pengingat(2, 20, "Joging", t("2026-11-10T07:00:00"), Pengulangan.HARIAN);
        svc.tambah(harian);
        cek("06.59           ", "2026-11-10T06:59:00");
        cek("07.00           ", "2026-11-10T07:00:00");
        cek("07.00 +20 dtk   ", "2026-11-10T07:00:20");
        cek("hari berikutnya ", "2026-11-11T07:00:00");
        cek("buka app 14 Nov ", "2026-11-14T09:00:00");
        System.out.println("      berikutnya: " + harian.waktuBerikutnya() + "  (hari yang terlewat dilewati)");

        System.out.println("\n== 3. Bulanan: awal 31 Januari, tidak boleh bergeser ==");
        Pengingat bulanan = new Pengingat(3, 30, "Tagihan", t("2027-01-31T08:00:00"), Pengulangan.BULANAN);
        svc.tambah(bulanan);
        cek("31 Jan          ", "2027-01-31T08:00:00");
        System.out.println("      berikutnya: " + bulanan.waktuBerikutnya());
        cek("28 Feb          ", "2027-02-28T08:00:00");
        System.out.println("      berikutnya: " + bulanan.waktuBerikutnya() + "  (kembali ke tanggal 31)");

        System.out.println("\n== 4. Mingguan: Senin 08.00 ==");
        Pengingat mingguan = new Pengingat(4, 40, "Review mingguan", t("2026-11-09T08:00:00"), Pengulangan.MINGGUAN);
        svc.tambah(mingguan);
        cek("Senin 9 Nov     ", "2026-11-09T08:00:00");
        System.out.println("      berikutnya: " + mingguan.waktuBerikutnya());

        System.out.println("\n== 5. Pengingat dimatikan di Pengaturan ==");
        DataManager.getInstance().getPengaturanPengingat().setAktif(false);
        Pengingat senyap = new Pengingat(5, 50, "Tidak boleh bunyi", t("2026-12-01T09:00:00"), Pengulangan.HARIAN);
        svc.tambah(senyap);
        cek("1 Des 09.00     ", "2026-12-01T09:00:00");
        System.out.println("      berikutnya: " + senyap.waktuBerikutnya() + "  (jadwal tetap maju)");
        DataManager.getInstance().getPengaturanPengingat().setAktif(true);

        System.out.println("\n== 6. Simpan dan baca CSV ==");
        Path file = Files.createTempFile("pengingat", ".csv");
        CsvRepository<Pengingat> repo = new CsvRepository<>(file, new PengingatKonverter());
        repo.simpan(svc.getDaftar());
        Files.readAllLines(file).forEach(b -> System.out.println("      " + b));
        List<Pengingat> baca = repo.muat();
        boolean sama = true;
        List<Pengingat> asli = svc.getDaftar();
        for (int i = 0; i < asli.size(); i++) {
            sama &= String.valueOf(asli.get(i).waktuBerikutnya()).equals(String.valueOf(baca.get(i).waktuBerikutnya()));
        }
        System.out.println("      jadwal berikutnya sama setelah dibaca ulang: " + sama);

        System.out.println("\n== 7. Penjadwal sungguhan (waktu nyata, periode 1 detik) ==");
        svc.muat(new ArrayList<>());
        svc.tambah(new Pengingat(6, 60, "Dering dari penjadwal", LocalDateTime.now().plusSeconds(2), Pengulangan.SEKALI));
        svc.mulai(1);
        Thread.sleep(4500);
        svc.berhenti();
        System.out.println("      penjadwal dihentikan");
    }
}
