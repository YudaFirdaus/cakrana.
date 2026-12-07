package com.cakrana.view;

import com.cakrana.controller.KebiasaanController;
import com.cakrana.controller.PengingatController;
import com.cakrana.core.DataManager;
import com.cakrana.core.Pengamat;
import com.cakrana.core.PengingatService;
import com.cakrana.core.Sesi;
import com.cakrana.model.Frekuensi;
import com.cakrana.model.HariTertentu;
import com.cakrana.model.Kebiasaan;
import com.cakrana.model.Pengingat;
import com.cakrana.model.SetiapHari;
import com.cakrana.model.TargetMingguan;
import com.cakrana.repository.FolderPengguna;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.shape.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.net.URL;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

public class KebiasaanView extends ScrollPane implements Pengamat {

    private static final String[] NAMA_HARI = {"Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"};
    private static final Locale LOKAL_ID = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter FORMAT_JAM = DateTimeFormatter.ofPattern("HH.mm");
    private static final DateTimeFormatter FORMAT_BULAN_PENUH = DateTimeFormatter.ofPattern("MMMM", LOKAL_ID);
    private static final DateTimeFormatter FORMAT_BULAN_PENDEK = DateTimeFormatter.ofPattern("MMM", LOKAL_ID);

    private final KebiasaanController controller;
    private final PengingatController pengingatController;
    private final VBox kartuTabel;
    private final VBox kartuKurva;
    private final VBox kartuTarget;
    private final VBox kartuArsip;

    private LocalDate seninDitampilkan;

    public KebiasaanView() {
        pastikanDataDimuat();
        this.controller = new KebiasaanController(); // membuat penghubung logika ke KebiasaanController
        this.pengingatController = new PengingatController(); // membuat penghubung logika ke PengingatController
        this.seninDitampilkan = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        DataManager.getInstance().daftarkan(this);

        getStyleClass().add("scroll-transparan"); // menambahkan kelas gaya dari file CSS
        setFitToWidth(true); // menyesuaikan lebar isi agar mengikuti lebar layar

        VBox areaTengah = new VBox(20); // membuat wadah vertikal dengan jarak antar elemen 20px
        areaTengah.setPadding(new Insets(24)); // mengatur jarak batas dalam (padding) wadah

        HBox barisHeader = new HBox(12); // membuat wadah mendatar dengan jarak antar elemen 12px
        barisHeader.setAlignment(Pos.CENTER_LEFT); // mengatur perataan posisi elemen di dalam wadah

        Label judulHalaman = new Label("Kebiasaan"); // membuat komponen teks label
        judulHalaman.getStyleClass().add("judul-halaman");

        Region pendorong = new Region(); // membuat ruang kosong pendorong tata letak
        HBox.setHgrow(pendorong, Priority.ALWAYS); // membuat elemen melar mengisi sisa ruang mendatar

        Button tombolTambah = new Button("+ Kebiasaan"); // membuat komponen tombol klik
        tombolTambah.getStyleClass().add("kartu");
        tombolTambah.setStyle("-fx-text-fill: #1E293B; -fx-font-weight: bold; -fx-padding: 10 18; -fx-cursor: hand;"); // mengatur gaya visual langsung pada komponen
        tombolTambah.setOnAction(e -> bukaFormKebiasaan(null)); // mengatur aksi yang dijalankan saat komponen diklik

        barisHeader.getChildren().addAll(judulHalaman, pendorong, tombolTambah); // memasukkan beberapa elemen sekaligus ke dalam wadah

        kartuTabel = new VBox(8);
        kartuTabel.setPadding(new Insets(20));
        kartuTabel.getStyleClass().add("kartu");

        HBox barisBawah = new HBox(16);

        kartuKurva = new VBox(8);
        kartuKurva.setPrefHeight(240); // mengatur tinggi komponen
        kartuKurva.setPadding(new Insets(20));
        kartuKurva.getStyleClass().add("kartu");
        HBox.setHgrow(kartuKurva, Priority.ALWAYS);

        kartuTarget = new VBox(12);
        kartuTarget.setPrefWidth(320); // mengatur lebar komponen
        kartuTarget.setMinWidth(300); // mengunci batas lebar minimum komponen
        kartuTarget.setPadding(new Insets(20));
        kartuTarget.getStyleClass().add("kartu");

        barisBawah.getChildren().addAll(kartuKurva, kartuTarget);

        kartuArsip = new VBox(10);
        kartuArsip.setPadding(new Insets(20));
        kartuArsip.getStyleClass().add("kartu");

        areaTengah.getChildren().addAll(barisHeader, kartuTabel, barisBawah, kartuArsip);
        setContent(areaTengah); // memasang wadah utama ke dalam area gulir ScrollPane

        muatUlang();
    }

    private void pastikanDataDimuat() {
        DataManager dm = DataManager.getInstance();
        if (dm.getFolderAktif() == null) {
            FolderPengguna folder = Sesi.getInstance().isAktif()
                    ? Sesi.getInstance().getFolder()
                    : new FolderPengguna("default_user");
            dm.muatUntuk(folder);
        }
    }

    @Override
    public void diperbarui() {
        muatUlang();
    }

    public void muatUlang() {
        LocalDate hariIni = LocalDate.now();
        LocalDate seninPekanIni = hariIni.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        if (seninDitampilkan == null) {
            seninDitampilkan = seninPekanIni;
        }

        perbaruiKartuTabel(hariIni, seninPekanIni, seninDitampilkan);
        perbaruiKartuKurva(hariIni, seninDitampilkan);
        perbaruiKartuTarget(hariIni, seninPekanIni, seninDitampilkan);
        perbaruiKartuArsip(hariIni);
    }

