package com.cakrana.repository;

import com.cakrana.model.Wishlist;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/** Format baris: id;nama;harga;nominalKotak;dibeli;tanggalBeli;dariTabungan;kotakTercentang (nomor dipisah koma) */
public class KonverterWishlist implements Konverter<Wishlist> {

    @Override
    public String keBaris(Wishlist w) {
        String kotak = w.getKotakTercentang().stream().map(String::valueOf).collect(Collectors.joining(","));
        return CsvUtil.gabung(w.getId(), CsvUtil.bersih(w.getNama()), w.getHarga(), w.getNominalKotak(),
                w.isDibeli(), w.getTanggalBeli(), w.isDariTabungan(), kotak);
    }

    @Override
    public Wishlist dariBaris(String baris) {
        String[] k = CsvUtil.pisah(baris, 8, "wishlist");
        List<Integer> kotak = new ArrayList<>();
        if (!k[7].isBlank()) {
            for (String nomor : k[7].split(",")) kotak.add(CsvUtil.keInt(nomor, "kotakTercentang"));
        }
        return new Wishlist(CsvUtil.keInt(k[0], "id"), k[1], CsvUtil.keLong(k[2], "harga"),
                CsvUtil.keLong(k[3], "nominalKotak"), kotak, CsvUtil.keBoolean(k[4], "dibeli"),
                CsvUtil.keTanggalAtauNull(k[5], "tanggalBeli"), CsvUtil.keBoolean(k[6], "dariTabungan"));
    }
}
