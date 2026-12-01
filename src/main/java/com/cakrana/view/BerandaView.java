package com.cakrana.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class BerandaView extends ScrollPane {

    public BerandaView() {
        getStyleClass().add("scroll-transparan");
        setFitToWidth(true);

        VBox areaTengah = new VBox(20);
        areaTengah.setPadding(new Insets(24));

        Label judulHalaman = new Label("Beranda");
        judulHalaman.getStyleClass().add("judul-halaman");

        // Baris 4 kartu ringkasan
        HBox barisKartu = new HBox(16);
        VBox kartuKebiasaan = buatKartuRingkasan("Kebiasaan", "5/9");
        VBox kartuStreak = buatKartuRingkasan("Streak", "6 hari");
        VBox kartuAgenda = buatKartuRingkasan("Agenda", "4");
        VBox kartuSaldo = buatKartuRingkasan("Saldo", "Rp 1.25jt");
        barisKartu.getChildren().addAll(kartuKebiasaan, kartuStreak, kartuAgenda, kartuSaldo);

        // Kartu Progres
        VBox kartuProgres = new VBox(12);
        kartuProgres.setPrefHeight(220);
        kartuProgres.setMinHeight(Region.USE_PREF_SIZE);
        kartuProgres.setMaxWidth(Double.MAX_VALUE);
        kartuProgres.setPadding(new Insets(20));
        kartuProgres.getStyleClass().add("kartu");

        Label judulProgres = new Label("Progres 7 hari terakhir");
        judulProgres.getStyleClass().add("judul-kartu");
        kartuProgres.getChildren().add(judulProgres);

        // Bagian Agenda Mendatang
        Label subJudulHalaman = new Label("Agenda mendatang");
        subJudulHalaman.getStyleClass().add("subjudul-halaman");

        VBox wadahAgenda = new VBox(12);
        HBox daftarAgenda1 = buatKartuAgenda("Revisi class diagram", "Kam, 12 Nov · 14.00");
        HBox daftarAgenda2 = buatKartuAgenda("Ulang tahun Rina", "Sab, 14 Nov · seharian");
        HBox daftarAgenda3 = buatKartuAgenda("Kumpul laporan PBO", "Sab, 14 Nov · 23.59");
        wadahAgenda.getChildren().addAll(daftarAgenda1, daftarAgenda2, daftarAgenda3);

        areaTengah.getChildren().addAll(judulHalaman, barisKartu, kartuProgres, subJudulHalaman, wadahAgenda);
        setContent(areaTengah);
    }

    private VBox buatKartuRingkasan(String judulKartu, String nilaiKartu) {
        VBox kartu = new VBox(10);
        kartu.setPrefHeight(130);
        kartu.setPrefWidth(180);
        kartu.setMaxWidth(Double.MAX_VALUE);
        kartu.setPadding(new Insets(20));
        kartu.getStyleClass().add("kartu");

        HBox.setHgrow(kartu, Priority.ALWAYS);

        Label lblJudul = new Label(judulKartu);
        lblJudul.getStyleClass().add("label-redup");

        Label lblNilai = new Label(nilaiKartu);
        lblNilai.getStyleClass().add("nilai-ringkasan");

        kartu.getChildren().addAll(lblJudul, lblNilai);
        return kartu;
    }

    private HBox buatKartuAgenda(String judulAgenda, String tanggalAgenda) {
        HBox kartu = new HBox(12);
        kartu.setAlignment(Pos.CENTER_LEFT);
        kartu.setMaxWidth(Double.MAX_VALUE);
        kartu.setPadding(new Insets(14, 20, 14, 20));
        kartu.getStyleClass().add("kartu");

        Label lblJudul = new Label(judulAgenda);
        lblJudul.getStyleClass().add("judul-agenda");

        Region pendorong = new Region();
        HBox.setHgrow(pendorong, Priority.ALWAYS);

        Label lblTanggal = new Label(tanggalAgenda);
        lblTanggal.getStyleClass().add("label-redup");

        kartu.getChildren().addAll(lblJudul, pendorong, lblTanggal);
        return kartu;
    }
}