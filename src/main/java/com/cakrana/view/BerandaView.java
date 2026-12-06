package com.cakrana.view;

import com.cakrana.controller.AgendaController;
import com.cakrana.controller.KebiasaanController;
import com.cakrana.controller.TabunganController;
import com.cakrana.core.DataManager;
import com.cakrana.core.Pengamat;
import com.cakrana.core.Rupiah;
import com.cakrana.core.Sesi;
import com.cakrana.model.ItemAgenda;
import com.cakrana.model.Jadwal;
import com.cakrana.model.Kebiasaan;
import com.cakrana.model.Tugas;
import com.cakrana.repository.FolderPengguna;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class BerandaView extends ScrollPane implements Pengamat {

    private static final Locale LOKAL_ID = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter FORMAT_HARI_INI = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", LOKAL_ID);
    private static final DateTimeFormatter FORMAT_AGENDA = DateTimeFormatter.ofPattern("EEE, dd MMM", LOKAL_ID);
    private static final DateTimeFormatter FORMAT_JAM = DateTimeFormatter.ofPattern("HH.mm");
    private static final String[] NAMA_HARI_PENDEK = {"Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"};

    private final KebiasaanController kebiasaanController;
    private final AgendaController agendaController;

    private final Label lblTanggalHeader;
    private final Label lblNilaiKebiasaan;
    private final Label lblNilaiStreak;
    private final Label lblNilaiAgenda;
    private final Label lblNilaiSaldo;
    private final Pane kanvasKurva;
    private final VBox wadahAgendaMendatang;

    public BerandaView() {
        pastikanDataDimuat();
        this.kebiasaanController = new KebiasaanController(); // penghubung logika kebiasaan & statistik 7 hari
        this.agendaController = new AgendaController(); // penghubung logika agenda
        DataManager.getInstance().daftarkan(this);

        getStyleClass().add("scroll-transparan");
        setFitToWidth(true);

        VBox areaTengah = new VBox(18);
        areaTengah.setPadding(new Insets(24));

        // --- Header halaman sesuai rancangan ---
        VBox headerHalaman = new VBox(2);
        Label judulHalaman = new Label("Beranda");
        judulHalaman.getStyleClass().add("judul-halaman");

        lblTanggalHeader = new Label();
        lblTanggalHeader.setStyle("-fx-font-size: 14px; -fx-text-fill: rgba(255, 255, 255, 0.92);");
        headerHalaman.getChildren().addAll(judulHalaman, lblTanggalHeader);

        // --- 4 Kartu Ringkasan Atas (Kebiasaan, Streak, Agenda, Saldo) ---
        HBox barisRingkasan = new HBox(14);

        lblNilaiKebiasaan = new Label("0/0");
        lblNilaiKebiasaan.getStyleClass().add("nilai-ringkasan");
        VBox kartuKebiasaan = buatKartuStat("Kebiasaan", lblNilaiKebiasaan);

        lblNilaiStreak = new Label("0 hari");
        lblNilaiStreak.getStyleClass().add("nilai-ringkasan");
        VBox kartuStreak = buatKartuStat("Streak", lblNilaiStreak);

        lblNilaiAgenda = new Label("0");
        lblNilaiAgenda.getStyleClass().add("nilai-ringkasan");
        VBox kartuAgenda = buatKartuStat("Agenda", lblNilaiAgenda);

        lblNilaiSaldo = new Label("Rp 0");
        lblNilaiSaldo.getStyleClass().add("nilai-ringkasan");
        VBox kartuSaldo = buatKartuStat("Saldo", lblNilaiSaldo);

        barisRingkasan.getChildren().addAll(kartuKebiasaan, kartuStreak, kartuAgenda, kartuSaldo);

        // --- Kartu Grafik Progres 7 Hari Terakhir ---
        VBox kartuKurva = new VBox(10);
        kartuKurva.setPadding(new Insets(20));
        kartuKurva.getStyleClass().add("kartu");

        Label judulKurva = new Label("Progres 7 hari terakhir");
        judulKurva.getStyleClass().add("judul-kartu");

        kanvasKurva = new Pane() {
            @Override
            protected void layoutChildren() {
                super.layoutChildren();
                gambarKurva7Hari();
            }
        };
        kanvasKurva.setPrefHeight(165);
        kanvasKurva.setMinHeight(165);

        kartuKurva.getChildren().addAll(judulKurva, kanvasKurva);

        // --- Bagian Agenda Mendatang di Bawah ---
        VBox bagianAgenda = new VBox(10);
        Label judulAgenda = new Label("Agenda mendatang");
        judulAgenda.getStyleClass().add("subjudul-halaman");

        wadahAgendaMendatang = new VBox(10);
        bagianAgenda.getChildren().addAll(judulAgenda, wadahAgendaMendatang);

        areaTengah.getChildren().addAll(headerHalaman, barisRingkasan, kartuKurva, bagianAgenda);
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
        LocalDateTime sekarang = LocalDateTime.now();

        String teksTanggal = hariIni.format(FORMAT_HARI_INI);
        teksTanggal = teksTanggal.substring(0, 1).toUpperCase() + teksTanggal.substring(1);
        lblTanggalHeader.setText(teksTanggal);

        // 1. Kartu Kebiasaan
        List<Kebiasaan> kebiasaanHariIni = kebiasaanController.getKebiasaanHariIni(hariIni);
        long selesai = kebiasaanHariIni.stream().filter(k -> k.isSelesaiPada(hariIni)).count();
        lblNilaiKebiasaan.setText(selesai + "/" + kebiasaanHariIni.size());

        // 2. Kartu Streak (streak aktif tertinggi dari kebiasaan yang berjalan)
        int streakTertinggi = kebiasaanController.getDaftarKebiasaanAktif().stream()
                .mapToInt(k -> kebiasaanController.getStreak(k, hariIni))
                .max()
                .orElse(0);
        lblNilaiStreak.setText(streakTertinggi + " hari");

        // 3. Kartu Agenda
        List<ItemAgenda> semuaMendatang = agendaController.getDaftarMendatang(hariIni);
        lblNilaiAgenda.setText(String.valueOf(semuaMendatang.size()));

        // 4. Kartu Saldo
        FolderPengguna folder = DataManager.getInstance().getFolderAktif();
        if (folder != null) {
            long saldo = TabunganController.untuk(folder).getSaldo();
            lblNilaiSaldo.setText(Rupiah.format(saldo));
        }

        gambarKurva7Hari();
        perbaruiDaftarAgenda(hariIni, sekarang);
    }

    private void gambarKurva7Hari() {
        kanvasKurva.getChildren().clear();

        double lebar = kanvasKurva.getWidth();
        double tinggi = kanvasKurva.getHeight();
        if (lebar <= 40 || tinggi <= 40) return;

        LocalDate hariIni = LocalDate.now();
        Map<LocalDate, OptionalDouble> dataKurva = kebiasaanController.getKurva7Hari(hariIni);

        double padKiri = 24;
        double padKanan = 24;
        double padAtas = 14;
        double tinggiLabelHari = 26;
        double yDasar = tinggi - tinggiLabelHari;
        double tinggiAreaKurva = yDasar - padAtas;
        double jarakX = (lebar - padKiri - padKanan) / 6.0;

        List<double[]> titikValid = new ArrayList<>();

        for (int i = 0; i < 7; i++) {
            LocalDate tgl = hariIni.minusDays(6 - i);
            double x = padKiri + (i * jarakX);

            // Label nama hari di bagian bawah grafik (Sab, Min, Sen, ...)
            String singkatanHari = NAMA_HARI_PENDEK[tgl.getDayOfWeek().getValue() - 1];
            Label lblHari = new Label(singkatanHari);
            lblHari.getStyleClass().add("label-redup");
            lblHari.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748B;");
            lblHari.setPrefWidth(40);
            lblHari.setAlignment(Pos.CENTER);
            lblHari.setLayoutX(x - 20);
            lblHari.setLayoutY(yDasar + 6);
            kanvasKurva.getChildren().add(lblHari);

            OptionalDouble opt = dataKurva.getOrDefault(tgl, OptionalDouble.empty());
            if (opt.isPresent()) {
                double mentah = opt.getAsDouble();
                double rasio = (mentah > 1.0) ? (mentah / 100.0) : mentah;
                rasio = Math.max(0.0, Math.min(1.0, rasio));
                double y = yDasar - (rasio * tinggiAreaKurva);
                titikValid.add(new double[]{x, y});
            }
        }

        if (titikValid.isEmpty()) {
            // Garis dasar datar bila belum ada catatan kebiasaan sama sekali dalam 7 hari terakhir
            Line garisKosong = new Line(padKiri, yDasar - 2, lebar - padKanan, yDasar - 2);
            garisKosong.setStroke(Color.web("#CBD5E1"));
            garisKosong.setStrokeWidth(2);
            kanvasKurva.getChildren().add(garisKosong);
            return;
        }

        if (titikValid.size() == 1) {
            double[] p = titikValid.get(0);
            Circle titik = new Circle(p[0], p[1], 5);
            titik.getStyleClass().add("kurva-titik");
            kanvasKurva.getChildren().add(titik);
            return;
        }

        Path pathGaris = new Path();
        pathGaris.getStyleClass().add("kurva-garis");

        Path pathArsiran = new Path();
        pathArsiran.getStyleClass().add("kurva-arsiran");

        double[] awal = titikValid.get(0);
        pathGaris.getElements().add(new MoveTo(awal[0], awal[1]));

        pathArsiran.getElements().add(new MoveTo(awal[0], yDasar));
        pathArsiran.getElements().add(new LineTo(awal[0], awal[1]));

        for (int i = 1; i < titikValid.size(); i++) {
            double[] prev = titikValid.get(i - 1);
            double[] curr = titikValid.get(i);
            double midX = (prev[0] + curr[0]) / 2.0;

            pathGaris.getElements().add(new CubicCurveTo(midX, prev[1], midX, curr[1], curr[0], curr[1]));
            pathArsiran.getElements().add(new CubicCurveTo(midX, prev[1], midX, curr[1], curr[0], curr[1]));
        }

        double[] akhir = titikValid.get(titikValid.size() - 1);
        pathArsiran.getElements().add(new LineTo(akhir[0], yDasar));
        pathArsiran.getElements().add(new ClosePath());

        kanvasKurva.getChildren().addAll(pathArsiran, pathGaris);
    }

    private void perbaruiDaftarAgenda(LocalDate hariIni, LocalDateTime sekarang) {
        wadahAgendaMendatang.getChildren().clear();

        List<ItemAgenda> terdekat = agendaController.getAgendaTerdekatBeranda(hariIni);
        if (terdekat.isEmpty()) {
            HBox kartuKosong = new HBox();
            kartuKosong.setPadding(new Insets(16, 20, 16, 20));
            kartuKosong.getStyleClass().add("kartu");
            Label kosong = new Label("Belum ada tugas atau jadwal mendatang.");
            kosong.getStyleClass().add("label-redup");
            kartuKosong.getChildren().add(kosong);
            wadahAgendaMendatang.getChildren().add(kartuKosong);
            return;
        }

        for (ItemAgenda item : terdekat) {
            HBox barisKartu = new HBox(12);
            barisKartu.setAlignment(Pos.CENTER_LEFT);
            barisKartu.setPadding(new Insets(14, 20, 14, 20));
            barisKartu.getStyleClass().add("kartu");

            Node ikonKiri;
            if (item instanceof Tugas tugas) {
                CheckBox cek = new CheckBox();
                cek.setSelected(tugas.isSelesai());
                cek.setOnAction(e -> {
                    agendaController.setTugasSelesai(tugas, cek.isSelected());
                    DataManager.getInstance().simpan();
                    muatUlang();
                });
                ikonKiri = cek;
            } else {
                Circle titikJadwal = new Circle(7);
                titikJadwal.setFill(Color.TRANSPARENT);
                titikJadwal.setStroke(Color.web("#17AF5C"));
                titikJadwal.setStrokeWidth(2.2);
                ikonKiri = titikJadwal;
            }

            Label lblNama = new Label(item.getNama());
            lblNama.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #1E293B;");

            barisKartu.getChildren().addAll(ikonKiri, lblNama);

            if (item instanceof Tugas t && t.isTerlambat(sekarang)) {
                Label badgeTerlambat = new Label("Terlambat");
                badgeTerlambat.getStyleClass().add("badge-terlambat");
                barisKartu.getChildren().add(badgeTerlambat);
            }

            Region pendorong = new Region();
            HBox.setHgrow(pendorong, Priority.ALWAYS);

            LocalDate tgl = (item instanceof Jadwal j) ? j.getTanggalTerdekat(hariIni) : item.getTanggal();
            String jam = item.isSeharian() ? "seharian" : item.getJam().format(FORMAT_JAM);
            Label lblWaktu = new Label(tgl.format(FORMAT_AGENDA) + " · " + jam);
            lblWaktu.getStyleClass().add("label-redup");

            barisKartu.getChildren().addAll(pendorong, lblWaktu);
            wadahAgendaMendatang.getChildren().add(barisKartu);
        }
    }

    private VBox buatKartuStat(String judul, Label nilai) {
        VBox kartu = new VBox(6);
        kartu.setPadding(new Insets(18, 20, 18, 20));
        kartu.getStyleClass().add("kartu");
        HBox.setHgrow(kartu, Priority.ALWAYS);

        Label lblJudul = new Label(judul);
        lblJudul.getStyleClass().add("label-redup");

        kartu.getChildren().addAll(lblJudul, nilai);
        return kartu;
    }
}