package com.cakrana.repository;

import com.cakrana.model.Jadwal;

public class KonverterJadwal implements Konverter<Jadwal> {

    @Override
    public String keBaris(Jadwal j) {
        return CsvUtil.gabung("JADWAL", j.getId(), CsvUtil.bersih(j.getNama()), j.getTanggal(), j.isSeharian(),
                j.isSeharian() ? "" : j.getJam(), CsvUtil.bersih(j.getKeterangan()), j.isTahunan());
    }

    @Override
    public Jadwal dariBaris(String baris) {
        String[] k = CsvUtil.pisah(baris, 8, "jadwal");
        return new Jadwal(k[1], k[2], CsvUtil.keTanggal(k[3], "tanggal"),
                CsvUtil.keBoolean(k[4], "seharian"), CsvUtil.keJamAtauNull(k[5], "jam"), k[6],
                CsvUtil.keBoolean(k[7], "tahunan"));
    }
}