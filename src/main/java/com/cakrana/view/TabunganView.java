package com.cakrana.view;

import com.cakrana.controller.TabunganController;
import com.cakrana.core.DataManager;
import com.cakrana.core.Pengamat;
import com.cakrana.core.Rupiah;
import com.cakrana.core.Sesi;
import com.cakrana.exception.DataTidakValidException;
import com.cakrana.exception.SaldoTidakCukupException;
import com.cakrana.model.JenisTransaksi;
import com.cakrana.model.Transaksi;
import com.cakrana.model.Wishlist;
import com.cakrana.repository.FolderPengguna;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

public class TabunganView extends ScrollPane implements Pengamat {

    private static final Locale LOKAL_ID = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter FORMAT_TGL = DateTimeFormatter.ofPattern("dd MMM yyyy", LOKAL_ID);

    private TabunganController controller;
    private final Set<Integer> wishlistTerbuka = new HashSet<>();
    private String tabAktif = "Wishlist";

    private final Label lblSaldo;
    private final Label lblTersedia;
    private final Label lblTeralokasi;
    private final VBox kartuUtamaBawah;

    public TabunganView() {
        inisialisasiController();
        DataManager.getInstance().daftarkan(this); // mendaftarkan halaman agar ikut diperbarui saat data berubah

        getStyleClass().add("scroll-transparan"); // menambahkan kelas gaya dari file CSS
        setFitToWidth(true); // menyesuaikan lebar isi agar mengikuti lebar layar

        VBox areaTengah = new VBox(20); // membuat wadah vertikal dengan jarak antar elemen 20px
        areaTengah.setPadding(new Insets(24)); // mengatur jarak batas dalam (padding) wadah

        Label judulHalaman = new Label("Tabungan"); // membuat komponen teks label
        judulHalaman.getStyleClass().add("judul-halaman");

        // --- Tiga kartu ringkasan saldo ---
        HBox barisRingkasan = new HBox(16); // membuat wadah mendatar dengan jarak antar elemen 16px

        VBox kartuSaldo = new VBox(10);
        kartuSaldo.setPadding(new Insets(20));
        kartuSaldo.getStyleClass().add("kartu");
        HBox.setHgrow(kartuSaldo, Priority.ALWAYS); // membuat elemen melar mengisi sisa ruang mendatar

        HBox headerSaldo = new HBox(8);
        headerSaldo.setAlignment(Pos.CENTER_LEFT); // mengatur perataan posisi elemen di dalam wadah
        Label subSaldo = new Label("Saldo");
        subSaldo.getStyleClass().add("label-redup");
        Region pendorongSaldo = new Region(); // membuat ruang kosong pendorong tata letak
        HBox.setHgrow(pendorongSaldo, Priority.ALWAYS);

        Button btnSetorTarik = new Button("Setor / Tarik"); // membuat komponen tombol klik
        btnSetorTarik.getStyleClass().add("tombol-kecil-hijau");
        btnSetorTarik.setOnAction(e -> bukaDialogSetorTarik()); // membuka dialog setor atau tarik dana
        headerSaldo.getChildren().addAll(subSaldo, pendorongSaldo, btnSetorTarik); // memasukkan beberapa elemen sekaligus ke dalam wadah

        lblSaldo = new Label("Rp 0");
        lblSaldo.getStyleClass().add("nilai-ringkasan");
        kartuSaldo.getChildren().addAll(headerSaldo, lblSaldo);

        VBox kartuTersedia = new VBox(10);
        kartuTersedia.setPadding(new Insets(20));
        kartuTersedia.getStyleClass().add("kartu");
        HBox.setHgrow(kartuTersedia, Priority.ALWAYS);
        Label subTersedia = new Label("Tersedia");
        subTersedia.getStyleClass().add("label-redup");
        lblTersedia = new Label("Rp 0");
        lblTersedia.getStyleClass().add("nilai-ringkasan");
        kartuTersedia.getChildren().addAll(subTersedia, lblTersedia);

        VBox kartuTeralokasi = new VBox(10);
        kartuTeralokasi.setPadding(new Insets(20));
        kartuTeralokasi.getStyleClass().add("kartu");
        HBox.setHgrow(kartuTeralokasi, Priority.ALWAYS);
        Label subTeralokasi = new Label("Teralokasi");
        subTeralokasi.getStyleClass().add("label-redup");
        lblTeralokasi = new Label("Rp 0");
        lblTeralokasi.getStyleClass().add("nilai-ringkasan");
        kartuTeralokasi.getChildren().addAll(subTeralokasi, lblTeralokasi);

        barisRingkasan.getChildren().addAll(kartuSaldo, kartuTersedia, kartuTeralokasi);

        kartuUtamaBawah = new VBox(14);
        kartuUtamaBawah.setPadding(new Insets(20));
        kartuUtamaBawah.getStyleClass().add("kartu");

        areaTengah.getChildren().addAll(judulHalaman, barisRingkasan, kartuUtamaBawah);
        setContent(areaTengah); // memasang wadah utama ke dalam area gulir ScrollPane

        muatUlang();
    }