    private void perbaruiKartuTabel(LocalDate hariIni, LocalDate seninPekanIni, LocalDate seninPekan) {
        kartuTabel.getChildren().clear(); // menghapus seluruh isi elemen di dalam wadah
        kartuTabel.getChildren().add(buatBarisNavigasiPekan(seninPekanIni, seninPekan));
        kartuTabel.getChildren().add(buatBarisHeaderHari(hariIni, seninPekan)); // menambahkan header nama hari & tanggal

        List<Kebiasaan> daftarAktif = controller.getDaftarKebiasaanAktif(); // mengambil daftar kebiasaan aktif dari controller
        if (daftarAktif.isEmpty()) {
            Label kosong = new Label("Belum ada kebiasaan aktif. Klik \"+ Kebiasaan\" untuk mulai.");
            kosong.getStyleClass().add("label-redup");
            kosong.setPadding(new Insets(12, 0, 4, 0));
            kartuTabel.getChildren().add(kosong);
            return;
        }

        for (Kebiasaan item : daftarAktif) {
            kartuTabel.getChildren().add(buatBarisKebiasaan(item, hariIni, seninPekanIni, seninPekan));
        }
    }

    private HBox buatBarisNavigasiPekan(LocalDate seninPekanIni, LocalDate seninPekan) {
        HBox barisNav = new HBox(8);
        barisNav.setAlignment(Pos.CENTER_LEFT);
        barisNav.setPadding(new Insets(0, 0, 8, 0));

        // --- Kiri (di atas kolom Kebiasaan): navigasi pekan dengan nama bulan saja ---
        Button btnPekanSebelumnya = new Button("<");
        btnPekanSebelumnya.getStyleClass().add("tombol-baris-sekunder");
        btnPekanSebelumnya.setOnAction(e -> {
            seninDitampilkan = seninDitampilkan.minusWeeks(1);
            muatUlang();
        });

        LocalDate mingguPekan = seninPekan.plusDays(6);
        String teksBulan = (seninPekan.getMonth() == mingguPekan.getMonth())
                ? kapitalAwal(seninPekan.format(FORMAT_BULAN_PENUH))
                : kapitalAwal(seninPekan.format(FORMAT_BULAN_PENDEK)) + " – "
                + kapitalAwal(mingguPekan.format(FORMAT_BULAN_PENDEK));

        Label lblBulan = new Label(teksBulan);
        lblBulan.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1E293B;");
        lblBulan.setPadding(new Insets(0, 4, 0, 4));

        Button btnPekanBerikutnya = new Button(">");
        btnPekanBerikutnya.getStyleClass().add("tombol-baris-sekunder");
        btnPekanBerikutnya.setOnAction(e -> {
            seninDitampilkan = seninDitampilkan.plusWeeks(1);
            muatUlang();
        });

        barisNav.getChildren().addAll(btnPekanSebelumnya, lblBulan, btnPekanBerikutnya);

        if (!seninPekan.equals(seninPekanIni)) {
            Button btnPekanIni = new Button("Pekan ini");
            btnPekanIni.getStyleClass().add("tombol-baris-sekunder");
            btnPekanIni.setOnAction(e -> {
                seninDitampilkan = seninPekanIni;
                muatUlang();
            });
            barisNav.getChildren().add(btnPekanIni);
        }

        Region pendorong = new Region();
        HBox.setHgrow(pendorong, Priority.ALWAYS);

        // --- Kanan (di atas kolom Pekan): navigasi tahun < 2026 > ---
        Button btnTahunSebelumnya = new Button("<");
        btnTahunSebelumnya.getStyleClass().add("tombol-baris-sekunder");
        btnTahunSebelumnya.setOnAction(e -> {
            seninDitampilkan = seninDitampilkan.minusYears(1)
                    .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            muatUlang();
        });

        int tahunDitampilkan = seninPekan.plusDays(3).getYear();
        Label lblTahun = new Label(String.valueOf(tahunDitampilkan));
        lblTahun.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1E293B;");
        lblTahun.setPadding(new Insets(0, 4, 0, 4));

        Button btnTahunBerikutnya = new Button(">");
        btnTahunBerikutnya.getStyleClass().add("tombol-baris-sekunder");
        btnTahunBerikutnya.setOnAction(e -> {
            seninDitampilkan = seninDitampilkan.plusYears(1)
                    .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            muatUlang();
        });

        barisNav.getChildren().addAll(pendorong, btnTahunSebelumnya, lblTahun, btnTahunBerikutnya);
        return barisNav;
    }

    private String kapitalAwal(String teks) {
        if (teks == null || teks.isEmpty()) return "";
        return teks.substring(0, 1).toUpperCase(LOKAL_ID) + teks.substring(1);
    }

    private void perbaruiKartuKurva(LocalDate hariIni, LocalDate seninPekan) {
        kartuKurva.getChildren().clear();

        Label judulKurva = new Label("Kurva harian");
        judulKurva.getStyleClass().add("judul-kartu");

        Label subjudulKurva = new Label("Hanya kebiasaan yang wajib hari itu");
        subjudulKurva.getStyleClass().add("label-redup");

        Double[] dataPersen = new Double[7];
        for (int i = 0; i < 7; i++) {
            LocalDate tanggalKolom = seninPekan.plusDays(i); // menghitung tanggal untuk kolom hari ke-i
            if (tanggalKolom.isAfter(hariIni)) {
                dataPersen[i] = null;
            } else {
                OptionalDouble persen = controller.getPersenHarian(tanggalKolom); // mengambil persentase capaian harian dari controller
                dataPersen[i] = persen.isPresent() ? persen.getAsDouble() : null;
            }
        }

        Pane wadahGrafik = buatGrafikKurva(dataPersen);

        HBox sumbuHariKurva = new HBox();
        sumbuHariKurva.setAlignment(Pos.CENTER);
        for (String hari : NAMA_HARI) {
            Label lblHari = new Label(hari);
            lblHari.getStyleClass().add("label-redup");
            lblHari.setMaxWidth(Double.MAX_VALUE); // mengizinkan lebar elemen meluas hingga batas maksimal
            lblHari.setAlignment(Pos.CENTER);
            HBox.setHgrow(lblHari, Priority.ALWAYS);
            sumbuHariKurva.getChildren().add(lblHari);
        }

        kartuKurva.getChildren().addAll(judulKurva, subjudulKurva, wadahGrafik, sumbuHariKurva);
    }

