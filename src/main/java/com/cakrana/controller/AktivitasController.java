package com.cakrana.controller;

import com.cakrana.core.DataManager;
import com.cakrana.core.PengingatService;
import com.cakrana.model.Aktivitas;
import com.cakrana.model.AktivitasFactory;
import com.cakrana.model.Kebiasaan;
import com.cakrana.model.Tugas;

import java.time.LocalDate;
import java.time.LocalTime;

/** Controller untuk Kebiasaan dan Tugas. Dipanggil oleh View. Pemilik: Anggota 2. */
public class AktivitasController {
    private final DataManager data = DataManager.getInstance();
    private final PengingatController pengingat = new PengingatController();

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
}