    private void inisialisasiController() {
        FolderPengguna folder = Sesi.getInstance().isAktif()
                ? Sesi.getInstance().getFolder()
                : (DataManager.getInstance().getFolderAktif() != null
                ? DataManager.getInstance().getFolderAktif()
                : new FolderPengguna("default_user"));
        folder.buat();
        this.controller = TabunganController.untuk(folder); // membuat penghubung logika ke TabunganController
    }

    @Override
    public void diperbarui() {
        inisialisasiController();
        muatUlang();
    }

    public void muatUlang() {
        lblSaldo.setText(Rupiah.format(controller.getSaldo())); // menampilkan total saldo tabungan
        lblTersedia.setText(Rupiah.format(controller.getTersedia())); // menampilkan saldo bebas yang belum dialokasikan
        lblTeralokasi.setText(Rupiah.format(controller.getTeralokasi())); // menampilkan total dana yang dialokasikan di kotak wishlist
        perbaruiKartuBawah();
    }

    private void perbaruiKartuBawah() {
        kartuUtamaBawah.getChildren().clear(); // menghapus seluruh isi elemen di dalam wadah

        List<Wishlist> daftarWishlist = controller.getWishlist();
        List<Wishlist> daftarTercapai = controller.getTercapai();
        List<Transaksi> daftarRiwayat = controller.getRiwayat();

        ToggleGroup grupTab = new ToggleGroup(); // membuat grup agar hanya satu tab yang aktif
        ToggleButton tabWishlist = new ToggleButton("Wishlist (" + daftarWishlist.size() + ")"); // membuat tombol pilihan tab
        ToggleButton tabTercapai = new ToggleButton("Tercapai (" + daftarTercapai.size() + ")");
        ToggleButton tabRiwayat = new ToggleButton("Riwayat (" + daftarRiwayat.size() + ")");

        tabWishlist.getStyleClass().add("tab-tabungan");
        tabTercapai.getStyleClass().add("tab-tabungan");
        tabRiwayat.getStyleClass().add("tab-tabungan");

        tabWishlist.setToggleGroup(grupTab);
        tabTercapai.setToggleGroup(grupTab);
        tabRiwayat.setToggleGroup(grupTab);

        if ("Wishlist".equals(tabAktif)) tabWishlist.setSelected(true);
        else if ("Tercapai".equals(tabAktif)) tabTercapai.setSelected(true);
        else tabRiwayat.setSelected(true);

        tabWishlist.setOnAction(e -> {
            tabAktif = "Wishlist";
            perbaruiKartuBawah();
        });
        tabTercapai.setOnAction(e -> {
            tabAktif = "Tercapai";
            perbaruiKartuBawah();
        });
        tabRiwayat.setOnAction(e -> {
            tabAktif = "Riwayat";
            perbaruiKartuBawah();
        });

        HBox barisTab = new HBox(8, tabWishlist, tabTercapai, tabRiwayat);
        kartuUtamaBawah.getChildren().add(barisTab); // menambahkan satu elemen ke dalam wadah

        if ("Wishlist".equals(tabAktif)) {
            if (daftarWishlist.isEmpty()) {
                Label kosong = new Label("Belum ada wishlist aktif. Tambahkan target barang impianmu di bawah.");
                kosong.getStyleClass().add("label-redup");
                kartuUtamaBawah.getChildren().add(kosong);
            } else {
                for (Wishlist w : daftarWishlist) {
                    kartuUtamaBawah.getChildren().add(buatKartuWishlistAktif(w));
                }
            }

            Button btnTambahWishlist = new Button("+ Tambah wishlist");
            btnTambahWishlist.getStyleClass().add("tombol-tambah-dashed");
            btnTambahWishlist.setMaxWidth(Double.MAX_VALUE); // mengizinkan lebar elemen meluas hingga batas maksimal
            btnTambahWishlist.setOnAction(e -> bukaDialogFormWishlist(null));
            kartuUtamaBawah.getChildren().add(btnTambahWishlist);

        } else if ("Tercapai".equals(tabAktif)) {
            if (daftarTercapai.isEmpty()) {
                Label kosong = new Label("Belum ada barang wishlist yang dibeli.");
                kosong.getStyleClass().add("label-redup");
                kartuUtamaBawah.getChildren().add(kosong);
            } else {
                for (Wishlist w : daftarTercapai) {
                    kartuUtamaBawah.getChildren().add(buatKartuWishlistTercapai(w));
                }
            }

        } else {
            if (daftarRiwayat.isEmpty()) {
                Label kosong = new Label("Belum ada riwayat transaksi tabungan.");
                kosong.getStyleClass().add("label-redup");
                kartuUtamaBawah.getChildren().add(kosong);
            } else {
                for (Transaksi t : daftarRiwayat) {
                    kartuUtamaBawah.getChildren().add(buatBarisRiwayat(t));
                }
            }
        }
    }