    private void perbaruiKartuTarget(LocalDate hariIni, LocalDate seninPekanIni, LocalDate seninPekan) {
        kartuTarget.getChildren().clear();

        Label judulTarget = new Label("Target mingguan");
        judulTarget.getStyleClass().add("judul-kartu");

        Label subjudulTarget = new Label("Dihitung per pekan");
        subjudulTarget.getStyleClass().add("label-redup");

        kartuTarget.getChildren().addAll(judulTarget, subjudulTarget);

        List<Kebiasaan> daftarTarget = controller.getDaftarTargetMingguan(hariIni);
        if (daftarTarget.isEmpty()) {
            Label kosong = new Label("Belum ada kebiasaan bertipe target mingguan.");
            kosong.getStyleClass().add("label-redup");
            kartuTarget.getChildren().add(kosong);
            return;
        }

        LocalDate mingguPekan = seninPekan.plusDays(6);
        LocalDate acuanPekan = seninPekan.equals(seninPekanIni)
                ? hariIni
                : (seninPekan.isBefore(seninPekanIni) ? mingguPekan : seninPekan);

        int modePekan = seninPekan.equals(seninPekanIni) ? 0 : (seninPekan.isBefore(seninPekanIni) ? -1 : 1);
        int sisaHari = (modePekan == 0) ? (7 - hariIni.getDayOfWeek().getValue()) : 0;

        for (Kebiasaan item : daftarTarget) {
            Frekuensi frekuensi = item.getFrekuensiPada(acuanPekan);
            if (frekuensi == null) {
                frekuensi = item.getFrekuensiAktif(hariIni);
            }
            if (!(frekuensi instanceof TargetMingguan tm)) continue;

            int tercapai = tm.hitungCapaianPekan(acuanPekan, item.getTanggalSelesai());
            int target = tm.getTargetPerMinggu();
            int streak = controller.getStreak(item, acuanPekan);

            int[] riwayatEnamPekan = new int[6];
            for (int idx = 0; idx < 5; idx++) {
                LocalDate seninPekanLalu = seninPekan.minusWeeks(5 - idx);
                riwayatEnamPekan[idx] = tm.isTercapaiPada(seninPekanLalu, item.getTanggalSelesai()) ? 1 : 0;
            }
            if (modePekan < 0) {
                riwayatEnamPekan[5] = tm.isTercapaiPada(seninPekan, item.getTanggalSelesai()) ? 1 : 0;
            } else {
                riwayatEnamPekan[5] = tm.isTercapaiPada(seninPekan, item.getTanggalSelesai()) ? 1 : -1;
            }

            VBox blokTarget = buatItemTargetMingguan(
                    item.getNama(),
                    tercapai,
                    target,
                    sisaHari,
                    modePekan,
                    riwayatEnamPekan,
                    streak
            );
            kartuTarget.getChildren().add(blokTarget);
        }
    }

    private void perbaruiKartuArsip(LocalDate hariIni) {
        kartuArsip.getChildren().clear();

        List<Kebiasaan> daftarArsip = controller.getDaftarKebiasaanArsip(); // mengambil daftar kebiasaan yang dihentikan
        kartuArsip.setVisible(!daftarArsip.isEmpty()); // mengatur tampil atau sembunyinya komponen di layar
        kartuArsip.setManaged(!daftarArsip.isEmpty()); // mengatur apakah ruang komponen tetap dihitung tata letak

        if (daftarArsip.isEmpty()) return;

        Label judulArsip = new Label("Arsip Kebiasaan Dihentikan");
        judulArsip.getStyleClass().add("judul-kartu");
        kartuArsip.getChildren().add(judulArsip);

        for (Kebiasaan item : daftarArsip) {
            HBox baris = new HBox(10);
            baris.setAlignment(Pos.CENTER_LEFT);
            baris.setPadding(new Insets(8, 0, 8, 0));
            baris.setStyle("-fx-border-color: #E2E8F0; -fx-border-width: 1 0 0 0;");

            Label lblNama = new Label(item.getNama() + " (" + formatLabelFrekuensi(item.getFrekuensiAktif(hariIni)) + ")");
            lblNama.getStyleClass().add("label-redup");
            HBox.setHgrow(lblNama, Priority.ALWAYS);
            lblNama.setMaxWidth(Double.MAX_VALUE);

            Button btnAktifkan = new Button("Aktifkan Lagi");
            btnAktifkan.getStyleClass().add("tombol-sekunder");
            btnAktifkan.setOnAction(e -> {
                controller.aktifkanKembaliKebiasaan(item); // mengaktifkan kembali kebiasaan yang diarsipkan
                DataManager.getInstance().simpan();
                muatUlang();
            });

            Button btnHapus = new Button("Hapus");
            btnHapus.getStyleClass().add("tombol-baris-hapus");
            btnHapus.setOnAction(e -> {
                Alert konfirmasi = new Alert(Alert.AlertType.CONFIRMATION);
                konfirmasi.setTitle("Hapus Kebiasaan");
                konfirmasi.setHeaderText("Hapus permanen \"" + item.getNama() + "\"?");
                konfirmasi.setContentText("Seluruh riwayat centang kebiasaan ini akan ikut dihapus.");
                Optional<ButtonType> hasil = konfirmasi.showAndWait();
                if (hasil.isPresent() && hasil.get() == ButtonType.OK) {
                    pengingatController.hapusUntukAktivitas(item.getId());
                    controller.hapusPermanen(item);
                    DataManager.getInstance().simpan();
                    muatUlang();
                }
            });

            baris.getChildren().addAll(lblNama, btnAktifkan, btnHapus);
            kartuArsip.getChildren().add(baris);
        }
    }

