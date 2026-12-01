package com.cakrana.repository;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** File handling dengan I/O Stream; berlaku untuk tipe T apa pun. Pemilik: Anggota 3. */
public class CsvRepository<T> implements Repository<T> {
    private final Path file;
    private final Konverter<T> konverter;

    public CsvRepository(Path file, Konverter<T> konverter) {
        this.file = file;
        this.konverter = konverter;
    }

    @Override
    public List<T> muat() throws IOException {
        List<T> hasil = new ArrayList<>();
        if (!Files.exists(file)) return hasil;
        try (BufferedReader br = Files.newBufferedReader(file)) {
            String baris;
            while ((baris = br.readLine()) != null) {
                if (!baris.isBlank()) hasil.add(konverter.dariBaris(baris));
            }
        }
        return hasil;
    }

    @Override
    public void simpan(List<T> data) throws IOException {
        try (BufferedWriter bw = Files.newBufferedWriter(file)) {
            for (T objek : data) {
                bw.write(konverter.keBaris(objek));
                bw.newLine();
            }
        }
    }
}