    private VBox buatKartuWishlistAktif(Wishlist w) {
        VBox kartuItem = new VBox(12);
        kartuItem.getStyleClass().add("kartu-wishlist");

        boolean terbuka = wishlistTerbuka.contains(w.getId());
        int totalKotak = w.jumlahKotak();
        int tercentang = w.jumlahKotakTercentang();
        int persen = (int) Math.min(100, Math.round((w.teralokasi() * 100.0) / w.getHarga()));

        HBox barisAtas = new HBox(10);
        barisAtas.setAlignment(Pos.CENTER_LEFT);

        VBox infoNamaHarga = new VBox(2);
        Label lblNama = new Label(w.getNama());
        lblNama.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #1E293B;"); // mengatur gaya visual langsung
        Label lblHarga = new Label(Rupiah.format(w.getHarga()) + " · Teralokasi " + Rupiah.format(w.teralokasi()));
        lblHarga.getStyleClass().add("label-redup");
        infoNamaHarga.getChildren().addAll(lblNama, lblHarga);

        Region pendorong = new Region();
        HBox.setHgrow(pendorong, Priority.ALWAYS);

        Label badgePersen = new Label(persen + "%");
        badgePersen.getStyleClass().add("badge-persen");

        Button btnBeli = new Button("Beli");
        btnBeli.getStyleClass().add("tombol-kecil-hijau");
        btnBeli.setOnAction(e -> bukaDialogBeliWishlist(w)); // membuka pilihan beli dari tabungan atau uang luar

        Button btnUbah = new Button("Ubah");
        btnUbah.getStyleClass().add("tombol-baris-sekunder");
        btnUbah.setOnAction(e -> bukaDialogFormWishlist(w));

        Button btnHapus = new Button("Hapus");
        btnHapus.getStyleClass().add("tombol-baris-hapus");
        btnHapus.setOnAction(e -> konfirmasiHapusWishlist(w));

        Button btnToggleKotak = new Button(terbuka ? "▲" : "▼");
        btnToggleKotak.setStyle("-fx-background-color: transparent; -fx-text-fill: #475569; -fx-cursor: hand;");
        btnToggleKotak.setOnAction(e -> {
            if (terbuka) wishlistTerbuka.remove(w.getId());
            else wishlistTerbuka.add(w.getId());
            perbaruiKartuBawah();
        });

        barisAtas.getChildren().addAll(infoNamaHarga, pendorong, badgePersen, btnBeli, btnUbah, btnHapus, btnToggleKotak);
        kartuItem.getChildren().add(barisAtas);

        if (terbuka) {
            long nilaiTerakhir = w.nilaiKotak(totalKotak - 1);
            String infoTerakhir = (nilaiTerakhir != w.getNominalKotak())
                    ? " · kotak terakhir " + Rupiah.format(nilaiTerakhir)
                    : "";
            Label lblInfoKotak = new Label("Kotak: " + tercentang + " dari " + totalKotak + " terisi · "
                    + Rupiah.format(w.getNominalKotak()) + " per kotak" + infoTerakhir);
            lblInfoKotak.getStyleClass().add("label-redup");

            FlowPane gridKotak = new FlowPane(6, 6); // membuat wadah kotak-kotak yang otomatis turun baris jika penuh
            for (int i = 0; i < totalKotak; i++) {
                final int indeksKotak = i;
                CheckBox kotak = new CheckBox(); // membuat kotak centang alokasi tabungan
                kotak.setSelected(w.isKotakTercentang(indeksKotak));
                kotak.setTooltip(new Tooltip("Kotak #" + (indeksKotak + 1) + ": " + Rupiah.format(w.nilaiKotak(indeksKotak))));
                kotak.setOnAction(e -> {
                    try {
                        if (kotak.isSelected()) {
                            controller.centangKotak(w.getId(), indeksKotak); // mengalokasikan saldo tersedia ke kotak ini
                        } else {
                            controller.lepasKotak(w.getId(), indeksKotak); // melepas alokasi kembali ke saldo tersedia
                        }
                        muatUlang();
                    } catch (SaldoTidakCukupException | DataTidakValidException ex) {
                        kotak.setSelected(false);
                        tampilkanPeringatan("Saldo Tidak Cukup", ex.getMessage());
                    }
                });
                gridKotak.getChildren().add(kotak);
            }

            ProgressBar bar = new ProgressBar(Math.min(1.0, (double) w.teralokasi() / w.getHarga())); // membuat batang progres alokasi
            bar.setMaxWidth(Double.MAX_VALUE);
            bar.getStyleClass().add("progress-tabungan");

            kartuItem.getChildren().addAll(lblInfoKotak, gridKotak, bar);
        }

        return kartuItem;
    }

