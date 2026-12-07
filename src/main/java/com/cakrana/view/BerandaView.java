package com.cakrana.view;

import com.cakrana.controller.AgendaController;
import com.cakrana.controller.KebiasaanController;
import com.cakrana.controller.TabunganController;
import com.cakrana.core.DataManager;
import com.cakrana.core.Pengamat;
import com.cakrana.core.Rupiah;
import com.cakrana.core.Sesi;
import com.cakrana.model.Frekuensi;
import com.cakrana.model.ItemAgenda;
import com.cakrana.model.Jadwal;
import com.cakrana.model.Kebiasaan;
import com.cakrana.model.Tugas;
import com.cakrana.repository.FolderPengguna;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

public class BerandaView extends ScrollPane implements Pengamat {

    private static final Locale LOKAL_ID = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter FORMAT_TANGGAL_HEADER =
            DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", LOKAL_ID);
    private static final DateTimeFormatter FORMAT_HARI_SINGKAT =
            DateTimeFormatter.ofPattern("EEE", LOKAL_ID);
    private static final DateTimeFormatter FORMAT_AGENDA =
            DateTimeFormatter.ofPattern("EEE, dd MMM", LOKAL_ID);
    private static final DateTimeFormatter FORMAT_JAM =
            DateTimeFormatter.ofPattern("HH.mm");

    private final KebiasaanController kebiasaanController;
    private final AgendaController agendaController;

    private final Label lblTanggalHeader;
    private final Label lblNilaiKebiasaan;
    private final Label lblNilaiStreak;
    private final Label lblNilaiAgenda;
    private final Label lblNilaiSaldo;
    private final VBox wadahGrafikMingguan;
    private final VBox daftarAgendaBox;