    private void bukaFormKebiasaan(Kebiasaan editItem) {
        boolean modeEdit = (editItem != null);
        LocalDate hariIni = LocalDate.now();
        LocalDate seninPekanIni = hariIni.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        Frekuensi frekuensiLama = modeEdit ? editItem.getFrekuensiAktif(hariIni) : null;
        LocalTime jamPengingatLama = modeEdit ? cariJamPengingat(editItem.getId()) : null;

        Stage dialog = new Stage(); // membuat jendela dialog baru
        dialog.initModality(Modality.APPLICATION_MODAL); // mengunci interaksi jendela utama selama dialog terbuka
        if (getScene() != null && getScene().getWindow() != null) {
            dialog.initOwner(getScene().getWindow()); // menetapkan jendela utama sebagai induk dialog
        }
        dialog.setTitle(modeEdit ? "Ubah Kebiasaan" : "Tambah Kebiasaan"); // mengatur judul pada bilah atas jendela

        VBox wadahForm = new VBox(16);
        wadahForm.setPadding(new Insets(24));
        wadahForm.setStyle("-fx-background-color: white;");
        wadahForm.setPrefWidth(490);
        wadahForm.setMinWidth(490);
        wadahForm.setMinHeight(Region.USE_PREF_SIZE); // mencegah konten form terpotong secara vertikal

        Label judulDialog = new Label(modeEdit ? "Ubah Kebiasaan" : "Tambah Kebiasaan Baru");
        judulDialog.getStyleClass().add("judul-kartu");

        VBox grupNama = new VBox(6);
        Label lblNama = new Label("Nama kebiasaan");
        lblNama.setStyle("-fx-font-weight: bold; -fx-text-fill: #1E293B;");
        TextField tfNama = new TextField(modeEdit ? editItem.getNama() : ""); // membuat kotak input teks satu baris
        tfNama.setPromptText("Contoh: Baca buku, Joging, Belajar PBO"); // mengatur teks petunjuk saat kotak input masih kosong
        tfNama.getStyleClass().add("input-form");
        grupNama.getChildren().addAll(lblNama, tfNama);

        VBox grupTipe = new VBox(8);
        Label lblTipe = new Label("Frekuensi");
        lblTipe.setStyle("-fx-font-weight: bold; -fx-text-fill: #1E293B;");

        ToggleGroup grupFrekuensi = new ToggleGroup(); // membuat grup agar hanya satu tombol opsi yang aktif
        ToggleButton optSetiapHari = new ToggleButton("Setiap hari"); // membuat tombol pilihan yang bisa aktif/nonaktif
        ToggleButton optHariTertentu = new ToggleButton("Hari tertentu");
        ToggleButton optTargetMingguan = new ToggleButton("Target per minggu");

        optSetiapHari.getStyleClass().add("pil-opsi");
        optHariTertentu.getStyleClass().add("pil-opsi");
        optTargetMingguan.getStyleClass().add("pil-opsi");

        optSetiapHari.setToggleGroup(grupFrekuensi); // mendaftarkan tombol ke dalam grup pilihan
        optHariTertentu.setToggleGroup(grupFrekuensi);
        optTargetMingguan.setToggleGroup(grupFrekuensi);

        grupFrekuensi.selectedToggleProperty().addListener((obs, lama, baru) -> { // memantau perubahan pilihan tombol secara otomatis
            if (baru == null && lama != null) {
                lama.setSelected(true);
            }
        });

        HBox barisPilTipe = new HBox(8, optSetiapHari, optHariTertentu, optTargetMingguan);
        grupTipe.getChildren().addAll(lblTipe, barisPilTipe);

        VBox areaDetailFrekuensi = new VBox(8);
        areaDetailFrekuensi.setPadding(new Insets(12));
        areaDetailFrekuensi.setStyle("-fx-background-color: #F8FAFC; -fx-background-radius: 10;");

        Set<DayOfWeek> hariTerpilihAwal = (frekuensiLama instanceof HariTertentu ht)
                ? ht.getHariTerjadwal()
                : Collections.emptySet();

        ToggleButton[] pilHari = new ToggleButton[7];
        HBox barisPilihHari = new HBox(6);
        barisPilihHari.setAlignment(Pos.CENTER_LEFT);
        for (int i = 0; i < 7; i++) {
            DayOfWeek hariKe = DayOfWeek.of(i + 1); // mengonversi indeks 0..6 menjadi konstanta hari Senin..Minggu
            ToggleButton btnHari = new ToggleButton(NAMA_HARI[i]);
            btnHari.getStyleClass().add("pil-opsi");
            btnHari.setMinWidth(54);
            btnHari.setPrefWidth(54);
            btnHari.setPadding(new Insets(7, 4, 7, 4));
            if (hariTerpilihAwal.contains(hariKe)) {
                btnHari.setSelected(true); // mengatur status tombol atau kotak centang menjadi aktif
            }
            pilHari[i] = btnHari;
            barisPilihHari.getChildren().add(btnHari);
        }

        int nilaiAwalTarget = (frekuensiLama instanceof TargetMingguan tm) ? tm.getTargetPerMinggu() : 3;
        Spinner<Integer> spinnerTarget = new Spinner<>(1, 6, nilaiAwalTarget); // membuat input angka 1-6 dengan tombol naik-turun
        spinnerTarget.setPrefWidth(80);
        HBox barisTarget = new HBox(10, spinnerTarget, new Label("kali dalam sepekan"));
        barisTarget.setAlignment(Pos.CENTER_LEFT);

        // --- Pengaturan pengingat harian kebiasaan ---
        CheckBox cekPengingat = new CheckBox("Ingatkan setiap hari pukul:");
        cekPengingat.setStyle("-fx-font-size: 13px; -fx-font-weight: bold; -fx-text-fill: #1E293B;");
        cekPengingat.setSelected(jamPengingatLama != null);

        String jamAwal = (jamPengingatLama != null) ? String.format("%02d", jamPengingatLama.getHour()) : "08";
        String menitAwal = (jamPengingatLama != null) ? String.format("%02d", jamPengingatLama.getMinute()) : "00";

        ComboBox<String> cbJamPengingat = buatComboJam(jamAwal);
        ComboBox<String> cbMenitPengingat = buatComboMenit(menitAwal);
        cbJamPengingat.setDisable(!cekPengingat.isSelected());
        cbMenitPengingat.setDisable(!cekPengingat.isSelected());

        cekPengingat.setOnAction(e -> {
            boolean aktif = cekPengingat.isSelected();
            cbJamPengingat.setDisable(!aktif);
            cbMenitPengingat.setDisable(!aktif);
        });

        HBox barisPengingat = new HBox(8, cekPengingat, cbJamPengingat, new Label(":"), cbMenitPengingat);
        barisPengingat.setAlignment(Pos.CENTER_LEFT);

        CheckBox cekMulaiAwalPekan = new CheckBox("Izinkan centang hari sebelumnya di pekan ini (mulai Senin)"); // membuat kotak centang opsi awal pekan
        cekMulaiAwalPekan.setSelected(true);
        cekMulaiAwalPekan.setStyle("-fx-font-size: 12px; -fx-text-fill: #475569;");
        cekMulaiAwalPekan.setVisible(!modeEdit);
        cekMulaiAwalPekan.setManaged(!modeEdit);

        Runnable perbaruiDetailFrekuensi = () -> {
            areaDetailFrekuensi.getChildren().clear();
            if (optSetiapHari.isSelected()) {
                Label info = new Label("Berlaku wajib setiap hari (Senin – Minggu).");
                info.getStyleClass().add("label-redup");
                areaDetailFrekuensi.getChildren().add(info);
            } else if (optHariTertentu.isSelected()) {
                Label info = new Label("Pilih hari wajib pelaksanaan:");
                info.getStyleClass().add("label-redup");
                areaDetailFrekuensi.getChildren().addAll(info, barisPilihHari);
            } else {
                Label info = new Label("Bebas dilakukan hari apa saja selama memenuhi target:");
                info.getStyleClass().add("label-redup");
                areaDetailFrekuensi.getChildren().addAll(info, barisTarget);
            }
            dialog.sizeToScene(); // menyesuaikan ulang tinggi jendela dialog mengikuti perubahan konten
        };

        optSetiapHari.setOnAction(e -> perbaruiDetailFrekuensi.run());
        optHariTertentu.setOnAction(e -> perbaruiDetailFrekuensi.run());
        optTargetMingguan.setOnAction(e -> perbaruiDetailFrekuensi.run());

        if (!modeEdit || frekuensiLama instanceof SetiapHari) {
            optSetiapHari.setSelected(true);
        } else if (frekuensiLama instanceof HariTertentu) {
            optHariTertentu.setSelected(true);
        } else {
            optTargetMingguan.setSelected(true);
        }
        perbaruiDetailFrekuensi.run();

        Label lblError = new Label();
        lblError.setStyle("-fx-text-fill: #DC2626; -fx-font-size: 13px;");
        lblError.setVisible(false);
        lblError.setManaged(false);

        HBox barisTombol = new HBox(10);
        barisTombol.setAlignment(Pos.CENTER_RIGHT);

        if (modeEdit) {
            Button btnHentikan = new Button("Hentikan");
            btnHentikan.getStyleClass().add("tombol-bahaya");
            btnHentikan.setOnAction(e -> {
                pengingatController.hapusUntukAktivitas(editItem.getId()); // hapus pengingat saat kebiasaan dihentikan
                controller.arsipkanKebiasaan(editItem); // menghentikan kebiasaan dan memindahkannya ke arsip
                DataManager.getInstance().simpan();
                muatUlang();
                dialog.close(); // menutup jendela dialog
            });

            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            barisTombol.getChildren().addAll(btnHentikan, spacer);
        }

        Button btnBatal = new Button("Batal");
        btnBatal.getStyleClass().add("tombol-sekunder");
        btnBatal.setOnAction(e -> dialog.close());

        Button btnSimpan = new Button("Simpan");
        btnSimpan.getStyleClass().add("tombol-utama");
        btnSimpan.setOnAction(e -> {
            try {
                String namaBaru = tfNama.getText().trim(); // mengambil teks input dan menghapus spasi di awal/akhir
                if (namaBaru.isEmpty()) {
                    throw new IllegalArgumentException("Nama kebiasaan tidak boleh kosong.");
                }

                Frekuensi frekuensiBaru;
                if (optSetiapHari.isSelected()) {
                    frekuensiBaru = new SetiapHari();
                } else if (optHariTertentu.isSelected()) {
                    Set<DayOfWeek> hariDipilih = EnumSet.noneOf(DayOfWeek.class); // membuat himpunan kosong untuk hari terpilih
                    for (int i = 0; i < 7; i++) {
                        if (pilHari[i].isSelected()) {
                            hariDipilih.add(DayOfWeek.of(i + 1));
                        }
                    }
                    frekuensiBaru = new HariTertentu(hariDipilih);
                } else {
                    frekuensiBaru = new TargetMingguan(spinnerTarget.getValue()); // mengambil nilai angka dari spinner
                }

                LocalTime jamPengingatBaru = cekPengingat.isSelected()
                        ? LocalTime.of(
                        Integer.parseInt(cbJamPengingat.getValue()),
                        Integer.parseInt(cbMenitPengingat.getValue()))
                        : null;

                if (!modeEdit) {
                    LocalDate tanggalMulai = cekMulaiAwalPekan.isSelected() ? seninPekanIni : hariIni;
                    Kebiasaan baru = controller.tambahKebiasaan(namaBaru, frekuensiBaru, tanggalMulai); // menyimpan kebiasaan baru lewat controller
                    if (jamPengingatBaru != null) {
                        pengingatController.untukKebiasaan(baru, jamPengingatBaru); // membuat pengingat harian kebiasaan
                    }
                } else {
                    controller.ubahKebiasaan(editItem, namaBaru, frekuensiBaru, hariIni); // memperbarui nama dan frekuensi kebiasaan
                    pengingatController.hapusUntukAktivitas(editItem.getId()); // perbarui aturan pengingat kebiasaan
                    if (jamPengingatBaru != null) {
                        pengingatController.untukKebiasaan(editItem, jamPengingatBaru);
                    }
                }

                DataManager.getInstance().simpan();
                muatUlang();
                dialog.close();
            } catch (IllegalArgumentException ex) {
                lblError.setText(ex.getMessage());
                lblError.setVisible(true);
                lblError.setManaged(true);
                dialog.sizeToScene();
            }
        });

        barisTombol.getChildren().addAll(btnBatal, btnSimpan);

        wadahForm.getChildren().addAll(
                judulDialog,
                grupNama,
                grupTipe,
                areaDetailFrekuensi,
                barisPengingat,
                cekMulaiAwalPekan,
                lblError,
                barisTombol
        );

        Scene sceneDialog = new Scene(wadahForm); // membuat kanvas tampilan (Scene) untuk jendela dialog
        URL cssUrl = getClass().getResource("/cakrana.css");
        if (cssUrl != null) {
            sceneDialog.getStylesheets().add(cssUrl.toExternalForm()); // menghubungkan berkas CSS ke jendela dialog
        }

        dialog.setScene(sceneDialog); // memasang Scene ke dalam jendela dialog
        dialog.setResizable(false); // mencegah ukuran jendela dialog diubah pengguna
        dialog.sizeToScene();
        dialog.showAndWait(); // menampilkan dialog dan menunggu hingga ditutup
    }

