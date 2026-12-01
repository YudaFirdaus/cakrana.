package com.cakrana.core;

import com.cakrana.model.Pengingat;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * SINGLETON + subjek OBSERVER. Memeriksa daftar pengingat secara berkala di thread latar belakang.
 * Pemilik: Anggota 2.
 */
public class PengingatService {
    private static PengingatService instance;

    private final List<Pengingat> daftar = new ArrayList<>();
    private final List<PendengarPengingat> pendengar = new CopyOnWriteArrayList<>();
    private ScheduledExecutorService penjadwal;

    private PengingatService() { }

    public static synchronized PengingatService getInstance() {
        if (instance == null) instance = new PengingatService();
        return instance;
    }

    public void daftarkan(PendengarPengingat p) { pendengar.add(p); }

    public synchronized void tambah(Pengingat p) { daftar.add(p); }
    public synchronized List<Pengingat> getDaftar() { return new ArrayList<>(daftar); }
    public synchronized void muat(List<Pengingat> data) { daftar.clear(); daftar.addAll(data); }

    public synchronized void nonaktifkanUntuk(int idAktivitas) {
        for (Pengingat p : daftar) {
            if (p.getIdAktivitas() == idAktivitas) p.setAktif(false);
        }
    }

    public synchronized void hapusUntuk(int idAktivitas) {
        daftar.removeIf(p -> p.getIdAktivitas() == idAktivitas);
    }

    /**
     * Memeriksa semua pengingat pada waktu 'sekarang'. Waktu dikirim lewat parameter agar mudah diuji.
     * Bila pengingat dimatikan di Pengaturan, jadwal tetap maju tetapi tidak ada yang berdering.
     */
    public List<Pengingat> periksa(LocalDateTime sekarang) {
        boolean aktifGlobal = DataManager.getInstance().getPengaturanPengingat().isAktif();
        List<Pengingat> berdering = new ArrayList<>();
        synchronized (this) {
            for (Pengingat p : daftar) {
                if (p.isJatuhTempo(sekarang)) {
                    p.tandaiBerdering(sekarang);
                    if (aktifGlobal) berdering.add(p);
                }
            }
        }
        for (Pengingat p : berdering) {
            for (PendengarPengingat l : pendengar) {
                try {
                    l.berdering(p);
                } catch (RuntimeException e) {
                    System.err.println("Pendengar pengingat gagal: " + e.getMessage());
                }
            }
        }
        return berdering;
    }

    public synchronized void mulai() { mulai(20); }

    public synchronized void mulai(long periodeDetik) {
        if (penjadwal != null) return;
        penjadwal = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "pengingat-cakrana");
            t.setDaemon(true);
            return t;
        });
        penjadwal.scheduleAtFixedRate(() -> {
            try {
                periksa(LocalDateTime.now());
            } catch (RuntimeException e) {
                System.err.println("Pemeriksaan pengingat gagal: " + e.getMessage());
            }
        }, 0, periodeDetik, TimeUnit.SECONDS);
    }

    public synchronized void berhenti() {
        if (penjadwal != null) {
            penjadwal.shutdownNow();
            penjadwal = null;
        }
    }
}
