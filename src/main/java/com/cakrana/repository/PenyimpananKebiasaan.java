package com.cakrana.repository;

import com.cakrana.model.CatatanKebiasaan;
import com.cakrana.model.Kebiasaan;

import java.time.LocalDate;
import java.util.*;

public final class PenyimpananKebiasaan {

    private PenyimpananKebiasaan() { }

    public static List<Kebiasaan> muat(FolderPengguna folder) {
        List<CatatanKebiasaan> catatan =
                new CsvRepository<>(folder.fileCatatanKebiasaan(), new KonverterCatatanKebiasaan()).muatSemua();

        Map<String, Set<LocalDate>> catatanPerId = new HashMap<>();
        for (CatatanKebiasaan c : catatan) {
            catatanPerId.computeIfAbsent(c.idKebiasaan(), k -> new HashSet<>()).add(c.tanggal());
        }

        return new CsvRepository<>(folder.fileKebiasaan(), new KonverterKebiasaan(catatanPerId)).muatSemua();
    }

    public static void simpan(FolderPengguna folder, List<Kebiasaan> daftar) {
        new CsvRepository<>(folder.fileKebiasaan(), new KonverterKebiasaan()).simpanSemua(daftar);

        List<CatatanKebiasaan> catatan = new ArrayList<>();
        for (Kebiasaan b : daftar) {
            for (LocalDate tanggal : b.getTanggalSelesai()) {
                catatan.add(new CatatanKebiasaan(b.getId(), tanggal));
            }
        }
        new CsvRepository<>(folder.fileCatatanKebiasaan(), new KonverterCatatanKebiasaan()).simpanSemua(catatan);
    }
}