    private LocalTime cariJamPengingat(String kebiasaanId) {
        if (kebiasaanId == null) return null;
        for (Pengingat p : PengingatService.getInstance().getDaftar()) {
            if (kebiasaanId.equals(p.getAktivitasId()) && p.getJamKebiasaan() != null) {
                return p.getJamKebiasaan();
            }
        }
        return null;
    }

    private HBox buatBarisHeaderHari(LocalDate hariIni, LocalDate seninPekan) {
        HBox baris = new HBox(10);
        baris.setAlignment(Pos.CENTER_LEFT);
        baris.setPadding(new Insets(0, 0, 10, 0));

        Label kolomNama = new Label("Kebiasaan");
        kolomNama.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1E293B;");
        kolomNama.setPrefWidth(180);
        kolomNama.setMinWidth(180);

        Label kolomFrekuensi = new Label("Frekuensi");
        kolomFrekuensi.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1E293B;");
        kolomFrekuensi.setPrefWidth(130);
        kolomFrekuensi.setMinWidth(130);
        kolomFrekuensi.setAlignment(Pos.CENTER);

        Region pendorong = new Region();
        HBox.setHgrow(pendorong, Priority.ALWAYS);

        baris.getChildren().addAll(kolomNama, kolomFrekuensi, pendorong);

        for (int i = 0; i < 7; i++) {
            LocalDate tanggalKolom = seninPekan.plusDays(i);
            boolean adalahHariIni = tanggalKolom.equals(hariIni);

            Label lblHari = new Label(NAMA_HARI[i]);
            lblHari.setStyle(adalahHariIni
                    ? "-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #17AF5C;"
                    : "-fx-font-size: 12px; -fx-text-fill: #64748B;");

            Label lblTanggal = new Label(String.valueOf(tanggalKolom.getDayOfMonth()));
            lblTanggal.setStyle(adalahHariIni
                    ? "-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #17AF5C;"
                    : "-fx-font-size: 11px; -fx-text-fill: #94A3B8;");

            VBox kolomTanggal = new VBox(1, lblHari, lblTanggal);
            kolomTanggal.setPrefWidth(36);
            kolomTanggal.setMinWidth(36);
            kolomTanggal.setAlignment(Pos.CENTER);
            baris.getChildren().add(kolomTanggal);
        }

        Label kolomPekan = new Label("Pekan");
        kolomPekan.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1E293B;");
        kolomPekan.setPrefWidth(65);
        kolomPekan.setMinWidth(65);
        kolomPekan.setAlignment(Pos.CENTER_RIGHT);
        baris.getChildren().add(kolomPekan);

        return baris;
    }

