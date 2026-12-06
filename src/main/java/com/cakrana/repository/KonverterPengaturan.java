package com.cakrana.repository;

import com.cakrana.model.Pengaturan;
import com.cakrana.model.PengaturanPengingat;

/** Format baris (satu baris saja): pengingatAktif;bunyi;jamPagiBawaan;polaBawaanTugas;startWithWindows */
public class KonverterPengaturan implements Konverter<Pengaturan> {

    @Override
    public String keBaris(Pengaturan p) {
        PengaturanPengingat g = p.getPengingat();
        return CsvUtil.gabung(g.isAktif(), g.isBunyi(), g.getJamPagiBawaan(), g.getPolaBawaanTugas(),
                p.isStartWithWindows());
    }

    @Override
    public Pengaturan dariBaris(String baris) {
        String[] k = CsvUtil.pisah(baris, 5, "pengaturan");
        Pengaturan p = new Pengaturan();
        p.getPengingat().setAktif(CsvUtil.keBoolean(k[0], "pengingatAktif"));
        p.getPengingat().setBunyi(CsvUtil.keBoolean(k[1], "bunyi"));
        p.getPengingat().setJamPagiBawaan(CsvUtil.keJam(k[2], "jamPagiBawaan"));
        p.getPengingat().setPolaBawaanTugas(k[3].trim());
        p.setStartWithWindows(CsvUtil.keBoolean(k[4], "startWithWindows"));
        return p;
    }
}