    public BerandaView() {
        pastikanDataDimuat();
        this.kebiasaanController = new KebiasaanController();
        this.agendaController = new AgendaController();
        DataManager.getInstance().daftarkan(this);

        getStyleClass().add("scroll-transparan");
        setFitToWidth(true);

        VBox areaTengah = new VBox(20);
        areaTengah.setPadding(new Insets(24));

        // --- Baris Header: "Beranda" di kiri, Tanggal Lengkap di ujung kanan ---
        HBox barisHeader = new HBox(12);
        barisHeader.setAlignment(Pos.CENTER_LEFT);

        Label judulHalaman = new Label("Beranda");
        judulHalaman.getStyleClass().add("judul-halaman");

        Region pendorongHeader = new Region();
        HBox.setHgrow(pendorongHeader, Priority.ALWAYS);

        lblTanggalHeader = new Label();
        lblTanggalHeader.setStyle(
                "-fx-font-size: 14px;"
                        + "-fx-font-weight: bold;"
                        + "-fx-text-fill: #334155;"
                        + "-fx-background-color: #FFFFFF;"
                        + "-fx-border-color: #E2E8F0;"
                        + "-fx-border-width: 1;"
                        + "-fx-border-radius: 10;"
                        + "-fx-background-radius: 10;"
                        + "-fx-padding: 7 14;"
        );

        barisHeader.getChildren().addAll(judulHalaman, pendorongHeader, lblTanggalHeader);

        // --- 4 Kartu Ringkasan ---
        HBox barisRingkasan = new HBox(16);

        lblNilaiKebiasaan = new Label("0/0");
        lblNilaiKebiasaan.getStyleClass().add("nilai-ringkasan");
        VBox kartuKebiasaan = buatKartuRingkasan("Kebiasaan", lblNilaiKebiasaan);

        lblNilaiStreak = new Label("0 hari");
        lblNilaiStreak.getStyleClass().add("nilai-ringkasan");
        VBox kartuStreak = buatKartuRingkasan("Streak", lblNilaiStreak);

        lblNilaiAgenda = new Label("0");
        lblNilaiAgenda.getStyleClass().add("nilai-ringkasan");
        VBox kartuAgenda = buatKartuRingkasan("Agenda", lblNilaiAgenda);

        lblNilaiSaldo = new Label("Rp 0");
        lblNilaiSaldo.getStyleClass().add("nilai-ringkasan");
        VBox kartuSaldo = buatKartuRingkasan("Saldo", lblNilaiSaldo);

        barisRingkasan.getChildren().addAll(kartuKebiasaan, kartuStreak, kartuAgenda, kartuSaldo);

        // --- Kartu Kurva Progres 7 Hari Terakhir ---
        VBox kartuKurva = new VBox(12);
        kartuKurva.setPadding(new Insets(20, 22, 18, 22));
        kartuKurva.getStyleClass().add("kartu");

        HBox headerKurva = new HBox(10);
        headerKurva.setAlignment(Pos.CENTER_LEFT);
        Label judulKurva = new Label("Progres 7 hari terakhir");
        judulKurva.getStyleClass().add("judul-kartu");
        Region pendorongKurva = new Region();
        HBox.setHgrow(pendorongKurva, Priority.ALWAYS);
        Label subjudulKurva = new Label("Jumlah kebiasaan tercentang per hari");
        subjudulKurva.getStyleClass().add("label-redup");
        headerKurva.getChildren().addAll(judulKurva, pendorongKurva, subjudulKurva);

        wadahGrafikMingguan = new VBox(6);
        kartuKurva.getChildren().addAll(headerKurva, wadahGrafikMingguan);

        // --- Bagian Agenda Mendatang ---
        Label judulAgenda = new Label("Agenda mendatang");
        judulAgenda.getStyleClass().add("subjudul-halaman");

        daftarAgendaBox = new VBox(10);

        areaTengah.getChildren().addAll(
                barisHeader,
                barisRingkasan,
                kartuKurva,
                judulAgenda,
                daftarAgendaBox
        );
        setContent(areaTengah);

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
        lblTanggalHeader.setText(kapitalAwal(hariIni.format(FORMAT_TANGGAL_HEADER)));

        List<Kebiasaan> daftarAktif = kebiasaanController.getDaftarKebiasaanAktif();

        // Hitung capaian kebiasaan hari ini
        int wajibHariIni = 0;
        int selesaiHariIni = 0;
        for (Kebiasaan k : daftarAktif) {
            Frekuensi f = k.getFrekuensiPada(hariIni);
            if (f == null) f = k.getFrekuensiAktif(hariIni);
            if (f != null && f.bolehDicentangPada(hariIni)) {
                wajibHariIni++;
                if (k.isSelesaiPada(hariIni)) {
                    selesaiHariIni++;
                }
            }
        }
        lblNilaiKebiasaan.setText(selesaiHariIni + "/" + wajibHariIni);

        // Streak tertinggi
        int streakMax = daftarAktif.stream()
                .mapToInt(k -> kebiasaanController.getStreak(k, hariIni))
                .max()
                .orElse(0);
        lblNilaiStreak.setText(streakMax + " hari");

        // Jumlah agenda mendatang
        List<ItemAgenda> mendatang = agendaController.getDaftarMendatang(hariIni);
        lblNilaiAgenda.setText(String.valueOf(mendatang.size()));

        // Saldo tabungan
        FolderPengguna folder = Sesi.getInstance().isAktif()
                ? Sesi.getInstance().getFolder()
                : (DataManager.getInstance().getFolderAktif() != null
                ? DataManager.getInstance().getFolderAktif()
                : new FolderPengguna("default_user"));
        long saldo = TabunganController.untuk(folder).getSaldo();
        lblNilaiSaldo.setText(Rupiah.format(saldo));

        perbaruiKurvaMingguan(hariIni, daftarAktif);
        perbaruiAgendaMendatang(hariIni);
    }