    private HBox buatBarisKebiasaan(Kebiasaan item, LocalDate hariIni, LocalDate seninPekanIni, LocalDate seninPekan) {
        HBox baris = new HBox(10);
        baris.setAlignment(Pos.CENTER_LEFT);
        baris.setPadding(new Insets(10, 0, 10, 0));
        baris.setStyle("-fx-border-color: #E2E8F0; -fx-border-width: 1 0 0 0;");

        VBox wadahNama = new VBox(2);
        wadahNama.setPrefWidth(180);
        wadahNama.setMinWidth(180);
        wadahNama.setStyle("-fx-cursor: hand;");
        wadahNama.setOnMouseClicked(e -> bukaFormKebiasaan(item)); // membuka form ubah saat nama kebiasaan diklik

        Label lblNama = new Label(item.getNama());
        lblNama.setStyle("-fx-font-size: 14px; -fx-text-fill: #1E293B;");
        wadahNama.getChildren().add(lblNama);

        LocalTime jamPengingat = cariJamPengingat(item.getId());
        if (jamPengingat != null) {
            Label lblJam = new Label("Pengingat " + jamPengingat.format(FORMAT_JAM));
            lblJam.setStyle("-fx-font-size: 11px; -fx-text-fill: #15803D;");
            wadahNama.getChildren().add(lblJam);
        }

        Label pilFrekuensi = new Label(formatLabelFrekuensi(item.getFrekuensiAktif(hariIni)));
        pilFrekuensi.getStyleClass().add("badge-frekuensi");

        StackPane wadahPil = new StackPane(pilFrekuensi); // membuat wadah penumpuk yang menengahkan elemen di dalamnya
        wadahPil.setPrefWidth(130);
        wadahPil.setMinWidth(130);
        wadahPil.setAlignment(Pos.CENTER);

        Region pendorong = new Region();
        HBox.setHgrow(pendorong, Priority.ALWAYS);

        baris.getChildren().addAll(wadahNama, wadahPil, pendorong);

        for (int i = 0; i < 7; i++) {
            LocalDate tanggalKolom = seninPekan.plusDays(i);
            Frekuensi frekuensiHari = item.getFrekuensiPada(tanggalKolom);
            if (frekuensiHari == null && !tanggalKolom.isAfter(hariIni)) {
                frekuensiHari = item.getFrekuensiAktif(hariIni);
            }
            Node isiKolomHari;

            if (frekuensiHari == null || !frekuensiHari.bolehDicentangPada(tanggalKolom)) {
                Label tandaStrip = new Label("-");
                tandaStrip.getStyleClass().add("label-redup");
                tandaStrip.setAlignment(Pos.CENTER);
                isiKolomHari = tandaStrip;
            } else {
                CheckBox cek = new CheckBox();
                cek.setSelected(item.isSelesaiPada(tanggalKolom));
                cek.setDisable(tanggalKolom.isAfter(hariIni));
                cek.setOnAction(e -> {
                    controller.toggleCentang(item, tanggalKolom, hariIni);
                    DataManager.getInstance().simpan();
                    muatUlang();
                });
                isiKolomHari = cek;
            }

            StackPane selHari = new StackPane(isiKolomHari);
            selHari.setPrefWidth(36);
            selHari.setMinWidth(36);
            selHari.setAlignment(Pos.CENTER);
            baris.getChildren().add(selHari);
        }

        LocalDate acuanPekan = seninPekan.equals(seninPekanIni) ? hariIni : seninPekan.plusDays(6);
        String infoPekan = controller.getTeksCapaianMingguan(item, acuanPekan); // mengambil teks capaian pekan pada pekan yang dilihat
        Label lblPekan = new Label(infoPekan);
        lblPekan.setPrefWidth(65);
        lblPekan.setMinWidth(65);
        lblPekan.setAlignment(Pos.CENTER_RIGHT);
        if (infoPekan.equals("-")) {
            lblPekan.getStyleClass().add("label-redup");
        } else {
            lblPekan.getStyleClass().add("teks-pekan-aktif");
        }
        baris.getChildren().add(lblPekan);

        return baris;
    }

