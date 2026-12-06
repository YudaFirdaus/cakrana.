package com.cakrana.repository;

import com.cakrana.exception.DataTidakValidException;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * Repository yang menyimpan data ke satu file CSV. Satu baris = satu objek.
 * Cara mengubah objek menjadi baris (dan sebaliknya) diserahkan ke Konverter&lt;T&gt;,
 * sehingga class ini bisa dipakai untuk tipe apa saja.
 */
public class CsvRepository<T> implements Repository<T> {

    private final Path file;
    private final Konverter<T> konverter;

    public CsvRepository(Path file, Konverter<T> konverter) {
        this.file = file;
        this.konverter = konverter;
    }

    @Override
    public List<T> muatSemua() {
        List<T> hasil = new ArrayList<>();
        if (!Files.exists(file)) return hasil; // file belum ada = daftar kosong

        try (BufferedReader pembaca = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            String baris;
            int nomor = 0;
            while ((baris = pembaca.readLine()) != null) {
                nomor++;
                if (baris.isBlank()) continue;
                try {
                    hasil.add(konverter.dariBaris(baris));
                } catch (DataTidakValidException e) {
                    // bungkus ulang agar pesan memuat nomor baris yang rusak
                    throw new DataTidakValidException(e.getMessage() + " (file " + file.getFileName() + ")", nomor);
                } catch (RuntimeException e) {
                    throw new DataTidakValidException("Baris tidak bisa dibaca (file " + file.getFileName() + "): " + e, nomor);
                }
            }
        } catch (IOException e) {
            throw new DataTidakValidException("Gagal membaca file " + file + ": " + e.getMessage(), e);
        }
        return hasil;
    }

    @Override
    public void simpanSemua(List<T> data) {
        try {
            Path folder = file.toAbsolutePath().getParent();
            if (folder != null) Files.createDirectories(folder);

            // Tulis ke file sementara dulu, baru dipindah. Bila gagal di tengah jalan, file lama tetap utuh.
            Path sementara = Files.createTempFile(folder, "cakrana-", ".tmp");
            try (BufferedWriter penulis = Files.newBufferedWriter(sementara, StandardCharsets.UTF_8)) {
                for (T item : data) {
                    penulis.write(konverter.keBaris(item));
                    penulis.newLine();
                }
            } catch (IOException | RuntimeException e) {
                Files.deleteIfExists(sementara);
                throw e;
            }
            Files.move(sementara, file, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new DataTidakValidException("Gagal menyimpan file " + file + ": " + e.getMessage(), e);
        }
    }

    @Override
    public void tambah(T item) {
        List<T> data = muatSemua();
        data.add(item);
        simpanSemua(data);
    }

    @Override
    public boolean ubah(Predicate<T> cocok, T baru) {
        List<T> data = muatSemua();
        for (int i = 0; i < data.size(); i++) {
            if (cocok.test(data.get(i))) {
                data.set(i, baru);
                simpanSemua(data);
                return true;
            }
        }
        return false;
    }

    @Override
    public int hapus(Predicate<T> cocok) {
        List<T> data = muatSemua();
        int sebelum = data.size();
        data.removeIf(cocok);
        int terhapus = sebelum - data.size();
        if (terhapus > 0) simpanSemua(data);
        return terhapus;
    }

    public Path getFile() { return file; }
}