    private void perbaruiKurvaMingguan(LocalDate hariIni, List<Kebiasaan> daftarAktif) {
        wadahGrafikMingguan.getChildren().clear();

        LocalDate[] tujuhHari = new LocalDate[7];
        int[] jumlahTercentang = new int[7];
        int nilaiMaksimal = Math.max(3, daftarAktif.size());

        for (int i = 0; i < 7; i++) {
            LocalDate tgl = hariIni.minusDays(6 - i);
            tujuhHari[i] = tgl;
            int hitung = 0;
            for (Kebiasaan k : daftarAktif) {
                if (k.isSelesaiPada(tgl)) {
                    hitung++;
                }
            }
            jumlahTercentang[i] = hitung;
            if (hitung > nilaiMaksimal) {
                nilaiMaksimal = hitung;
            }
        }

        final int skalaAtas = nilaiMaksimal;
        final double lebarSumbuY = 34.0;
        final double padAtas = 18.0;
        final double padBawah = 10.0;

        Pane kanvasDiagram = new Pane() {
            @Override
            protected void layoutChildren() {
                super.layoutChildren();
                getChildren().clear();

                double lebarTotal = getWidth();
                double tinggiTotal = getHeight();
                if (lebarTotal <= lebarSumbuY + 20 || tinggiTotal <= padAtas + padBawah) return;

                double areaX = lebarSumbuY;
                double lebarPlot = lebarTotal - areaX;
                double tinggiPlot = tinggiTotal - padAtas - padBawah;

                // 1. Gambar garis bantu horizontal & angka tingkatan sumbu Y (0 s.d. skalaAtas)
                for (int tingkat = 0; tingkat <= skalaAtas; tingkat++) {
                    double rasioY = (double) tingkat / skalaAtas;
                    double y = padAtas + (1.0 - rasioY) * tinggiPlot;

                    Line garisBantu = new Line(areaX, y, lebarTotal, y);
                    garisBantu.setStroke(tingkat == 0 ? Color.web("#CBD5E1") : Color.web("#E2E8F0"));
                    garisBantu.setStrokeWidth(1.0);
                    if (tingkat > 0) {
                        garisBantu.getStrokeDashArray().addAll(4.0, 4.0);
                    }

                    Text labelTingkat = new Text(String.valueOf(tingkat));
                    labelTingkat.setFill(Color.web("#64748B"));
                    labelTingkat.setFont(Font.font("System", FontWeight.BOLD, 11));
                    labelTingkat.setX(areaX - 18);
                    labelTingkat.setY(y + 4);

                    getChildren().addAll(garisBantu, labelTingkat);
                }

                // 2. Gambar kurva & arsiran capaian 7 hari
                double lebarKolom = lebarPlot / 7.0;
                Path pathArsiran = new Path();
                pathArsiran.getStyleClass().add("kurva-arsiran");

                Path pathGaris = new Path();
                pathGaris.getStyleClass().add("kurva-garis");

                double[] titikX = new double[7];
                double[] titikY = new double[7];

                for (int i = 0; i < 7; i++) {
                    double x = areaX + (i + 0.5) * lebarKolom;
                    double rasio = (double) jumlahTercentang[i] / skalaAtas;
                    double y = padAtas + (1.0 - rasio) * tinggiPlot;
                    titikX[i] = x;
                    titikY[i] = y;

                    if (i == 0) {
                        pathGaris.getElements().add(new MoveTo(x, y));
                        pathArsiran.getElements().add(new MoveTo(x, padAtas + tinggiPlot));
                        pathArsiran.getElements().add(new LineTo(x, y));
                    } else {
                        double midX = (titikX[i - 1] + x) / 2.0;
                        pathGaris.getElements().add(new CubicCurveTo(midX, titikY[i - 1], midX, y, x, y));
                        pathArsiran.getElements().add(new CubicCurveTo(midX, titikY[i - 1], midX, y, x, y));
                    }
                }

                pathArsiran.getElements().add(new LineTo(titikX[6], padAtas + tinggiPlot));
                pathArsiran.getElements().add(new ClosePath());
                getChildren().addAll(pathArsiran, pathGaris);

                // 3. Gambar titik penanda & angka capaian pada tiap hari
                for (int i = 0; i < 7; i++) {
                    boolean aktif = jumlahTercentang[i] > 0;
                    Circle titik = new Circle(titikX[i], titikY[i], aktif ? 4.5 : 3.5);
                    titik.setFill(aktif ? Color.web("#16A34A") : Color.web("#94A3B8"));
                    titik.setStroke(Color.WHITE);
                    titik.setStrokeWidth(1.5);

                    Text angkaTitik = new Text(String.valueOf(jumlahTercentang[i]));
                    angkaTitik.setFill(aktif ? Color.web("#15803D") : Color.web("#94A3B8"));
                    angkaTitik.setFont(Font.font("System", FontWeight.BOLD, 11));
                    angkaTitik.setX(titikX[i] - 3.5);
                    angkaTitik.setY(titikY[i] - 8);

                    getChildren().addAll(titik, angkaTitik);
                }
            }
        };
        kanvasDiagram.setPrefHeight(185);
        kanvasDiagram.setMinHeight(185);

        // Baris label hari & tanggal di bawah grafik (sejajar kolom plot)
        HBox barisHari = new HBox();
        barisHari.setPadding(new Insets(2, 0, 0, lebarSumbuY));
        barisHari.setAlignment(Pos.CENTER);

        for (LocalDate tgl : tujuhHari) {
            boolean adalahHariIni = tgl.equals(hariIni);
            String namaHari = bersihkanTitikHari(tgl.format(FORMAT_HARI_SINGKAT));

            Label lblHari = new Label(namaHari);
            lblHari.setStyle(adalahHariIni
                    ? "-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #16A34A;"
                    : "-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: #475569;");

            Label lblTgl = new Label(String.valueOf(tgl.getDayOfMonth()));
            lblTgl.setStyle(adalahHariIni
                    ? "-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #16A34A;"
                    : "-fx-font-size: 11px; -fx-text-fill: #94A3B8;");

            VBox kolomHari = new VBox(1, lblHari, lblTgl);
            kolomHari.setAlignment(Pos.CENTER);
            kolomHari.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(kolomHari, Priority.ALWAYS);
            barisHari.getChildren().add(kolomHari);
        }

        wadahGrafikMingguan.getChildren().addAll(kanvasDiagram, barisHari);
    }

