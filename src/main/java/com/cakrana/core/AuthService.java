package com.cakrana.core;

import com.cakrana.exception.DataTidakValidException;
import com.cakrana.exception.LoginGagalException;
import com.cakrana.model.Pengguna;
import com.cakrana.repository.CsvRepository;
import com.cakrana.repository.FolderPengguna;
import com.cakrana.repository.KonverterPengguna;
import com.cakrana.repository.Repository;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Locale;

/**
 * Urusan akun: daftar, masuk, ganti password, ubah profil, hapus akun.
 * Password disimpan sebagai hash PBKDF2 + salt acak, tidak pernah sebagai teks asli.
 */
public class AuthService {

    private static final int ITERASI = 120_000;
    private static final int PANJANG_KUNCI_BIT = 256;
    private static final int PANJANG_SALT_BYTE = 16;
    public static final int PASSWORD_MINIMAL = 6;

    private final Path root;
    private final Repository<Pengguna> repoAkun;
    private final SecureRandom acak = new SecureRandom();

    public AuthService() { this(FolderPengguna.ROOT_BAWAAN); }

    public AuthService(Path root) {
        this.root = root;
        this.repoAkun = new CsvRepository<>(FolderPengguna.fileAkun(root), new KonverterPengguna());
    }

    /** Mendaftarkan akun baru. Belum otomatis masuk. */
    public Pengguna daftar(String username, String password, String nama) {
        String u = normalisasi(username);
        if (!FolderPengguna.usernameValid(u)) {
            throw new DataTidakValidException("Username harus 3 sampai 20 karakter: huruf, angka, atau garis bawah.");
        }
        periksaPassword(password);
        if (nama == null || nama.isBlank()) nama = u;
        if (cari(u) != null) throw new DataTidakValidException("Username \"" + u + "\" sudah dipakai.");

        byte[] salt = buatSalt();
        Pengguna baru = new Pengguna(u, nama.trim(), Base64.getEncoder().encodeToString(hitung(password, salt)),
                Base64.getEncoder().encodeToString(salt), "");
        new FolderPengguna(root, u).buat();
        repoAkun.tambah(baru);
        return baru;
    }

    /** Masuk. Bila berhasil, Sesi diisi. Pesan gagal sengaja sama agar tidak membocorkan username mana yang ada. */
    public Pengguna masuk(String username, String password) {
        Pengguna p = cari(normalisasi(username));
        if (p == null) {
            hitung(password == null ? "" : password, buatSalt()); // waktu kerja dibuat sama
            throw new LoginGagalException("Username atau password salah.");
        }
        if (!passwordCocok(p, password)) throw new LoginGagalException("Username atau password salah.");
        Sesi.getInstance().mulai(p, new FolderPengguna(root, p.getUsername()));
        return p;
    }

    public void keluar() { Sesi.getInstance().akhiri(); }

    public void gantiPassword(String lama, String baru) {
        Pengguna p = Sesi.getInstance().getPengguna();
        if (!passwordCocok(p, lama)) throw new LoginGagalException("Password lama salah.");
        periksaPassword(baru);
        byte[] salt = buatSalt(); // salt baru setiap ganti password
        p.setKataSandi(Base64.getEncoder().encodeToString(hitung(baru, salt)), Base64.getEncoder().encodeToString(salt));
        simpanPengguna(p);
    }

    public void ubahNama(String namaBaru) {
        if (namaBaru == null || namaBaru.isBlank()) throw new DataTidakValidException("Nama tampilan wajib diisi.");
        Pengguna p = Sesi.getInstance().getPengguna();
        p.setNama(namaBaru.trim());
        simpanPengguna(p);
    }

    /** Foto dari file disalin ke folder akun. */
    public void ubahFoto(Path fileGambar) {
        Pengguna p = Sesi.getInstance().getPengguna();
        Path hasil = Sesi.getInstance().getFolder().simpanFoto(fileGambar);
        p.setPathFoto(hasil.toString());
        simpanPengguna(p);
    }

    /** Hapus akun butuh konfirmasi password, lalu akun dan seluruh foldernya dihapus. */
    public void hapusAkun(String password) {
        Pengguna p = Sesi.getInstance().getPengguna();
        if (!passwordCocok(p, password)) throw new LoginGagalException("Password salah, akun tidak dihapus.");
        FolderPengguna folder = Sesi.getInstance().getFolder();
        repoAkun.hapus(x -> x.getUsername().equals(p.getUsername()));
        folder.hapusFolder();
        Sesi.getInstance().akhiri();
    }

    // ---------- bagian dalam ----------

    private Pengguna cari(String username) {
        for (Pengguna p : repoAkun.muatSemua()) {
            if (p.getUsername().equals(username)) return p;
        }
        return null;
    }

    private void simpanPengguna(Pengguna p) {
        if (!repoAkun.ubah(x -> x.getUsername().equals(p.getUsername()), p)) {
            throw new DataTidakValidException("Akun " + p.getUsername() + " tidak ditemukan di akun.csv.");
        }
    }

    private static String normalisasi(String username) {
        return username == null ? "" : username.trim().toLowerCase(Locale.ROOT);
    }

    private static void periksaPassword(String password) {
        if (password == null || password.length() < PASSWORD_MINIMAL) {
            throw new DataTidakValidException("Password minimal " + PASSWORD_MINIMAL + " karakter.");
        }
    }

    private byte[] buatSalt() {
        byte[] salt = new byte[PANJANG_SALT_BYTE];
        acak.nextBytes(salt);
        return salt;
    }

    /** PBKDF2: mengacak password + salt ribuan kali, hasilnya tidak bisa dibalik jadi password. */
    static byte[] hitung(String password, byte[] salt) {
        try {
            PBEKeySpec spek = new PBEKeySpec(password.toCharArray(), salt, ITERASI, PANJANG_KUNCI_BIT);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spek).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("PBKDF2 tidak tersedia di Java ini.", e);
        }
    }

    private static boolean passwordCocok(Pengguna p, String password) {
        if (password == null) return false;
        byte[] salt = Base64.getDecoder().decode(p.getSalt());
        byte[] seharusnya = Base64.getDecoder().decode(p.getHash());
        return MessageDigest.isEqual(seharusnya, hitung(password, salt)); // pembanding waktu-tetap
    }
}