    private HBox buatKartuWishlistTercapai(Wishlist w) {
        HBox kartuItem = new HBox(12);
        kartuItem.getStyleClass().add("kartu-wishlist");
        kartuItem.setAlignment(Pos.CENTER_LEFT);

        VBox info = new VBox(3);
        Label lblNama = new Label(w.getNama());
        lblNama.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #1E293B;");

        String sumber = w.isDariTabungan() ? "Dibeli dari Tabungan" : "Dibeli dari Uang Luar";
        String tgl = (w.getTanggalBeli() != null) ? " · " + w.getTanggalBeli().format(FORMAT_TGL) : "";
        Label lblDetail = new Label(Rupiah.format(w.getHarga()) + " · " + sumber + tgl);
        lblDetail.getStyleClass().add("label-redup");
        info.getChildren().addAll(lblNama, lblDetail);

        Region pendorong = new Region();
        HBox.setHgrow(pendorong, Priority.ALWAYS);

        Label badgeSelesai = new Label("Tercapai");
        badgeSelesai.getStyleClass().add("badge-frekuensi");

        Button btnBatalBeli = new Button("Batal Beli");
        btnBatalBeli.getStyleClass().add("tombol-baris-sekunder");
        btnBatalBeli.setOnAction(e -> {
            controller.batalBeli(w.getId()); // mengembalikan barang ke daftar wishlist
            muatUlang();
        });

        Button btnHapus = new Button("Hapus");
        btnHapus.getStyleClass().add("tombol-baris-hapus");
        btnHapus.setOnAction(e -> konfirmasiHapusWishlist(w));

        kartuItem.getChildren().addAll(info, pendorong, badgeSelesai, btnBatalBeli, btnHapus);
        return kartuItem;
    }

