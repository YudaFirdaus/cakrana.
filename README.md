# Cakrana

Roda tenaga hidup: kebiasaan, tugas, dan tabungan dalam satu aplikasi desktop.
Java 25 + JavaFX 25 + Maven.

## Membuka dan menjalankan (IntelliJ IDEA)

1. File > Open > pilih file `pom.xml` (atau folder proyek) > Open as Project.
2. Tunggu Maven mengunduh library (pojok kanan bawah).
3. File > Project Structure > Project > SDK: pilih JDK 25. Language level: 25.
4. Buka `src/main/java/com/cakrana/Launcher.java`, klik panah hijau di sebelah `main` > Run.

Alternatif lewat terminal (perlu Maven terpasang): `mvn javafx:run`

## Struktur

| Folder | Isi |
|---|---|
| `src/main/java/com/cakrana/model` | Aktivitas, Kebiasaan, Tugas, Tabungan, Transaksi, Wishlist, AktivitasFactory |
| `src/main/java/com/cakrana/core` | DataManager (Singleton), Pengamat (Observer) |
| `src/main/java/com/cakrana/controller` | AktivitasController, TabunganController |
| `src/main/java/com/cakrana/repository` | Repository, Konverter, CsvRepository, AktivitasKonverter |
| `src/main/java/com/cakrana/view` | MainApp dan halaman JavaFX |
| `src/main/resources` | cakrana.css |

## Pembagian tugas

Lihat dokumen Cakrana: Pembagian Tugas dan Tahapan Kerja.

## Pengingat (baru)

| Class | Fungsi | Pemilik |
|---|---|---|
| `model/Pengulangan`, `model/Pengingat`, `model/PengaturanPengingat` | Data pengingat dan pilihan pengguna | Anggota 3 |
| `core/PengingatService` | Singleton + Observer, memeriksa pengingat tiap 20 detik di thread latar | Anggota 2 |
| `core/PendengarPengingat` | Interface Observer | Anggota 2 |
| `controller/PengingatController` | Membuat pengingat dari Tugas dan Kebiasaan | Anggota 2 |
| `repository/PengingatKonverter` | Simpan dan baca CSV | Anggota 3 |
| `core/NotifikasiSistem` | Bunyi dan notifikasi Windows | Anggota 1 |
| `view/NotifikasiPengingat` | Dialog di dalam aplikasi (JavaFX) | Anggota 1 |

Uji logika tanpa JavaFX: jalankan `com.cakrana.PengingatDemo`.
