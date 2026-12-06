package com.cakrana.repository;

import com.cakrana.model.Pengguna;

/** Format baris (akun.csv): username;nama;hash;salt;pathFoto */
public class KonverterPengguna implements Konverter<Pengguna> {

    @Override
    public String keBaris(Pengguna p) {
        return CsvUtil.gabung(p.getUsername(), CsvUtil.bersih(p.getNama()), p.getHash(), p.getSalt(),
                CsvUtil.bersih(p.getPathFoto()));
    }

    @Override
    public Pengguna dariBaris(String baris) {
        String[] k = CsvUtil.pisah(baris, 5, "akun");
        return new Pengguna(k[0], k[1], k[2], k[3], k[4]);
    }
}
