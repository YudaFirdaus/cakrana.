package com.cakrana.core;

import com.cakrana.model.Aktivitas;
import com.cakrana.model.Pengingat;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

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

    public void daftarkan(PendengarPengingat p) {
        if (p != null && !pendengar.contains(p)) pendengar.add(p);
    }

    public synchronized void tambah(Pengingat p) {
        if (p != null) daftar.add(p);
    }

    public synchronized List<Pengingat> getDaftar() {
        return new ArrayList<>(daftar);
    }

    public synchronized void muat(List<Pengingat> data) {
        daftar.clear();
        if (data != null) daftar.addAll(data);
    }

    public synchronized void nonaktifkanUntuk(String aktivitasId) {
        if (aktivitasId == null) return;
        for (Pengingat p : daftar) {
            if (aktivitasId.equals(p.getAktivitasId())) p.setAktif(false);
        }
    }

    public synchronized void nonaktifkanUntuk(int idAktivitas) {
        nonaktifkanUntuk(String.valueOf(idAktivitas));
    }

    public synchronized void hapusUntuk(String aktivitasId) {
        if (aktivitasId == null) return;
        daftar.removeIf(p -> aktivitasId.equals(p.getAktivitasId()));
    }

    public synchronized void hapusUntuk(int idAktivitas) {
        hapusUntuk(String.valueOf(idAktivitas));
    }

    public List<Pengingat> periksa(LocalDateTime sekarang) {
        DataManager dm = DataManager.getInstance();
        boolean aktifGlobal = dm.getPengaturanPengingat().isAktif();
        LocalTime jamPagiBawaan = dm.getPengaturanPengingat().getJamPagiBawaan();

        List<Pengingat> berdering = new ArrayList<>();
        synchronized (this) {
            for (Pengingat p : daftar) {
                Aktivitas akt = dm.cari(p.getAktivitasId());
                List<LocalDateTime> jatuhTempo = p.ambilJadwalJatuhTempo(akt, sekarang, jamPagiBawaan);
                if (!jatuhTempo.isEmpty()) {
                    for (LocalDateTime waktu : jatuhTempo) {
                        p.tandaiSudahBerbunyi(waktu);
                    }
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