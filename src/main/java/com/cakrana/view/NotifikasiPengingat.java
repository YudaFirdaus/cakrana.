package com.cakrana.view;

import com.cakrana.core.DataManager;
import com.cakrana.core.PendengarPengingat;
import com.cakrana.model.Pengingat;
import javafx.application.Platform;
import javafx.scene.control.Alert;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Menampilkan pengingat: bunyi, notifikasi sistem, dan dialog di dalam aplikasi.
 * Dipanggil dari thread latar belakang, sehingga dialog dibuat lewat Platform.runLater.
 * Pemilik: Anggota 1.
 */
public class NotifikasiPengingat implements PendengarPengingat {
    private static final DateTimeFormatter JAM = DateTimeFormatter.ofPattern("HH.mm");

    @Override
    public void berdering(Pengingat p) {
        if (DataManager.getInstance().getPengaturanPengingat().isBunyi()) {
            NotifikasiSistem.bunyi();
        }
        NotifikasiSistem.tampilkan("Cakrana", p.getJudul());
        Platform.runLater(() -> {
            Alert dialog = new Alert(Alert.AlertType.INFORMATION);
            dialog.setTitle("Pengingat Cakrana");
            dialog.setHeaderText(p.getJudul());
            dialog.setContentText("Sekarang pukul " + LocalTime.now().format(JAM)
                    + "  ·  Pengulangan: " + p.getPengulangan().name().toLowerCase());
            dialog.show();
        });
    }
}