    private HBox buatBarisRiwayat(Transaksi t) {
        HBox baris = new HBox(12);
        baris.setAlignment(Pos.CENTER_LEFT);
        baris.setPadding(new Insets(10, 0, 10, 0));
        baris.setStyle("-fx-border-color: #E2E8F0; -fx-border-width: 1 0 0 0;");

        boolean masuk = t.getJenis().menambahSaldo();
        Label badgeJenis = new Label(formatJenisTransaksi(t.getJenis()));
        badgeJenis.getStyleClass().add(masuk ? "badge-frekuensi" : "badge-terlambat");
        badgeJenis.setMinWidth(85);
        badgeJenis.setAlignment(Pos.CENTER);

        VBox info = new VBox(2);
        String judul = (t.getKeterangan() == null || t.getKeterangan().isBlank())
                ? formatJenisTransaksi(t.getJenis())
                : t.getKeterangan();
        Label lblKet = new Label(judul);
        lblKet.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1E293B;");

        Label lblTgl = new Label(t.getTanggal().format(FORMAT_TGL));
        lblTgl.getStyleClass().add("label-redup");
        info.getChildren().addAll(lblKet, lblTgl);

        Region pendorong = new Region();
        HBox.setHgrow(pendorong, Priority.ALWAYS);

        String tanda = masuk ? "+ " : "- ";
        Label lblNominal = new Label(tanda + Rupiah.format(t.getJumlah()));
        lblNominal.setStyle(masuk
                ? "-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #15803D;"
                : "-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #DC2626;");

        Button btnHapus = new Button("Hapus");
        btnHapus.getStyleClass().add("tombol-baris-hapus");
        btnHapus.setOnAction(e -> {
            Alert konfirmasi = new Alert(Alert.AlertType.CONFIRMATION); // membuat dialog konfirmasi penghapusan transaksi
            konfirmasi.setTitle("Hapus Transaksi");
            konfirmasi.setHeaderText("Hapus riwayat transaksi ini?");
            konfirmasi.setContentText(judul + " (" + Rupiah.format(t.getJumlah()) + ")");
            Optional<ButtonType> hasil = konfirmasi.showAndWait();
            if (hasil.isPresent() && hasil.get() == ButtonType.OK) {
                try {
                    controller.hapusTransaksi(t.getId()); // menghapus transaksi jika saldo tersedia tetap mencukupi
                    muatUlang();
                } catch (SaldoTidakCukupException | DataTidakValidException ex) {
                    tampilkanPeringatan("Tidak Dapat Menghapus Transaksi", ex.getMessage());
                }
            }
        });

        baris.getChildren().addAll(badgeJenis, info, pendorong, lblNominal, btnHapus);
        return baris;
    }

