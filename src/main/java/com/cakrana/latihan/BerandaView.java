package com.cakrana.latihan;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class BerandaView {

    public static void main(String[] args) {
        Application.launch(Aplikasi.class, args);
    }

    public static class Aplikasi extends Application {
        @Override
        public void start(Stage stage) {
            // 1. Kanvas utama responsif
            BorderPane kanvasUtama = new BorderPane();
            kanvasUtama.setStyle("-fx-background-color: #17AF5C;");

            // 2. Panel Kiri (Sidebar)
            VBox navBar = new VBox(8);
            navBar.setPrefWidth(250);
            navBar.setPadding(new Insets(24, 16, 24, 16));
            navBar.setStyle("-fx-background-color: white; -fx-background-radius: 0 18 18 0;");

            Label judul = new Label("Cakrana");
            judul.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #1E293B;");

            Label isiTeks = new Label("Pengatur Aktivitas Harianmu");
            isiTeks.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748B;");
            VBox.setMargin(isiTeks, new Insets(0, 0, 14, 0));

            // Menu Utama (Atas)
            Button beranda = buatTombolMenu("Beranda", true);
            Button kebiasaan = buatTombolMenu("Kebiasaan", false);
            Button agenda = buatTombolMenu("Agenda", false);
            Button tabungan = buatTombolMenu("Tabungan", false);

            // Pendorong fleksibel agar menu bawah selalu menempel di dasar panel
            Region pendorong = new Region();
            VBox.setVgrow(pendorong, Priority.ALWAYS);

            Separator garisPemisah = new Separator();
            VBox.setMargin(garisPemisah, new Insets(8, 0, 8, 0));

            // Menu Akun & Sistem (Bawah)
            Button akun = buatTombolMenu("Akun", false);
            Button pengaturan = buatTombolMenu("Pengaturan", false);
            Button keluar = buatTombolKeluar("Keluar");

            navBar.getChildren().addAll(
                    judul, isiTeks,
                    beranda, kebiasaan, agenda, tabungan,
                    pendorong, garisPemisah,
                    akun, pengaturan, keluar
            );

            // 3. Area Tengah
            VBox areaTengah = new VBox(20);
            areaTengah.setPadding(new Insets(24));

            Label judulHalaman = new Label("Beranda");
            judulHalaman.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: white;");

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
            kartuProgres.setStyle("-fx-background-color: white; -fx-background-radius: 15;");

            Label judulProgres = new Label("Progres 7 hari terakhir");
            judulProgres.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #1E293B;");
            kartuProgres.getChildren().add(judulProgres);

            // Bagian Agenda Mendatang
            Label subJudulHalaman = new Label("Agenda mendatang");
            subJudulHalaman.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");

            VBox wadahAgenda = new VBox(12);
            HBox daftarAgenda1 = buatKartuAgenda("Revisi class diagram", "Kam, 12 Nov. 14.00");
            HBox daftarAgenda2 = buatKartuAgenda("Ulang tahun Rina", "Sab, 14 Nov. seharian");
            HBox daftarAgenda3 = buatKartuAgenda("Revisi class diagram", "Sab, 14 Nov. 23.59");
            wadahAgenda.getChildren().addAll(daftarAgenda1, daftarAgenda2, daftarAgenda3);

            areaTengah.getChildren().addAll(judulHalaman, barisKartu, kartuProgres, subJudulHalaman, wadahAgenda);

            // ScrollPane
            ScrollPane scrollTengah = new ScrollPane(areaTengah);
            scrollTengah.setFitToWidth(true);
            scrollTengah.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

            // 4. Pasang ke BorderPane
            kanvasUtama.setLeft(navBar);
            kanvasUtama.setCenter(scrollTengah);

            Scene scene = new Scene(kanvasUtama, 1280, 720);
            stage.setTitle("Cakrana - Latihan BerandaView");
            stage.setMinWidth(800);
            stage.setMinHeight(480);
            stage.setScene(scene);
            stage.show();
        }

        // Cetakan satu kartu ringkasan yang otomatis melar rata di dalam HBox
        private VBox buatKartuRingkasan(String judulKartu, String nilaiKartu) {
            VBox kartu = new VBox(10);
            kartu.setPrefHeight(130);
            kartu.setPrefWidth(180);
            kartu.setMaxWidth(Double.MAX_VALUE);
            kartu.setPadding(new Insets(20));
            kartu.setStyle("-fx-background-color: white; -fx-background-radius: 15");

            // Membagi lebar HBox secara merata ke setiap kartu
            HBox.setHgrow(kartu, Priority.ALWAYS);

            Label lblJudul = new Label(judulKartu);
            lblJudul.setStyle("-fx-font-size: 14px; -fx-text-fill: #64748B;");

            Label lblNilai = new Label(nilaiKartu);
            lblNilai.setStyle("-fx-font-size: 24px; -fx-font-weight: bold; -fx-text-fill: #1E293B;");

            kartu.getChildren().addAll(lblJudul, lblNilai);
            return kartu;
        }

        private HBox buatKartuAgenda (String judulAgenda, String tanggalAgenda) {
            HBox kartu = new HBox(12);
            kartu.setAlignment(Pos.CENTER_LEFT);
            kartu.setMaxWidth(Double.MAX_VALUE);
            kartu.setPadding(new Insets(14, 20, 14, 20));
            kartu.setStyle("-fx-background-color: white; -fx-background-radius: 15;");

            Label lblJudul = new Label(judulAgenda);
            lblJudul.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #1E293B;");

            Region pendorong = new Region();
            HBox.setHgrow(pendorong,Priority.ALWAYS);

            Label lblTanggal = new Label(tanggalAgenda);
            lblTanggal.setStyle("-fx-font-size: 14px; -fx-text-fill: #64748B;");

            kartu.getChildren().addAll(lblJudul, pendorong, lblTanggal);
            return kartu;
        }

        // Cetakan tombol menu biasa (dibedakan antara aktif dan tidak aktif)
        private Button buatTombolMenu(String teks, boolean aktif) {
            Button btn = new Button(teks);
            btn.setMaxWidth(Double.MAX_VALUE);

            if (aktif) {
                btn.setStyle(
                        "-fx-background-color: #17AF5C;" +
                                "-fx-text-fill: white;" +
                                "-fx-font-size: 14px;" +
                                "-fx-font-weight: bold;" +
                                "-fx-alignment: CENTER_LEFT;" +
                                "-fx-background-radius: 12;" +
                                "-fx-padding: 10 16;" +
                                "-fx-cursor: hand;"
                );
            } else {
                btn.setStyle(
                        "-fx-background-color: transparent;" +
                                "-fx-text-fill: #334155;" +
                                "-fx-font-size: 14px;" +
                                "-fx-alignment: CENTER_LEFT;" +
                                "-fx-background-radius: 12;" +
                                "-fx-padding: 10 16;" +
                                "-fx-cursor: hand;"
                );
            }
            return btn;
        }

        // Cetakan khusus tombol keluar
        private Button buatTombolKeluar(String teks) {
            Button btn = new Button(teks);
            btn.setMaxWidth(Double.MAX_VALUE);
            btn.setStyle(
                    "-fx-background-color: #FEF2F2;" +
                            "-fx-text-fill: #DC2626;" +
                            "-fx-font-size: 14px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-alignment: CENTER_LEFT;" +
                            "-fx-background-radius: 12;" +
                            "-fx-padding: 10 16;" +
                            "-fx-cursor: hand;"
            );
            return btn;
        }
    }
}