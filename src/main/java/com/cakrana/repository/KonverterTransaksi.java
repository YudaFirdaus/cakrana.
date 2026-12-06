package com.cakrana.repository;

import com.cakrana.exception.DataTidakValidException;
import com.cakrana.model.JenisTransaksi;
import com.cakrana.model.Transaksi;

/** Format baris: id;tanggal;JENIS;jumlah;idWishlist;keterangan */
public class KonverterTransaksi implements Konverter<Transaksi> {

    @Override
    public String keBaris(Transaksi t) {
        return CsvUtil.gabung(t.getId(), t.getTanggal(), t.getJenis().name(), t.getJumlah(),
                t.getIdWishlist(), CsvUtil.bersih(t.getKeterangan()));
    }

    @Override
    public Transaksi dariBaris(String baris) {
        String[] k = CsvUtil.pisah(baris, 6, "transaksi");
        JenisTransaksi jenis;
        try {
            jenis = JenisTransaksi.valueOf(k[2].trim());
        } catch (IllegalArgumentException e) {
            throw new DataTidakValidException("Jenis transaksi tidak dikenal: \"" + k[2] + "\".");
        }
        return new Transaksi(CsvUtil.keInt(k[0], "id"), CsvUtil.keTanggal(k[1], "tanggal"), jenis,
                CsvUtil.keLong(k[3], "jumlah"), k[5], CsvUtil.keInt(k[4], "idWishlist"));
    }
}
