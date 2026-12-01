package com.cakrana;

import com.cakrana.controller.AktivitasController;
import com.cakrana.controller.TabunganController;
import com.cakrana.core.DataManager;
import com.cakrana.model.Aktivitas;
import com.cakrana.repository.AktivitasKonverter;
import com.cakrana.repository.CsvRepository;
import com.cakrana.repository.Repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/** Uji konsol. Nanti diganti Anggota 1 dengan aplikasi JavaFX. */
public class Main {
    public static void main(String[] args) {
        DataManager dm = DataManager.getInstance();
        dm.daftarkan(() -> System.out.println("[Observer] aktivitas=" + dm.getAktivitas().size()
                + ", saldo=" + dm.getTabungan().getSaldo()));

        AktivitasController ac = new AktivitasController();
        TabunganController tc = new TabunganController();

        ac.tambahKebiasaan("Joging");
        ac.tambahTugas("Revisi class diagram", LocalDate.of(2026, 11, 12), LocalTime.of(14, 0), "Bab 2.1");
        ac.tandaiKebiasaan(1, LocalDate.of(2026, 11, 3));
        tc.setor(500000, "Uang saku");
        tc.tambahWishlist("Headphone", 350000, 10000);
        tc.isiKotak(3, 10);
        tc.beli(3, true, LocalDate.of(2026, 11, 3));

        try {
            tc.tarik(9999999, "Uji saldo tidak cukup");
        } catch (IllegalArgumentException e) {
            System.out.println("Ditolak: " + e.getMessage());
        }

        try {
            Path file = Files.createTempFile("cakrana", ".csv");
            Repository<Aktivitas> repo = new CsvRepository<>(file, new AktivitasKonverter());
            repo.simpan(new ArrayList<>(dm.getAktivitas()));
            System.out.println("--- Isi file ---");
            Files.readAllLines(file).forEach(System.out::println);
            List<Aktivitas> hasil = repo.muat();
            System.out.println("--- Dibaca kembali ---");
            for (Aktivitas a : hasil) System.out.println(a.jenis() + ": " + a.getNama());
        } catch (IOException e) {
            System.out.println("Gagal akses file: " + e.getMessage());
        }
    }
}
