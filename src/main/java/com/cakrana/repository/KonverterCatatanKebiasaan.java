package com.cakrana.repository;

import com.cakrana.model.CatatanKebiasaan;

public class KonverterCatatanKebiasaan implements Konverter<CatatanKebiasaan> {

    @Override
    public String keBaris(CatatanKebiasaan c) {
        return CsvUtil.gabung(c.idKebiasaan(), c.tanggal());
    }

    @Override
    public CatatanKebiasaan dariBaris(String baris) {
        String[] k = CsvUtil.pisah(baris, 2, "catatan kebiasaan");
        return new CatatanKebiasaan(k[0], CsvUtil.keTanggal(k[1], "tanggal"));
    }
}