package com.cakrana.repository;

import com.cakrana.exception.DataTidakValidException;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Peta lokasi file milik satu akun. Struktur (bagian 7):
 * <pre>
 * data/
 *   akun.csv
 *   &lt;username&gt;/  kebiasaan.csv, catatan_kebiasaan.csv, agenda.csv, transaksi.csv,
 *                wishlist.csv, pengingat.csv, pengaturan.csv, foto.png (opsional)
 * </pre>
 */
public class FolderPengguna {

    public static final Path ROOT_BAWAAN = Path.of("data");

    /** Username dipakai sebagai nama folder, jadi dibatasi huruf kecil, angka, garis bawah. */
    private static final Pattern POLA_USERNAME = Pattern.compile("[a-z0-9_]{3,20}");

    private final Path root;
    private final String username;

    public FolderPengguna(String username) {
        this(ROOT_BAWAAN, username);
    }

    public FolderPengguna(Path root, String username) {
        if (!usernameValid(username)) {
            throw new DataTidakValidException("Username tidak valid untuk nama folder: " + username);
        }
        this.root = root;
        this.username = username;
    }

    public static boolean usernameValid(String username) {
        return username != null && POLA_USERNAME.matcher(username).matches();
    }

    public static Path fileAkun(Path root) { return root.resolve("akun.csv"); }

    // ---------- lokasi ----------

    public Path getFolder() { return root.resolve(username); }
    public Path fileKebiasaan() { return getFolder().resolve("kebiasaan.csv"); }
    public Path fileCatatanKebiasaan() { return getFolder().resolve("catatan_kebiasaan.csv"); }
    public Path fileAgenda() { return getFolder().resolve("agenda.csv"); }
    public Path fileTransaksi() { return getFolder().resolve("transaksi.csv"); }
    public Path fileWishlist() { return getFolder().resolve("wishlist.csv"); }
    public Path filePengingat() { return getFolder().resolve("pengingat.csv"); }
    public Path filePengaturan() { return getFolder().resolve("pengaturan.csv"); }
    public Path fileFoto() { return getFolder().resolve("foto.png"); }

    // ---------- aksi ----------

    /** Membuat folder akun bila belum ada. */
    public void buat() {
        try {
            Files.createDirectories(getFolder());
        } catch (IOException e) {
            throw new DataTidakValidException("Gagal membuat folder " + getFolder() + ": " + e.getMessage(), e);
        }
    }

    /** Foto dari file apa saja (jpg, png, gif, bmp) disalin ke folder akun sebagai foto.png. Mengembalikan path-nya. */
    public Path simpanFoto(Path sumber) {
        buat();
        try {
            BufferedImage gambar = ImageIO.read(sumber.toFile());
            if (gambar == null) throw new DataTidakValidException("File bukan gambar yang didukung: " + sumber.getFileName());
            ImageIO.write(gambar, "png", fileFoto().toFile());
            return fileFoto();
        } catch (IOException e) {
            throw new DataTidakValidException("Gagal menyimpan foto: " + e.getMessage(), e);
        }
    }

    /** Ekspor: menyalin semua file CSV akun ke folder tujuan. Mengembalikan jumlah file yang disalin. */
    public int eksporKe(Path tujuan) {
        List<Path> daftar = daftarCsv();
        try {
            Files.createDirectories(tujuan);
            for (Path p : daftar) {
                Files.copy(p, tujuan.resolve(p.getFileName()), StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new DataTidakValidException("Gagal ekspor ke " + tujuan + ": " + e.getMessage(), e);
        }
        return daftar.size();
    }

    /** Hapus semua data: seluruh file CSV akun dihapus. Akun dan foto tetap ada. Mengembalikan jumlah file. */
    public int hapusSemuaData() {
        List<Path> daftar = daftarCsv();
        try {
            for (Path p : daftar) Files.deleteIfExists(p);
        } catch (IOException e) {
            throw new DataTidakValidException("Gagal menghapus data: " + e.getMessage(), e);
        }
        return daftar.size();
    }

    /** Hapus seluruh folder akun (dipakai saat hapus akun). */
    public void hapusFolder() {
        if (!Files.exists(getFolder())) return;
        try (Stream<Path> isi = Files.walk(getFolder())) {
            List<Path> urut = isi.sorted(Comparator.reverseOrder()).toList(); // isi folder dulu, folder terakhir
            for (Path p : urut) Files.deleteIfExists(p);
        } catch (IOException e) {
            throw new DataTidakValidException("Gagal menghapus folder akun: " + e.getMessage(), e);
        }
    }

    private List<Path> daftarCsv() {
        List<Path> hasil = new ArrayList<>();
        if (!Files.isDirectory(getFolder())) return hasil;
        try (Stream<Path> isi = Files.list(getFolder())) {
            isi.filter(p -> p.getFileName().toString().endsWith(".csv")).forEach(hasil::add);
        } catch (IOException e) {
            throw new DataTidakValidException("Gagal membaca folder akun: " + e.getMessage(), e);
        }
        return hasil;
    }
}