    private void bukaDialogBeliWishlist(Wishlist w) {
        Stage dialog = buatStageModal("Beli Wishlist"); // membuat jendela dialog modal baru

        VBox wadah = new VBox(14);
        wadah.setPadding(new Insets(24));
        wadah.setStyle("-fx-background-color: white;");
        wadah.setPrefWidth(440);

        Label judul = new Label("Selesaikan Pembelian: " + w.getNama());
        judul.getStyleClass().add("judul-kartu");

        long bisaDipakaiTabungan = controller.getTersedia() + w.teralokasi();
        Label infoDana = new Label(
                "Harga barang: " + Rupiah.format(w.getHarga()) + "\n"
                        + "Teralokasi di wishlist ini: " + Rupiah.format(w.teralokasi()) + "\n"
                        + "Saldo tersedia tambahan: " + Rupiah.format(controller.getTersedia()) + "\n"
                        + "Total dana tabungan yang bisa dipakai: " + Rupiah.format(bisaDipakaiTabungan)
        );
        infoDana.getStyleClass().add("label-redup");
        infoDana.setWrapText(true); // mengizinkan teks panjang turun baris otomatis

        ToggleGroup grupSumber = new ToggleGroup();
        RadioButton rbTabungan = new RadioButton("Gunakan uang dari Tabungan"); // membuat pilihan radio sumber dana
        rbTabungan.setStyle("-fx-text-fill: #1E293B; -fx-font-weight: bold;");
        rbTabungan.setToggleGroup(grupSumber);

        RadioButton rbUangLuar = new RadioButton("Gunakan uang dari luar Tabungan (alokasi dilepas)");
        rbUangLuar.setStyle("-fx-text-fill: #1E293B; -fx-font-weight: bold;");
        rbUangLuar.setToggleGroup(grupSumber);

        if (bisaDipakaiTabungan >= w.getHarga()) {
            rbTabungan.setSelected(true);
        } else {
            rbUangLuar.setSelected(true);
        }

        DatePicker dpTanggalBeli = new DatePicker(LocalDate.now());
        dpTanggalBeli.setMaxWidth(Double.MAX_VALUE);
        dpTanggalBeli.getStyleClass().add("input-form");

        Label lblError = new Label();
        lblError.setStyle("-fx-text-fill: #DC2626; -fx-font-size: 12px;");
        lblError.setWrapText(true);
        lblError.setVisible(false);
        lblError.setManaged(false); // mengatur apakah ruang komponen tetap dihitung tata letak

        Button btnBatal = new Button("Batal");
        btnBatal.getStyleClass().add("tombol-sekunder");
        btnBatal.setOnAction(e -> dialog.close()); // menutup jendela dialog

        Button btnKonfirmasi = new Button("Konfirmasi Beli");
        btnKonfirmasi.getStyleClass().add("tombol-utama");
        btnKonfirmasi.setOnAction(e -> {
            try {
                LocalDate tgl = (dpTanggalBeli.getValue() != null) ? dpTanggalBeli.getValue() : LocalDate.now();
                if (rbTabungan.isSelected()) {
                    controller.beliDariTabungan(w.getId(), tgl); // mencatat transaksi BELI dan memotong saldo tabungan
                } else {
                    controller.beliDariUangLain(w.getId(), tgl); // menandai dibeli tanpa memotong saldo tabungan
                }
                muatUlang();
                dialog.close();
            } catch (SaldoTidakCukupException | DataTidakValidException ex) {
                lblError.setText(ex.getMessage());
                lblError.setVisible(true);
                lblError.setManaged(true);
                dialog.sizeToScene(); // menyesuaikan tinggi jendela dialog mengikuti pesan error
            }
        });

        HBox barisTombol = new HBox(10, btnBatal, btnKonfirmasi);
        barisTombol.setAlignment(Pos.CENTER_RIGHT);

        wadah.getChildren().addAll(
                judul,
                infoDana,
                rbTabungan,
                rbUangLuar,
                new Label("Tanggal pembelian:"),
                dpTanggalBeli,
                lblError,
                barisTombol
        );

        tampilkanStageModal(dialog, wadah);
    }

