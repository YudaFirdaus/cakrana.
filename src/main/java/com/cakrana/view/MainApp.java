package com.cakrana.view;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainApp extends Application {

    private BorderPane kanvasUtama;
    private Sidebar sidebar;

    @Override
    public void start(Stage stage) {
        kanvasUtama = new BorderPane();
        kanvasUtama.getStyleClass().add("kanvas-utama");

        sidebar = new Sidebar(
                this::bukaHalaman,
                () -> System.out.println("Tombol Keluar diklik")
        );

        kanvasUtama.setLeft(sidebar);
        bukaHalaman("Beranda");

        Scene scene = new Scene(kanvasUtama, 1280, 720);
        var urlCss = getClass().getResource("/cakrana.css");
        if (urlCss != null) {
            scene.getStylesheets().add(urlCss.toExternalForm());
        }

        stage.setTitle("Cakrana");
        stage.setMinWidth(800);
        stage.setMinHeight(480);
        stage.setScene(scene);
        stage.show();
    }

    public void bukaHalaman(String namaHalaman) {
        sidebar.tandaiMenuAktif(namaHalaman);

        switch (namaHalaman) {
            case "Beranda" -> kanvasUtama.setCenter(new BerandaView());
            case "Kebiasaan" -> kanvasUtama.setCenter(new KebiasaanView());
            default -> kanvasUtama.setCenter(buatHalamanSementara(namaHalaman));
        }
    }

    private VBox buatHalamanSementara(String namaHalaman) {
        VBox wadah = new VBox(16);
        wadah.setPadding(new Insets(24));

        Label judul = new Label(namaHalaman);
        judul.getStyleClass().add("judul-halaman");

        VBox kartu = new VBox(12);
        kartu.setPadding(new Insets(20));
        kartu.getStyleClass().add("kartu");

        Label keterangan = new Label("Halaman " + namaHalaman + " siap diisi pada tahap berikutnya.");
        keterangan.getStyleClass().add("label-redup");
        kartu.getChildren().add(keterangan);

        wadah.getChildren().addAll(judul, kartu);
        return wadah;
    }
}