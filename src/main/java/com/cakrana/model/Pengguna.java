package com.cakrana.model;

/**
 * Data satu akun. Password TIDAK pernah disimpan sebagai teks asli,
 * hanya hash (hasil acak satu arah) dan salt (garam acak), keduanya dalam teks Base64.
 */
public class Pengguna {

    private final String username;   // selalu huruf kecil
    private String nama;
    private String hash;
    private String salt;
    private String pathFoto;         // kosong bila tidak punya foto

    public Pengguna(String username, String nama, String hash, String salt, String pathFoto) {
        this.username = username;
        this.nama = nama;
        this.hash = hash;
        this.salt = salt;
        this.pathFoto = pathFoto == null ? "" : pathFoto;
    }

    public String getUsername() { return username; }
    public String getNama() { return nama; }
    public String getHash() { return hash; }
    public String getSalt() { return salt; }
    public String getPathFoto() { return pathFoto; }
    public boolean punyaFoto() { return !pathFoto.isEmpty(); }

    public void setNama(String nama) { this.nama = nama; }
    public void setPathFoto(String pathFoto) { this.pathFoto = pathFoto == null ? "" : pathFoto; }

    public void setKataSandi(String hash, String salt) {
        this.hash = hash;
        this.salt = salt;
    }

    /** Huruf pertama nama (huruf besar), dipakai Profil bila tidak ada foto. */
    public String getInisial() {
        String n = nama == null ? "" : nama.trim();
        return n.isEmpty() ? "?" : n.substring(0, 1).toUpperCase();
    }
}