    private void bukaDialogFormWishlist(Wishlist editItem) {
        boolean modeEdit = (editItem != null);
        Stage dialog = buatStageModal(modeEdit ? "Ubah Wishlist" : "Tambah Wishlist");

        VBox wadah = new VBox(14);
        wadah.setPadding(new Insets(24));
        wadah.setStyle("-fx-background-color: white;");
        wadah.setPrefWidth(420);

        Label judul = new Label(modeEdit ? "Ubah Detail Wishlist" : "Tambah Wishlist Baru");
        judul.getStyleClass().add("judul-kartu");

        TextField tfNama = new TextField(modeEdit ? editItem.getNama() : ""); // membuat kotak input teks satu baris
        tfNama.setPromptText("Nama barang impian (misal: Headphone, Laptop)"); // mengatur teks petunjuk input
        tfNama.getStyleClass().add("input-form");

        TextField tfHarga = new TextField(modeEdit ? String.valueOf(editItem.getHarga()) : "");
        tfHarga.setPromptText("Harga barang (angka saja, misal: 350000)");
        tfHarga.getStyleClass().add("input-form");

        TextField tfNominal = new TextField(modeEdit ? String.valueOf(editItem.getNominalKotak()) : "10000");
        tfNominal.setPromptText("Nominal per kotak (misal: 10000)");
        tfNominal.getStyleClass().add("input-form");
        if (modeEdit && editItem.isNominalTerkunci()) {
            tfNominal.setDisable(true); // mengunci nominal kotak jika sudah ada kotak yang dicentang
        }

        Label lblInfoKunci = new Label("Nominal kotak terkunci karena sudah ada kotak yang tercentang.");
        lblInfoKunci.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748B;");
        lblInfoKunci.setVisible(modeEdit && editItem.isNominalTerkunci());
        lblInfoKunci.setManaged(modeEdit && editItem.isNominalTerkunci());

        Label lblError = new Label();
        lblError.setStyle("-fx-text-fill: #DC2626; -fx-font-size: 12px;");
        lblError.setWrapText(true);
        lblError.setVisible(false);
        lblError.setManaged(false);

        Button btnBatal = new Button("Batal");
        btnBatal.getStyleClass().add("tombol-sekunder");
        btnBatal.setOnAction(e -> dialog.close());

        Button btnSimpan = new Button("Simpan");
        btnSimpan.getStyleClass().add("tombol-utama");
        btnSimpan.setOnAction(e -> {
            try {
                String nama = tfNama.getText().trim();
                long harga = parseAngkaPositif(tfHarga.getText(), "Harga barang");
                long nominal = parseAngkaPositif(tfNominal.getText(), "Nominal per kotak");

                String peringatan = controller.getPeringatanKotak(harga, nominal);
                if (peringatan != null) {
                    Alert tanya = new Alert(Alert.AlertType.CONFIRMATION, peringatan + "\nTetap lanjutkan?");
                    Optional<ButtonType> jawab = tanya.showAndWait();
                    if (jawab.isEmpty() || jawab.get() != ButtonType.OK) return;
                }

                if (!modeEdit) {
                    Wishlist baru = controller.tambahWishlist(nama, harga, nominal); // menyimpan wishlist baru ke CSV
                    wishlistTerbuka.add(baru.getId());
                } else {
                    controller.ubahWishlist(editItem.getId(), nama, harga); // memperbarui nama dan harga wishlist
                    if (!editItem.isNominalTerkunci() && nominal != editItem.getNominalKotak()) {
                        controller.ubahNominalKotak(editItem.getId(), nominal);
                    }
                }
                muatUlang();
                dialog.close();
            } catch (RuntimeException ex) {
                lblError.setText(ex.getMessage());
                lblError.setVisible(true);
                lblError.setManaged(true);
                dialog.sizeToScene();
            }
        });

        HBox barisTombol = new HBox(10, btnBatal, btnSimpan);
        barisTombol.setAlignment(Pos.CENTER_RIGHT);

        wadah.getChildren().addAll(
                judul,
                new Label("Nama barang:"), tfNama,
                new Label("Harga target (Rp):"), tfHarga,
                new Label("Nominal tiap kotak (Rp):"), tfNominal,
                lblInfoKunci,
                lblError,
                barisTombol
        );

        tampilkanStageModal(dialog, wadah);
    }

    private void bukaDialogSetorTarik() {
        Stage dialog = buatStageModal("Setor / Tarik Tabungan");

        VBox wadah = new VBox(14);
        wadah.setPadding(new Insets(24));
        wadah.setStyle("-fx-background-color: white;");
        wadah.setPrefWidth(410);

        Label judul = new Label("Catat Transaksi Tabungan");
        judul.getStyleClass().add("judul-kartu");

        ToggleGroup grupJenis = new ToggleGroup();
        ToggleButton btnSetor = new ToggleButton("Setor Uang"); // membuat tombol pilihan jenis transaksi
        ToggleButton btnTarik = new ToggleButton("Tarik Uang");
        btnSetor.getStyleClass().add("tab-tabungan");
        btnTarik.getStyleClass().add("tab-tabungan");
        btnSetor.setToggleGroup(grupJenis);
        btnTarik.setToggleGroup(grupJenis);
        btnSetor.setSelected(true);

        HBox barisJenis = new HBox(8, btnSetor, btnTarik);

        TextField tfJumlah = new TextField();
        tfJumlah.setPromptText("Nominal uang (angka saja, misal: 50000)");
        tfJumlah.getStyleClass().add("input-form");

        TextField tfKeterangan = new TextField();
        tfKeterangan.setPromptText("Keterangan (misal: Uang saku, Beli makan)");
        tfKeterangan.getStyleClass().add("input-form");

        DatePicker dpTanggal = new DatePicker(LocalDate.now());
        dpTanggal.setMaxWidth(Double.MAX_VALUE);
        dpTanggal.getStyleClass().add("input-form");

        Label lblError = new Label();
        lblError.setStyle("-fx-text-fill: #DC2626; -fx-font-size: 12px;");
        lblError.setWrapText(true);
        lblError.setVisible(false);
        lblError.setManaged(false);

        Button btnBatal = new Button("Batal");
        btnBatal.getStyleClass().add("tombol-sekunder");
        btnBatal.setOnAction(e -> dialog.close());

        Button btnSimpan = new Button("Simpan Transaksi");
        btnSimpan.getStyleClass().add("tombol-utama");
        btnSimpan.setOnAction(e -> {
            try {
                long jumlah = parseAngkaPositif(tfJumlah.getText(), "Nominal uang");
                String ket = tfKeterangan.getText().trim();
                LocalDate tgl = (dpTanggal.getValue() != null) ? dpTanggal.getValue() : LocalDate.now();

                if (btnSetor.isSelected()) {
                    controller.setor(tgl, jumlah, ket.isEmpty() ? "Setor tabungan" : ket); // mencatat pemasukan saldo
                } else {
                    controller.tarik(tgl, jumlah, ket.isEmpty() ? "Tarik tabungan" : ket); // mencatat penarikan saldo tersedia
                }
                muatUlang();
                dialog.close();
            } catch (RuntimeException ex) {
                lblError.setText(ex.getMessage());
                lblError.setVisible(true);
                lblError.setManaged(true);
                dialog.sizeToScene();
            }
        });

        HBox barisTombol = new HBox(10, btnBatal, btnSimpan);
        barisTombol.setAlignment(Pos.CENTER_RIGHT);

        wadah.getChildren().addAll(
                judul,
                barisJenis,
                new Label("Nominal (Rp):"), tfJumlah,
                new Label("Keterangan:"), tfKeterangan,
                new Label("Tanggal:"), dpTanggal,
                lblError,
                barisTombol
        );

        tampilkanStageModal(dialog, wadah);
    }

