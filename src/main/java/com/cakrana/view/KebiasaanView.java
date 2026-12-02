package com.cakrana.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.*;

public class KebiasaanView extends ScrollPane {

    public KebiasaanView(){
        getStyleClass().add("scroll-transparan");
        setFitToWidth(true);

        VBox areaTengah = new VBox(20);
        areaTengah.setPadding(new Insets(24));

        // 1. Baris Judul + Tombol Tambah (HBox + Region pendorong)
        HBox barisHeader = new HBox(12);
        barisHeader.setAlignment(Pos.CENTER_LEFT);

        Label judulHalaman = new Label("Kebiasaan");
        judulHalaman.getStyleClass().add("judul-halaman");

        Region pendorong = new Region();
        HBox.setHgrow(pendorong, Priority.ALWAYS);

        Button tombolTambah = new Button("+ Tambah Kebiasaan");
        tombolTambah.getStyleClass().add("kartu");
        tombolTambah.setStyle("-fx-text-fill: #17AF5C; -fx-font-weight: bold; -fx-padding: 10 16; -fx-cursor: hand;");

        barisHeader.getChildren().addAll(judulHalaman, pendorong, tombolTambah);

        // 2. Kartu Tabel Centang Mingguan (Data contoh sementara)
        VBox kartuTabel = new VBox(14);
        kartuTabel.setPadding(new Insets(20));
        kartuTabel.getStyleClass().add("kartu");

        Label judulTabel = new Label("Daftar Kebiasaan Pekan ini");
        judulTabel.getStyleClass().add("judul-kartu");

        // Header kolom hari (Sen - Min)
        HBox headerHari = buatBarisHeaderHari();

        // Contoh baris kebiasaan sesuai 3 tipe frekuensi di tancangan
        HBox baris1 = buatBarisKebiasaan("Baca Buku", new boolean[]{true, true, true, false, false, false, false}, "");
        HBox baris2 = buatBarisKebiasaan("Belajar PBO & JavaFX", new boolean[]{true, false, true, false, false, false, false}, "");
        HBox baris3 = buatBarisKebiasaan("Olahraga 30 menit", new boolean[]{true, false, true, false, false, false, false}, "2/3 pekan ini");

        kartuTabel.getChildren().addAll(judulTabel, headerHari, baris1, baris2, baris3);

        // 3. Baris Bawah: Kurva Hrian (kiri) & Kartu Target Mingguan (kanan)
        HBox barisBawah = new HBox(16);

        VBox kartuKurva = new VBox(12);
        kartuKurva.setPrefHeight(200);
        kartuKurva.setPadding(new Insets(20));
        kartuKurva.getStyleClass().add("kartu");
        HBox.setHgrow(kartuKurva, Priority.ALWAYS);

        Label judulKurva = new Label("Kurva Harian");
        judulKurva.getStyleClass().add("judul-kartu");

        Region pendorongKurva = new Region();
        VBox.setVgrow(pendorongKurva, Priority.ALWAYS);

        HBox sumbuHariKurva = new HBox();
        sumbuHariKurva.setAlignment(Pos.CENTER);

        String[] namaHari = {"Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"};
        for (String hari : namaHari) {
            Label lblHari = new Label(hari);
            lblHari.getStyleClass().add("label-redup");
            lblHari.setMaxWidth(Double.MAX_VALUE);
            lblHari.setAlignment(Pos.CENTER);
            HBox.setHgrow(lblHari, Priority.ALWAYS);
            sumbuHariKurva.getChildren().add(lblHari);
        }

        kartuKurva.getChildren().addAll(judulKurva, pendorongKurva, sumbuHariKurva);

        VBox kartuTarget = new VBox(12);
        kartuTarget.setPrefWidth(300);
        kartuTarget.setPadding(new Insets(20));
        kartuTarget.getStyleClass().add("kartu");

        Label judulTarget = new Label("Target Mingguan");
        judulTarget.getStyleClass().add("judul-kartu");

        Label isiTarget = new Label("Olarhraga 30 menit: 2 dari 3 kali");
        isiTarget.getStyleClass().add("label-redup");
        kartuTarget.getChildren().addAll(judulTarget, isiTarget);

        barisBawah.getChildren().addAll(kartuKurva, kartuTarget);

        // Susun semua bagian ke areaTengah
        areaTengah.getChildren().addAll(barisHeader, kartuTabel, barisBawah);
        setContent(areaTengah);
    }

    private HBox buatBarisHeaderHari(){
        HBox baris = new HBox(12);
        baris.setAlignment(Pos.CENTER_LEFT);
        baris.setPadding(new Insets(4, 0, 8, 0));

        Label kolomNama = new Label("Kebiasaan");
        kolomNama.getStyleClass().add("label-redup");
        kolomNama.setPrefWidth(240);

        Region pendorong = new Region();
        HBox.setHgrow(pendorong, Priority.ALWAYS);

        baris.getChildren().addAll(kolomNama, pendorong);

        String[] namaHari = {"Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"};
        for (String hari : namaHari){
            Label lblHari = new Label(hari);
            lblHari.getStyleClass().add("label-redup");
            lblHari.setPrefWidth(36);
            lblHari.setAlignment(Pos.CENTER_LEFT);
            baris.getChildren().add(lblHari);
        }

        Label kolomInfo = new Label("Keterangan");
        kolomInfo.getStyleClass().add("label-redup");
        kolomInfo.setPrefWidth(110);
        kolomInfo.setAlignment(Pos.CENTER_LEFT);
        baris.getChildren().add(kolomInfo);

        return baris;
    }

    private HBox buatBarisKebiasaan(String nama, boolean[] statusHari, String infoTarget){
        HBox baris = new HBox(12);
        baris.setAlignment(Pos.CENTER_LEFT);
        baris.setPadding(new Insets(8, 0, 8, 0));
        baris.setStyle("-fx-border-color: #F1F5F9; -fx-border-width: 1 0 0 0;");

        Label lblNama = new Label(nama);
        lblNama.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #1E293B;");
        lblNama.setPrefWidth(240);

        Region pendorong = new Region();
        HBox.setHgrow(pendorong, Priority.ALWAYS);

        baris.getChildren().addAll(lblNama, pendorong);

        for (boolean dicentang : statusHari) {
            CheckBox cek = new CheckBox();
            cek.setSelected(dicentang);
            cek.setPrefWidth(36);
            cek.setAlignment(Pos.CENTER);
            baris.getChildren().add(cek);
        }

        Label lblInfo = new Label(infoTarget);
        lblInfo.getStyleClass().add("label-redup");
        lblInfo.setPrefWidth(110);
        lblInfo.setAlignment(Pos.BASELINE_RIGHT);
        baris.getChildren().add(lblInfo);

        return baris;
    }
}
