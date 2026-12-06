package com.cakrana.controller;

import com.cakrana.core.DataManager;
import com.cakrana.model.AktivitasFactory;
import com.cakrana.model.ItemAgenda;
import com.cakrana.model.Jadwal;
import com.cakrana.model.Tugas;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class AgendaController {
    private final DataManager dataManager;

    public AgendaController() {
        this.dataManager = DataManager.getInstance();
    }

    // --- Aksi CRUD Tugas (Kontrak A2 ke A1) ---

    public Tugas tambahTugas(String nama, LocalDate tanggal, LocalTime jam, String keterangan) {
        Tugas baru = AktivitasFactory.buatTugas(nama, tanggal, jam, keterangan);
        dataManager.tambahTugas(baru); // Otomatis memanggil beritahu()
        return baru;
    }

    public void ubahTugas(Tugas tugas, String namaBaru, LocalDate tanggalBaru,
                          LocalTime jamBaru, String keteranganBaru) {
        if (tugas == null) {
            throw new IllegalArgumentException("Tugas yang diubah tidak boleh kosong.");
        }
        if (namaBaru != null && !namaBaru.isBlank()) {
            tugas.setNama(namaBaru);
        }
        if (tanggalBaru != null) {
            tugas.setTanggal(tanggalBaru);
        }
        tugas.setJam(jamBaru); // Jika null, otomatis kembali ke jam bawaan 23:59
        tugas.setKeterangan(keteranganBaru);
        dataManager.beritahu();
    }

    public void setTugasSelesai(Tugas tugas, boolean selesai) {
        if (tugas == null) {
            throw new IllegalArgumentException("Tugas tidak ditemukan.");
        }
        tugas.setSelesai(selesai);
        dataManager.beritahu();
    }

    public void hapusTugas(Tugas tugas) {
        dataManager.hapusTugas(tugas); // Otomatis memanggil beritahu()
    }

    // --- Aksi CRUD Jadwal (Kontrak A2 ke A1) ---

    public Jadwal tambahJadwal(String nama, LocalDate tanggal, boolean seharian,
                               LocalTime jam, String keterangan, boolean tahunan) {
        Jadwal baru = AktivitasFactory.buatJadwal(nama, tanggal, seharian, jam, keterangan, tahunan);
        dataManager.tambahJadwal(baru); // Otomatis memanggil beritahu()
        return baru;
    }

    public void ubahJadwal(Jadwal jadwal, String namaBaru, LocalDate tanggalBaru,
                           boolean seharianBaru, LocalTime jamBaru,
                           String keteranganBaru, boolean tahunanBaru) {
        if (jadwal == null) {
            throw new IllegalArgumentException("Jadwal yang diubah tidak boleh kosong.");
        }
        if (namaBaru != null && !namaBaru.isBlank()) {
            jadwal.setNama(namaBaru);
        }
        if (tanggalBaru != null) {
            jadwal.setTanggal(tanggalBaru);
        }
        jadwal.setWaktu(seharianBaru, jamBaru);
        jadwal.setKeterangan(keteranganBaru);
        jadwal.setTahunan(tahunanBaru);
        dataManager.beritahu();
    }

    public void hapusJadwal(Jadwal jadwal) {
        dataManager.hapusJadwal(jadwal); // Menghapus semua kemunculan termasuk jadwal tahunan
    }

    // --- Data Siap Tampil untuk View (Bagian 4.2 & Kontrak Bagian 9) ---

    // Tab Mendatang: semua tugas aktif (termasuk terlambat) + jadwal mendatang, urut waktu
    public List<ItemAgenda> getDaftarMendatang(LocalDate acuan) {
        List<ItemAgenda> hasil = new ArrayList<>();

        for (Tugas t : dataManager.getDaftarTugas()) {
            if (!t.isSelesai()) {
                hasil.add(t);
            }
        }

        for (Jadwal j : dataManager.getDaftarJadwal()) {
            LocalDate tanggalTerdekat = j.getTanggalTerdekat(acuan);
            if (acuan == null || !tanggalTerdekat.isBefore(acuan)) {
                hasil.add(j);
            }
        }

        hasil.sort(comparatorAgenda(acuan));
        return List.copyOf(hasil);
    }

    // Tab Arsip: hanya tugas yang sudah selesai (jadwal tidak pernah masuk arsip)
    public List<Tugas> getDaftarArsip() {
        return dataManager.getDaftarTugas().stream()
                .filter(Tugas::isSelesai)
                .sorted(Comparator.comparing(Tugas::getTanggal)
                        .thenComparing(Tugas::getJam)
                        .reversed())
                .toList();
    }

    // Kartu Agenda mendatang di Beranda: maksimal 5 item terdekat
    public List<ItemAgenda> getAgendaTerdekatBeranda(LocalDate acuan) {
        List<ItemAgenda> mendatang = getDaftarMendatang(acuan);
        return mendatang.stream().limit(5).toList();
    }

    // Daftar item saat pengguna mengklik satu tanggal tertentu di kalender
    public List<ItemAgenda> getAgendaPadaTanggal(LocalDate tanggal) {
        if (tanggal == null) {
            return List.of();
        }
        List<ItemAgenda> hasil = new ArrayList<>();
        for (ItemAgenda item : dataManager.getSemuaAgenda()) {
            if (item.isTampilPada(tanggal)) {
                hasil.add(item);
            }
        }
        hasil.sort(comparatorAgenda(tanggal));
        return List.copyOf(hasil);
    }

    private Comparator<ItemAgenda> comparatorAgenda(LocalDate acuan) {
        return Comparator
                .comparing((ItemAgenda item) -> getTanggalEfektif(item, acuan))
                .thenComparing(item -> item.isSeharian() ? LocalTime.MIN : item.getJam())
                .thenComparing(ItemAgenda::getNama, String.CASE_INSENSITIVE_ORDER);
    }

    private LocalDate getTanggalEfektif(ItemAgenda item, LocalDate acuan) {
        if (item instanceof Jadwal j) {
            return j.getTanggalTerdekat(acuan);
        }
        return item.getTanggal();
    }
}
