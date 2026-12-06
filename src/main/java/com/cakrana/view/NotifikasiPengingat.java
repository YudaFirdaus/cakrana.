package com.cakrana.view;

import com.cakrana.core.DataManager;
import com.cakrana.core.PendengarPengingat;
import com.cakrana.model.Aktivitas;
import com.cakrana.model.Pengingat;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.image.Image;
import javafx.stage.Stage;

import java.net.URL;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class NotifikasiPengingat implements PendengarPengingat {
    private static final DateTimeFormatter JAM = DateTimeFormatter.ofPattern("HH.mm");

    @Override
    public void berdering(Pengingat p) {
        // Simpan status sudahBerbunyi ke pengingat.csv agar tidak berbunyi ulang saat aplikasi dibuka kembali
        DataManager.getInstance().simpan();

        if (DataManager.getInstance().getPengaturanPengingat().isBunyi()) {
            NotifikasiSistem.bunyi();
        }

        Aktivitas aktivitas = DataManager.getInstance().cari(p.getAktivitasId());
        String judul = (aktivitas != null) ? aktivitas.getNama() : "Pengingat " + p.getJenisAktivitas();

        String keterangan;
        if ("KEBIASAAN".equalsIgnoreCase(p.getJenisAktivitas()) && p.getJamKebiasaan() != null) {
            keterangan = "Pengingat kebiasaan pukul " + p.getJamKebiasaan().format(JAM);
        } else if (p.getAturan() != null) {
            keterangan = p.getAturan().deskripsi();
        } else {
            keterangan = "Jadwal pengingat aktif";
        }

        NotifikasiSistem.tampilkan("Cakrana", judul + " — " + keterangan);

        Platform.runLater(() -> {
            Alert dialog = new Alert(Alert.AlertType.INFORMATION);
            dialog.setTitle("Pengingat Cakrana");
            dialog.setHeaderText(judul);
            dialog.setContentText(keterangan + " (" + LocalTime.now().format(JAM) + ")");

            URL urlCss = getClass().getResource("/cakrana.css");
            if (urlCss != null) {
                dialog.getDialogPane().getStylesheets().add(urlCss.toExternalForm());
            }

            if (dialog.getDialogPane().getScene().getWindow() instanceof Stage stageDialog) {
                stageDialog.setAlwaysOnTop(true);
                URL urlLogo = getClass().getResource("/images/logo.png");
                if (urlLogo != null) {
                    stageDialog.getIcons().add(new Image(urlLogo.toExternalForm()));
                }
            }

            dialog.show();
        });
    }
}