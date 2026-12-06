package com.cakrana.repository;

import com.cakrana.model.Tugas;

public class KonverterTugas implements Konverter<Tugas> {

    @Override
    public String keBaris(Tugas t) {
        return CsvUtil.gabung("TUGAS", t.getId(), CsvUtil.bersih(t.getNama()), t.getTanggal(), t.getJam(),
                CsvUtil.bersih(t.getKeterangan()), t.isSelesai());
    }

    @Override
    public Tugas dariBaris(String baris) {
        String[] k = CsvUtil.pisah(baris, 7, "tugas");
        return new Tugas(k[1], k[2], CsvUtil.keTanggal(k[3], "tanggal"),
                CsvUtil.keJam(k[4], "jam"), k[5], CsvUtil.keBoolean(k[6], "selesai"));
    }
}