    private void perbaruiAgendaMendatang(LocalDate hariIni) {
        daftarAgendaBox.getChildren().clear();

        List<ItemAgenda> terdekat = agendaController.getAgendaTerdekatBeranda(hariIni);
        if (terdekat.isEmpty()) {
            VBox kartuKosong = new VBox();
            kartuKosong.setPadding(new Insets(16, 20, 16, 20));
            kartuKosong.getStyleClass().add("kartu");
            Label lblKosong = new Label("Tidak ada tugas atau jadwal mendatang dalam waktu dekat.");
            lblKosong.getStyleClass().add("label-redup");
            kartuKosong.getChildren().add(lblKosong);
            daftarAgendaBox.getChildren().add(kartuKosong);
            return;
        }

        for (ItemAgenda item : terdekat) {
            HBox baris = new HBox(12);
            baris.setAlignment(Pos.CENTER_LEFT);
            baris.setPadding(new Insets(14, 18, 14, 18));
            baris.getStyleClass().add("kartu");

            if (item instanceof Tugas tugas) {
                CheckBox cek = new CheckBox();
                cek.setSelected(tugas.isSelesai());
                cek.setOnAction(e -> {
                    agendaController.setTugasSelesai(tugas, cek.isSelected());
                    DataManager.getInstance().simpan();
                    muatUlang();
                });
                baris.getChildren().add(cek);
            } else {
                Region titikJadwal = new Region();
                titikJadwal.setPrefSize(10, 10);
                titikJadwal.setMinSize(10, 10);
                titikJadwal.setStyle("-fx-background-color: #2563EB; -fx-background-radius: 5;");
                baris.getChildren().add(titikJadwal);
            }

            Label lblJudul = new Label(item.getNama());
            lblJudul.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #0F172A;");
            baris.getChildren().add(lblJudul);

            if (item instanceof Tugas tugas && tugas.getTanggal().isBefore(hariIni)) {
                Label badgeTerlambat = new Label("Terlambat");
                badgeTerlambat.getStyleClass().add("badge-terlambat");
                baris.getChildren().add(badgeTerlambat);
            }

            Region pendorong = new Region();
            HBox.setHgrow(pendorong, Priority.ALWAYS);

            LocalDate tglTampil = (item instanceof Jadwal j) ? j.getTanggalTerdekat(hariIni) : item.getTanggal();
            String teksWaktu = kapitalAwal(bersihkanTitikHari(tglTampil.format(FORMAT_AGENDA)))
                    + (item.isSeharian() ? " · Seharian" : " · " + item.getJam().format(FORMAT_JAM));

            Label lblWaktu = new Label(teksWaktu);
            lblWaktu.getStyleClass().add("label-redup");

            baris.getChildren().addAll(pendorong, lblWaktu);
            daftarAgendaBox.getChildren().add(baris);
        }
    }

    private VBox buatKartuRingkasan(String judul, Label nilai) {
        VBox kartu = new VBox(8);
        kartu.setPadding(new Insets(18, 20, 18, 20));
        kartu.getStyleClass().add("kartu");
        HBox.setHgrow(kartu, Priority.ALWAYS);

        Label lblJudul = new Label(judul);
        lblJudul.getStyleClass().add("label-redup");

        kartu.getChildren().addAll(lblJudul, nilai);
        return kartu;
    }

    private String kapitalAwal(String teks) {
        if (teks == null || teks.isEmpty()) return "";
        return teks.substring(0, 1).toUpperCase(LOKAL_ID) + teks.substring(1);
    }

    private String bersihkanTitikHari(String teks) {
        return teks == null ? "" : teks.replace(".", "");
    }
}