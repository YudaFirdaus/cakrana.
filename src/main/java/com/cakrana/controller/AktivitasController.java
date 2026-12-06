package com.cakrana.controller;

import com.cakrana.model.Frekuensi;
import com.cakrana.model.ItemAgenda;
import com.cakrana.model.Jadwal;
import com.cakrana.model.Kebiasaan;
import com.cakrana.model.Tugas;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class AktivitasController {
    private final KebiasaanController kebiasaanController = new KebiasaanController(); // membuat pengendali fitur kebiasaan
    private final AgendaController agendaController = new AgendaController();

    public KebiasaanController getKebiasaanController() {
        return kebiasaanController; // mengembalikan objek controller kebiasaan
    }

    public AgendaController getAgendaController() {
        return agendaController;
    }

    public Kebiasaan tambahKebiasaan(String nama, Frekuensi frekuensi, LocalDate tanggalMulai) {
        return kebiasaanController.tambahKebiasaan(nama, frekuensi, tanggalMulai); // meneruskan penambahan kebiasaan ke controller spesifik
    }

    public void toggleCentangKebiasaan(Kebiasaan kebiasaan, LocalDate tanggal, LocalDate hariIni) {
        kebiasaanController.toggleCentang(kebiasaan, tanggal, hariIni); // meneruskan perubahan status centang
    }

    public void hapusKebiasaan(Kebiasaan kebiasaan) {
        kebiasaanController.hapusPermanen(kebiasaan);
    }

    public List<Kebiasaan> getDaftarKebiasaan() {
        return kebiasaanController.getDaftarKebiasaanAktif();
    }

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