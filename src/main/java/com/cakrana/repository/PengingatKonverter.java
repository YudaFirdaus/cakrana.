package com.cakrana.repository;

import com.cakrana.model.Pengingat;
import com.cakrana.model.Pengulangan;

import java.time.LocalDateTime;

/** Format: id;idAktivitas;judul;awal;pengulangan;aktif;terakhirBerdering (kosong bila belum). Pemilik: Anggota 3. */
public class PengingatKonverter implements Konverter<Pengingat> {

    @Override
    public String keBaris(Pengingat p) {
        return p.getId() + ";" + p.getIdAktivitas() + ";" + p.getJudul().replace(';', ',') + ";"
                + p.getAwal() + ";" + p.getPengulangan() + ";" + p.isAktif() + ";"
                + (p.getTerakhirBerdering() == null ? "" : p.getTerakhirBerdering());
    }

    @Override
    public Pengingat dariBaris(String baris) {
        String[] k = baris.split(";", -1);
        LocalDateTime terakhir = k[6].isEmpty() ? null : LocalDateTime.parse(k[6]);
        return new Pengingat(Integer.parseInt(k[0]), Integer.parseInt(k[1]), k[2],
                LocalDateTime.parse(k[3]), Pengulangan.dari(k[4]), Boolean.parseBoolean(k[5]), terakhir);
    }
}
