package com.cakrana.view;

import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

public class Sidebar extends VBox {

    private final Map<String, Button> daftarTombol = new LinkedHashMap<>();
    private final Consumer<String> aksiPilihMenu;

    public Sidebar(Consumer<String> aksiPilihMenu, Runnable aksiKeluar) {
        this.aksiPilihMenu = aksiPilihMenu;

        getStyleClass().add("sidebar");
        setSpacing(8);
        setPrefWidth(250);
        setPadding(new Insets(24, 16, 24, 16));

        Label judul = new Label("Cakrana");
        judul.getStyleClass().add("judul-aplikasi");

        Label subjudul = new Label("Pengatur Aktivitas Harianmu");
        subjudul.getStyleClass().add("subjudul-aplikasi");
        VBox.setMargin(subjudul, new Insets(0, 0, 14, 0));

        // Menu utama di bagian atas
        Button beranda = buatTombolMenu("Beranda", "Beranda");
        Button kebiasaan = buatTombolMenu("Kebiasaan", "Kebiasaan");
        Button agenda = buatTombolMenu("Agenda", "Agenda");
        Button tabungan = buatTombolMenu("Tabungan", "Tabungan");

        // Pendorong fleksibel agar menu bawah selalu menempel di dasar panel
        Region pendorong = new Region();
        VBox.setVgrow(pendorong, Priority.ALWAYS);

        Separator garisPemisah = new Separator();
        VBox.setMargin(garisPemisah, new Insets(8, 0, 8, 0));

        // Bagian bawah sesuai rancangan: blok pengguna (membuka Profil), Pengaturan, Keluar
        Button blokPengguna = buatTombolMenu("Yuda (Profil)", "Profil");
        Button pengaturan = buatTombolMenu("Pengaturan", "Pengaturan");

        Button keluar = new Button("Keluar");
        keluar.setMaxWidth(Double.MAX_VALUE);
        keluar.getStyleClass().add("tombol-keluar");
        keluar.setOnAction(e -> aksiKeluar.run());

        getChildren().addAll(
                judul, subjudul,
                beranda, kebiasaan, agenda, tabungan,
                pendorong, garisPemisah,
                blokPengguna, pengaturan, keluar
        );
    }

    private Button buatTombolMenu(String teksTampil, String namaHalaman) {
        Button tombol = new Button(teksTampil);
        tombol.setMaxWidth(Double.MAX_VALUE);
        tombol.getStyleClass().add("tombol-menu");
        tombol.setOnAction(e -> aksiPilihMenu.accept(namaHalaman));

        daftarTombol.put(namaHalaman, tombol);
        return tombol;
    }

    public void tandaiMenuAktif(String namaHalaman) {
        for (Map.Entry<String, Button> item : daftarTombol.entrySet()) {
            Button tombol = item.getValue();
            tombol.getStyleClass().remove("tombol-menu-aktif");

            if (item.getKey().equals(namaHalaman)) {
                tombol.getStyleClass().add("tombol-menu-aktif");
            }
        }
    }
}