    private String formatLabelFrekuensi(Frekuensi frekuensi) {
        if (frekuensi instanceof HariTertentu ht) {
            List<String> singkatanHari = new ArrayList<>();
            for (DayOfWeek hari : ht.getHariTerjadwal()) {
                singkatanHari.add(NAMA_HARI[hari.getValue() - 1]); // mengubah urutan hari 1..7 menjadi singkatan Sen..Min
            }
            return String.join(", ", singkatanHari); // menggabungkan daftar teks dengan pemisah koma
        }
        return (frekuensi != null) ? frekuensi.deskripsi() : "-";
    }

    private Pane buatGrafikKurva(Double[] dataPersen) {
        Pane kanvasKurva = new Pane() { // membuat kanvas bebas untuk menggambar bentuk grafis
            @Override
            protected void layoutChildren() { // menggambar ulang bentuk setiap kali ukuran kanvas berubah
                super.layoutChildren();
                getChildren().clear();

                double lebar = getWidth(); // mengambil lebar kanvas saat ini
                double tinggi = getHeight(); // mengambil tinggi kanvas saat ini
                if (lebar <= 0 || tinggi <= 0 || dataPersen == null) return;

                double padAtas = 10;
                double padBawah = 6;
                double tinggiArea = tinggi - padAtas - padBawah;
                double lebarKolom = lebar / 7.0;

                Path pathArsiran = new Path(); // membuat objek jalur garis atau bentuk vektor
                pathArsiran.getStyleClass().add("kurva-arsiran");

                Path pathGaris = new Path();
                pathGaris.getStyleClass().add("kurva-garis");

                boolean sedangMenggambar = false;
                int jumlahTitikSegmen = 0;
                double prevX = 0;
                double prevY = 0;

                for (int i = 0; i < dataPersen.length && i < 7; i++) {
                    Double nilai = dataPersen[i];

                    if (nilai == null) {
                        if (sedangMenggambar) {
                            pathArsiran.getElements().add(new LineTo(prevX, tinggi - padBawah)); // menarik garis lurus ke titik tujuan
                            pathArsiran.getElements().add(new ClosePath()); // menutup jalur garis menjadi bidang tertutup
                            if (jumlahTitikSegmen == 1) {
                                Circle titik = new Circle(prevX, prevY, 4); // menggambar bentuk lingkaran kecil penanda titik
                                titik.getStyleClass().add("kurva-titik");
                                getChildren().add(titik);
                            }
                            sedangMenggambar = false;
                            jumlahTitikSegmen = 0;
                        }
                        continue;
                    }

                    double x = (i + 0.5) * lebarKolom;
                    double y = padAtas + (1.0 - (nilai / 100.0)) * tinggiArea;

                    if (!sedangMenggambar) {
                        pathGaris.getElements().add(new MoveTo(x, y)); // memindahkan titik awal pena tanpa menggambar
                        pathArsiran.getElements().add(new MoveTo(x, tinggi - padBawah));
                        pathArsiran.getElements().add(new LineTo(x, y));
                        sedangMenggambar = true;
                        jumlahTitikSegmen = 1;
                    } else {
                        double midX = (prevX + x) / 2.0;
                        pathGaris.getElements().add(new CubicCurveTo(midX, prevY, midX, y, x, y)); // menarik garis lengkung mulus ke titik tujuan
                        pathArsiran.getElements().add(new CubicCurveTo(midX, prevY, midX, y, x, y));
                        jumlahTitikSegmen++;
                    }

                    prevX = x;
                    prevY = y;
                }

                if (sedangMenggambar) {
                    pathArsiran.getElements().add(new LineTo(prevX, tinggi - padBawah));
                    pathArsiran.getElements().add(new ClosePath());
                    if (jumlahTitikSegmen == 1) {
                        Circle titik = new Circle(prevX, prevY, 4);
                        titik.getStyleClass().add("kurva-titik");
                        getChildren().add(titik);
                    }
                }

                getChildren().addAll(pathArsiran, pathGaris);
            }
        };

        kanvasKurva.setMinHeight(110); // mengunci batas tinggi minimum komponen
        VBox.setVgrow(kanvasKurva, Priority.ALWAYS); // membuat elemen melar mengisi sisa ruang vertikal
        return kanvasKurva;
    }

