package com.cakrana.repository;

import com.cakrana.model.Aktivitas;
import com.cakrana.model.Kebiasaan;
import com.cakrana.model.Tugas;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.StringJoiner;

/**
 * Format baris:
 *   KEBIASAAN;id;nama;tanggal1,tanggal2
 *   TUGAS;id;nama;deadline;jam;selesai;keterangan
 * Tanda ';' di dalam nama diganti ',' agar format tidak rusak. Pemilik: Anggota 3.
 */
public class AktivitasKonverter implements Konverter<Aktivitas> {

    @Override
    public String keBaris(Aktivitas a) {
        String nama = a.getNama().replace(';', ',');
        if (a instanceof Kebiasaan) {
            StringJoiner tgl = new StringJoiner(",");
            for (LocalDate d : ((Kebiasaan) a).getTanggalSelesai()) tgl.add(d.toString());
            return "KEBIASAAN;" + a.getId() + ";" + nama + ";" + tgl;
        }
        Tugas t = (Tugas) a;
        return "TUGAS;" + t.getId() + ";" + nama + ";" + t.getDeadline() + ";" + t.getJam()
                + ";" + t.isSelesai() + ";" + t.getKeterangan().replace(';', ',');
    }

    @Override
    public Aktivitas dariBaris(String baris) {
        String[] p = baris.split(";", -1);
        switch (p[0]) {
            case "KEBIASAAN": {
                Kebiasaan k = new Kebiasaan(Integer.parseInt(p[1]), p[2]);
                if (!p[3].isEmpty()) {
                    for (String tgl : p[3].split(",")) k.tandai(LocalDate.parse(tgl));
                }
                return k;
            }
            case "TUGAS": {
                Tugas t = new Tugas(Integer.parseInt(p[1]), p[2], LocalDate.parse(p[3]),
                        LocalTime.parse(p[4]), p[6]);
                t.setSelesai(Boolean.parseBoolean(p[5]));
                return t;
            }
            default:
                throw new IllegalArgumentException("Baris tidak dikenal: " + baris);
        }
    }
}
