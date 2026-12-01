package com.cakrana.latihan;

import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import java.util.HashMap;
import java.util.Map;

public class Navigator {
    public enum MenuHalaman {
        BERANDA,
        KEBIASAAN,
        AGENDA,
        TABUNGAN
    }

    private final BorderPane rangkaUtama;
    private final Map<MenuHalaman, Button> daftarTombol = new HashMap<>();
    private final Map<MenuHalaman, Node> daftarHalaman = new HashMap<>();

    public Navigator(BorderPane rangkaUtama) {
        this.rangkaUtama = rangkaUtama;
    }

    public void daftarkan(MenuHalaman menu, Button tombol, Node halaman) {
        daftarTombol.put(menu, tombol);
        daftarHalaman.put(menu, halaman);
        tombol.setOnAction(event -> pindahKe(menu));
    }

    public void pindahKe(MenuHalaman menu) {
        rangkaUtama.setCenter(daftarHalaman.get(menu));
        daftarTombol.forEach((kunciMenu, btn) -> {
            if (kunciMenu == menu){
                btn.setStyle("tombol aktif");
            }else {
                btn.setStyle("tombol tidak aktif");
            }
        });
    }
}