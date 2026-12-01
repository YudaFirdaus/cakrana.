package com.cakrana.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** Tugas dengan deadline tanggal dan jam. Pemilik: Anggota 2. */
public class Tugas extends Aktivitas {
    private final LocalDate deadline;
    private final LocalTime jam;
    private final String keterangan;

    public Tugas(int id, String nama, LocalDate deadline, LocalTime jam, String keterangan) {
        super(id, nama);
        this.deadline = deadline;
        this.jam = jam;
        this.keterangan = keterangan == null ? "" : keterangan;
    }

    public LocalDate getDeadline() { return deadline; }
    public LocalTime getJam() { return jam; }
    public String getKeterangan() { return keterangan; }

    public boolean isTerlambat() {
        return !isSelesai() && LocalDateTime.of(deadline, jam).isBefore(LocalDateTime.now());
    }

    @Override
    public String jenis() { return "Tugas"; }
}