    private VBox buatItemTargetMingguan(
            String nama,
            int tercapai,
            int target,
            int sisaHari,
            int modePekan,
            int[] riwayatEnamPekan,
            int streakPekan
    ) {
        VBox wadahItem = new VBox(10);

        HBox barisJudul = new HBox(8);
        barisJudul.setAlignment(Pos.CENTER_LEFT);

        Label lblNama = new Label(nama);
        lblNama.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1E293B;");

        Region pendorong = new Region();
        HBox.setHgrow(pendorong, Priority.ALWAYS);

        Label lblCapaian = new Label(tercapai + " dari " + target + " kali");
        lblCapaian.getStyleClass().add("label-redup");

        barisJudul.getChildren().addAll(lblNama, pendorong, lblCapaian);

        double rasio = Math.min(1.0, (double) tercapai / target);
        ProgressBar barProgres = new ProgressBar(rasio);
        barProgres.setMaxWidth(Double.MAX_VALUE);
        barProgres.getStyleClass().add("progress-target");

        int kurang = Math.max(0, target - tercapai);
        String teksStatus;
        if (modePekan > 0) {
            teksStatus = "Belum dimulai (pekan mendatang)";
        } else if (modePekan < 0) {
            teksStatus = (kurang == 0)
                    ? "Target pekan ini sudah tercapai!"
                    : "Kurang " + kurang + " kali dari target pada pekan ini";
        } else {
            teksStatus = (kurang == 0)
                    ? "Target pekan ini sudah tercapai!"
                    : "Kurang " + kurang + " kali lagi, sisa " + sisaHari + " hari";
        }
        Label lblStatus = new Label(teksStatus);
        lblStatus.getStyleClass().add("label-redup");

        Label lblJudulRiwayat = new Label("Enam pekan terakhir");
        lblJudulRiwayat.getStyleClass().add("label-redup");
        VBox.setMargin(lblJudulRiwayat, new Insets(4, 0, 0, 0));

        HBox barisKotakPekan = new HBox(6);
        barisKotakPekan.setAlignment(Pos.CENTER_LEFT);
        for (int status : riwayatEnamPekan) {
            Region kotak = new Region();
            kotak.setPrefSize(22, 22);
            kotak.setMinSize(22, 22);
            if (status == 1) {
                kotak.getStyleClass().add("kotak-pekan-terpenuhi");
            } else if (status == 0) {
                kotak.getStyleClass().add("kotak-pekan-gagal");
            } else {
                kotak.getStyleClass().add("kotak-pekan-berjalan");
            }
            barisKotakPekan.getChildren().add(kotak);
        }

        Label lblStreak = new Label("Streak: " + streakPekan + " pekan berturut-turut");
        lblStreak.setMaxWidth(Double.MAX_VALUE);
        lblStreak.setAlignment(Pos.CENTER);
        lblStreak.getStyleClass().add("badge-streak");
        VBox.setMargin(lblStreak, new Insets(4, 0, 0, 0));

        wadahItem.getChildren().addAll(
                barisJudul,
                barProgres,
                lblStatus,
                lblJudulRiwayat,
                barisKotakPekan,
                lblStreak
        );
        return wadahItem;
    }

    private ComboBox<String> buatComboJam(String nilaiAwal) {
        ComboBox<String> cb = new ComboBox<>();
        for (int jam = 0; jam < 24; jam++) {
            cb.getItems().add(String.format("%02d", jam));
        }
        cb.setValue(nilaiAwal);
        cb.setPrefWidth(82);
        cb.setMinWidth(82);
        cb.getStyleClass().add("input-form");
        return cb;
    }

    private ComboBox<String> buatComboMenit(String nilaiAwal) {
        ComboBox<String> cb = new ComboBox<>();
        for (int menit = 0; menit < 60; menit++) {
            cb.getItems().add(String.format("%02d", menit));
        }
        cb.setValue(nilaiAwal);
        cb.setPrefWidth(82);
        cb.setMinWidth(82);
        cb.getStyleClass().add("input-form");
        return cb;
    }
}