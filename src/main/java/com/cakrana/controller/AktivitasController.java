package com.cakrana.controller;

import com.cakrana.core.DataManager;
import com.cakrana.core.PengingatService;
import com.cakrana.model.Aktivitas;
import com.cakrana.model.AktivitasFactory;
import com.cakrana.model.Kebiasaan;
import com.cakrana.model.Tugas;
import com.cakrana.model.Frekuensi;
import com.cakrana.model.ItemAgenda;
import com.cakrana.model.Jadwal;


import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/** Controller untuk Kebiasaan dan Tugas. Dipanggil oleh View. Pemilik: Anggota 2. */
public class AktivitasController {
    private final DataManager data = DataManager.getInstance();
    private final PengingatController pengingat = new PengingatController();
    private final KebiasaanController kebiasaanController = new KebiasaanController();
    private final AgendaController agendaController = new AgendaController();

    public void tambahKebiasaan(String nama) {
        cekNama(nama);
        Aktivitas a = AktivitasFactory.buat("kebiasaan", data.idBaru(), nama, null, null, null);
        data.tambah(a);
        pengingat.untukKebiasaan((Kebiasaan) a);
    }

    public void tambahTugas(String nama, LocalDate deadline, LocalTime jam, String keterangan) {
        cekNama(nama);
        if (deadline == null) throw new IllegalArgumentException("Deadline wajib diisi");
        LocalTime jamFinal = (jam == null) ? LocalTime.of(23, 59) : jam;
        Aktivitas a = AktivitasFactory.buat("tugas", data.idBaru(), nama, deadline, jamFinal, keterangan);
        data.tambah(a);
        pengingat.untukTugas((Tugas) a);
    }

    public void tandaiKebiasaan(int id, LocalDate tanggal) {
        Aktivitas a = data.cari(id);
        if (a instanceof Kebiasaan) {
            ((Kebiasaan) a).tandai(tanggal);
            data.beritahu();
        }
    }

    public void selesaiTugas(int id, boolean selesai) {
        Aktivitas a = data.cari(id);
        if (a != null) {
            a.setSelesai(selesai);
            if (selesai) PengingatService.getInstance().nonaktifkanUntuk(id);
            data.beritahu();
        }
    }

    public void hapus(int id) {
        PengingatService.getInstance().hapusUntuk(id);
        data.hapus(id);
    }

    private void cekNama(String nama) {
        if (nama == null || nama.isBlank()) throw new IllegalArgumentException("Nama wajib diisi");
    }

    // --- Akses ke Controller Spesifik (Rancangan Final A2) ---

    public KebiasaanController getKebiasaanController() {
        return kebiasaanController;
    }

    public AgendaController getAgendaController() {
        return agendaController;
    }

    // --- Delegasi Aksi Kebiasaan ---

    public Kebiasaan tambahKebiasaan(String nama, Frekuensi frekuensi, LocalDate tanggalMulai) {
        return kebiasaanController.tambahKebiasaan(nama, frekuensi, tanggalMulai);
    }

    public void toggleCentangKebiasaan(Kebiasaan kebiasaan, LocalDate tanggal, LocalDate hariIni) {
        kebiasaanController.toggleCentang(kebiasaan, tanggal, hariIni);
    }

    public void hapusKebiasaan(Kebiasaan kebiasaan) {
        kebiasaanController.hapusPermanen(kebiasaan);
    }

    public List<Kebiasaan> getDaftarKebiasaan() {
        return kebiasaanController.getDaftarKebiasaanAktif();
    }

    // --- Delegasi Aksi Agenda (Tugas & Jadwal) ---

    public Tugas tambahTugas(String nama, LocalDate tanggal, LocalTime jam, String keterangan) {
        return agendaController.tambahTugas(nama, tanggal, jam, keterangan);
    }

    public void setTugasSelesai(Tugas tugas, boolean selesai) {
        agendaController.setTugasSelesai(tugas, selesai);
    }

    public void hapusTugas(Tugas tugas) {
        agendaController.hapusTugas(tugas);
    }

    public List<ItemAgenda> getDaftarAgendaMendatang(LocalDate acuan) {
        return agendaController.getDaftarMendatang(acuan);
    }

    public Jadwal tambahJadwal(String nama, LocalDate tanggal, boolean seharian,
                               LocalTime jam, String keterangan, boolean tahunan) {
        return agendaController.tambahJadwal(nama, tanggal, seharian, jam, keterangan, tahunan);
    }
}