    private void konfirmasiHapusWishlist(Wishlist w) {
        Alert konfirmasi = new Alert(Alert.AlertType.CONFIRMATION);
        konfirmasi.setTitle("Hapus Wishlist");
        konfirmasi.setHeaderText("Hapus \"" + w.getNama() + "\" dari daftar?");
        konfirmasi.setContentText("Alokasi kotak pada item ini akan dilepas kembali ke saldo Tersedia.");

        Optional<ButtonType> hasil = konfirmasi.showAndWait();
        if (hasil.isPresent() && hasil.get() == ButtonType.OK) {
            controller.hapusWishlist(w.getId()); // menghapus wishlist dari daftar dan CSV
            wishlistTerbuka.remove(w.getId());
            muatUlang();
        }
    }

    private long parseAngkaPositif(String teks, String namaKolom) {
        String bersih = (teks == null) ? "" : teks.replaceAll("[^0-9]", "");
        if (bersih.isEmpty()) {
            throw new DataTidakValidException(namaKolom + " wajib diisi dengan angka.");
        }
        long nilai = Long.parseLong(bersih);
        if (nilai <= 0) {
            throw new DataTidakValidException(namaKolom + " harus lebih dari 0.");
        }
        return nilai;
    }

    private String formatJenisTransaksi(JenisTransaksi jenis) {
        return switch (jenis) {
            case SETOR -> "Setor";
            case TARIK -> "Tarik";
            case BELI -> "Beli";
            case BATAL_BELI -> "Batal Beli";
        };
    }

    private Stage buatStageModal(String judul) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL); // mengunci interaksi jendela utama selama dialog terbuka
        if (getScene() != null && getScene().getWindow() != null) {
            dialog.initOwner(getScene().getWindow()); // menetapkan jendela utama sebagai induk dialog
        }
        dialog.setTitle(judul);
        return dialog;
    }

    private void tampilkanStageModal(Stage dialog, VBox konten) {
        Scene scene = new Scene(konten); // membuat kanvas tampilan untuk dialog
        URL cssUrl = getClass().getResource("/cakrana.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm()); // menghubungkan berkas CSS ke dialog
        }
        dialog.setScene(scene);
        dialog.setResizable(false);
        dialog.sizeToScene();
        dialog.showAndWait(); // menampilkan dialog dan menunggu hingga ditutup
    }

    private void tampilkanPeringatan(String judul, String pesan) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(judul);
        alert.setHeaderText(judul);
        alert.setContentText(pesan);
        alert.showAndWait();
    }
}