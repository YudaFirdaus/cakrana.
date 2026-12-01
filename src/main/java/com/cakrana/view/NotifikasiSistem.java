package com.cakrana.view;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.SystemTray;
import java.awt.Toolkit;
import java.awt.TrayIcon;
import java.awt.image.BufferedImage;

/** Bunyi dan notifikasi bawaan sistem operasi (area notifikasi Windows). Pemilik: Anggota 1. */
public final class NotifikasiSistem {
    private static TrayIcon ikon;

    private NotifikasiSistem() { }

    public static void bunyi() {
        try {
            Toolkit.getDefaultToolkit().beep();
        } catch (Throwable ignored) {
            // bunyi bersifat tambahan; jangan sampai menghentikan pengingat
        }
    }

    public static synchronized void tampilkan(String judul, String pesan) {
        try {
            if (GraphicsEnvironment.isHeadless() || !SystemTray.isSupported()) return;
            if (ikon == null) {
                BufferedImage gambar = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g = gambar.createGraphics();
                g.setColor(new Color(23, 175, 92));
                g.fillOval(1, 1, 14, 14);
                g.dispose();
                ikon = new TrayIcon(gambar, "Cakrana");
                ikon.setImageAutoSize(true);
                SystemTray.getSystemTray().add(ikon);
            }
            ikon.displayMessage(judul, pesan, TrayIcon.MessageType.INFO);
        } catch (Exception ignored) {
            // notifikasi sistem tidak tersedia; dialog di dalam aplikasi tetap muncul
        }
    }

    public static synchronized void bersihkan() {
        if (ikon != null) {
            SystemTray.getSystemTray().remove(ikon);
            ikon = null;
        }
    }
}
