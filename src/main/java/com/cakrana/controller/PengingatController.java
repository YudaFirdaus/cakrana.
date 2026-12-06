package com.cakrana.controller;

import com.cakrana.core.DataManager;
import com.cakrana.core.PengingatService;
import com.cakrana.model.*;

import java.time.LocalDateTime;
import java.time.LocalTime;

public class PengingatController {
    private final DataManager data = DataManager.getInstance();
    private final PengingatService service = PengingatService.getInstance();

    public Pengingat untukTugas(Tugas tugas, AturanPengingat aturan) {
        if (tugas == null) {
            throw new IllegalArgumentException("Tugas tidak boleh kosong.");
        }
        AturanPengingat pola = (aturan != null) ? aturan : new TanpaPengingat();
        Pengingat p = new Pengingat(tugas.getId(), "TUGAS", pola, LocalDateTime.now());
        data.tambahPengingat(p);
        service.tambah(p);
        return p;
    }

    public Pengingat untukTugas(Tugas tugas, int menitSebelum) {
        return untukTugas(tugas, new PengingatSekali(menitSebelum, PengingatSekali.Satuan.MENIT));
    }

    public Pengingat untukJadwal(Jadwal jadwal, AturanPengingat aturan) {
        if (jadwal == null) {
            throw new IllegalArgumentException("Jadwal tidak boleh kosong.");
        }
        AturanPengingat pola = (aturan != null) ? aturan : new TanpaPengingat();
        Pengingat p = new Pengingat(jadwal.getId(), "JADWAL", pola, LocalDateTime.now());
        data.tambahPengingat(p);
        service.tambah(p);
        return p;
    }

    public Pengingat untukKebiasaan(Kebiasaan kebiasaan, LocalTime jam) {
        if (kebiasaan == null || jam == null) {
            throw new IllegalArgumentException("Kebiasaan dan jam pengingat tidak boleh kosong.");
        }
        Pengingat p = new Pengingat(kebiasaan.getId(), jam, LocalDateTime.now());
        data.tambahPengingat(p);
        service.tambah(p);
        return p;
    }

    public void hapusUntukAktivitas(String aktivitasId) {
        data.hapusPengingatByAktivitas(aktivitasId);
        service.hapusUntuk(aktivitasId);
    }
}