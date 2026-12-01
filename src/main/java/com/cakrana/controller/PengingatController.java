package com.cakrana.controller;

import com.cakrana.core.DataManager;
import com.cakrana.core.PengingatService;
import com.cakrana.model.Kebiasaan;
import com.cakrana.model.PengaturanPengingat;
import com.cakrana.model.Pengingat;
import com.cakrana.model.Pengulangan;
import com.cakrana.model.Tugas;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** Membuat pengingat dari Tugas dan Kebiasaan sesuai pilihan pengguna. Pemilik: Anggota 2. */
public class PengingatController {
    private final DataManager data = DataManager.getInstance();
    private final PengingatService service = PengingatService.getInstance();

    /** Pengingat sekali, 'menitSebelum' menit sebelum deadline tugas. Null bila deadline sudah lewat. */
    public Pengingat untukTugas(Tugas tugas, int menitSebelum) {
        LocalDateTime deadline = LocalDateTime.of(tugas.getDeadline(), tugas.getJam());
        if (deadline.isBefore(LocalDateTime.now())) return null;
        Pengingat p = new Pengingat(data.idBaru(), tugas.getId(), tugas.getNama(),
                deadline.minusMinutes(menitSebelum), Pengulangan.SEKALI);
        service.tambah(p);
        return p;
    }

    public Pengingat untukTugas(Tugas tugas) {
        return untukTugas(tugas, data.getPengaturanPengingat().getMenitSebelumTugas());
    }

    /** Pengingat berulang pada jam tertentu; mulai dari kemunculan jam itu berikutnya. */
    public Pengingat untukKebiasaan(Kebiasaan kebiasaan, LocalTime jam, Pengulangan pengulangan) {
        LocalDateTime awal = LocalDate.now().atTime(jam);
        if (awal.isBefore(LocalDateTime.now())) awal = awal.plusDays(1);
        Pengingat p = new Pengingat(data.idBaru(), kebiasaan.getId(), kebiasaan.getNama(), awal, pengulangan);
        service.tambah(p);
        return p;
    }

    public Pengingat untukKebiasaan(Kebiasaan kebiasaan) {
        PengaturanPengingat set = data.getPengaturanPengingat();
        return untukKebiasaan(kebiasaan, set.getJamKebiasaan(), set.getPengulanganKebiasaan());
    }
}
