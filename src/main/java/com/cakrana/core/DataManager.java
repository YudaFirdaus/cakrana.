package com.cakrana.core;

import com.cakrana.model.*;
import com.cakrana.repository.*;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DataManager {
    private static DataManager instance;

    private final List<Aktivitas> aktivitas = new ArrayList<>();
    private final Tabungan tabungan = new Tabungan();
    private final PengaturanPengingat pengaturanPengingat = new PengaturanPengingat();
    private final List<Pengamat> pengamat = new ArrayList<>();
    private int idBerikut = 1;

    private final List<Kebiasaan> daftarKebiasaan = new ArrayList<>();
    private final List<Tugas> daftarTugas = new ArrayList<>();
    private final List<Jadwal> daftarJadwal = new ArrayList<>();
    private final List<Pengingat> daftarPengingat = new ArrayList<>();
    private String usernameAktif;
    private FolderPengguna folderAktif;

    private DataManager() { }

    public static synchronized DataManager getInstance() {
        if (instance == null) instance = new DataManager();
        return instance;
    }

    public int idBaru() { return idBerikut++; }

    public void daftarkan(Pengamat p) {
        if (p != null && !pengamat.contains(p)) {
            pengamat.add(p);
        }
    }

    public void tambahPengamat(Pengamat p) {
        daftarkan(p);
    }

    public void hapusPengamat(Pengamat p) {
        pengamat.remove(p);
    }

    public List<Aktivitas> getAktivitas() { return Collections.unmodifiableList(aktivitas); }

    public Tabungan getTabungan() { return tabungan; }

    public PengaturanPengingat getPengaturanPengingat() { return pengaturanPengingat; }

    public Aktivitas cari(String id) {
        if (id == null) return null;
        for (Aktivitas a : aktivitas) {
            if (id.equals(a.getId())) return a;
        }
        for (Kebiasaan k : daftarKebiasaan) {
            if (id.equals(k.getId())) return k;
        }
        for (Tugas t : daftarTugas) {
            if (id.equals(t.getId())) return t;
        }
        for (Jadwal j : daftarJadwal) {
            if (id.equals(j.getId())) return j;
        }
        return null;
    }

    public Aktivitas cari(int id) {
        return cari(String.valueOf(id));
    }

    public void tambah(Aktivitas a) {
        if (a == null) return;
        aktivitas.add(a);
        if (a instanceof Kebiasaan k && !daftarKebiasaan.contains(k)) {
            daftarKebiasaan.add(k);
        } else if (a instanceof Tugas t && !daftarTugas.contains(t)) {
            daftarTugas.add(t);
        } else if (a instanceof Jadwal j && !daftarJadwal.contains(j)) {
            daftarJadwal.add(j);
        }
        beritahu();
    }

    public void hapus(String id) {
        if (id == null) return;
        aktivitas.removeIf(a -> id.equals(a.getId()));
        daftarKebiasaan.removeIf(k -> id.equals(k.getId()));
        daftarTugas.removeIf(t -> id.equals(t.getId()));
        daftarJadwal.removeIf(j -> id.equals(j.getId()));
        beritahu();
    }

    public void hapus(int id) {
        hapus(String.valueOf(id));
    }

    public void muatAktivitas(List<Aktivitas> data) {
        aktivitas.clear();
        daftarKebiasaan.clear();
        daftarTugas.clear();
        daftarJadwal.clear();
        if (data != null) {
            aktivitas.addAll(data);
            for (Aktivitas a : data) {
                if (a instanceof Kebiasaan k) {
                    daftarKebiasaan.add(k);
                } else if (a instanceof Tugas t) {
                    daftarTugas.add(t);
                } else if (a instanceof Jadwal j) {
                    daftarJadwal.add(j);
                }
            }
        }
        beritahu();
    }

    public void beritahu() {
        for (Pengamat p : new ArrayList<>(pengamat)) p.diperbarui();
    }

    // --- Manajemen Penyimpanan & Sesi Pengguna ---

    public void muatUntuk(FolderPengguna folder) {
        if (folder == null) return;
        this.folderAktif = folder;
        folder.buat();

        List<Kebiasaan> kebiasaan = PenyimpananKebiasaan.muat(folder);
        List<Aktivitas> agenda = new CsvRepository<>(folder.fileAgenda(), new KonverterAgenda()).muatSemua();
        List<Tugas> tugas = new ArrayList<>();
        List<Jadwal> jadwal = new ArrayList<>();
        for (Aktivitas a : agenda) {
            if (a instanceof Tugas t) tugas.add(t);
            else if (a instanceof Jadwal j) jadwal.add(j);
        }

        List<Pengingat> pengingat = new CsvRepository<>(folder.filePengingat(), new KonverterPengingat()).muatSemua();
        PengingatService.getInstance().muat(pengingat);

        String user = folder.getFolder().getFileName().toString();
        muatDataPengguna(user, kebiasaan, tugas, jadwal, pengingat);
    }

    public void simpan() {
        if (folderAktif == null) return;
        folderAktif.buat();

        PenyimpananKebiasaan.simpan(folderAktif, daftarKebiasaan);

        List<Aktivitas> semuaAgenda = new ArrayList<>();
        semuaAgenda.addAll(daftarTugas);
        semuaAgenda.addAll(daftarJadwal);
        new CsvRepository<>(folderAktif.fileAgenda(), new KonverterAgenda()).simpanSemua(semuaAgenda);

        new CsvRepository<>(folderAktif.filePengingat(), new KonverterPengingat()).simpanSemua(daftarPengingat);
    }

    public void muatDataPengguna(String username, List<Kebiasaan> kebiasaan,
                                 List<Tugas> tugas, List<Jadwal> jadwal) {
        muatDataPengguna(username, kebiasaan, tugas, jadwal, List.of());
    }

    public void muatDataPengguna(String username, List<Kebiasaan> kebiasaan,
                                 List<Tugas> tugas, List<Jadwal> jadwal,
                                 List<Pengingat> pengingat) {
        this.usernameAktif = username;
        this.aktivitas.clear();
        this.daftarKebiasaan.clear();
        this.daftarTugas.clear();
        this.daftarJadwal.clear();
        this.daftarPengingat.clear();

        if (kebiasaan != null) {
            this.daftarKebiasaan.addAll(kebiasaan);
            this.aktivitas.addAll(kebiasaan);
        }
        if (tugas != null) {
            this.daftarTugas.addAll(tugas);
            this.aktivitas.addAll(tugas);
        }
        if (jadwal != null) {
            this.daftarJadwal.addAll(jadwal);
            this.aktivitas.addAll(jadwal);
        }
        if (pengingat != null) {
            this.daftarPengingat.addAll(pengingat);
        }
        beritahu();
    }

    public void kosongkan() {
        this.usernameAktif = null;
        this.folderAktif = null;
        this.aktivitas.clear();
        this.daftarKebiasaan.clear();
        this.daftarTugas.clear();
        this.daftarJadwal.clear();
        this.daftarPengingat.clear();
        PengingatService.getInstance().muat(List.of());
        beritahu();
    }

    public String getUsernameAktif() {
        return usernameAktif;
    }

    public FolderPengguna getFolderAktif() {
        return folderAktif;
    }

    // --- Akses Data Kebiasaan ---

    public List<Kebiasaan> getDaftarKebiasaan() {
        return Collections.unmodifiableList(daftarKebiasaan);
    }

    public void tambahKebiasaan(Kebiasaan kebiasaan) {
        if (kebiasaan != null) {
            daftarKebiasaan.add(kebiasaan);
            aktivitas.add(kebiasaan);
            simpan();
            beritahu();
        }
    }

    public void hapusKebiasaan(Kebiasaan kebiasaan) {
        if (daftarKebiasaan.remove(kebiasaan)) {
            aktivitas.remove(kebiasaan);
            simpan();
            beritahu();
        }
    }

    // --- Akses Data Agenda (Tugas & Jadwal) ---

    public List<Tugas> getDaftarTugas() {
        return Collections.unmodifiableList(daftarTugas);
    }

    public List<Jadwal> getDaftarJadwal() {
        return Collections.unmodifiableList(daftarJadwal);
    }

    public List<ItemAgenda> getSemuaAgenda() {
        List<ItemAgenda> gabungan = new ArrayList<>();
        gabungan.addAll(daftarTugas);
        gabungan.addAll(daftarJadwal);
        return Collections.unmodifiableList(gabungan);
    }

    public void tambahTugas(Tugas tugas) {
        if (tugas != null) {
            daftarTugas.add(tugas);
            aktivitas.add(tugas);
            simpan();
            beritahu();
        }
    }

    public void hapusTugas(Tugas tugas) {
        if (daftarTugas.remove(tugas)) {
            aktivitas.remove(tugas);
            simpan();
            beritahu();
        }
    }

    public void tambahJadwal(Jadwal jadwal) {
        if (jadwal != null) {
            daftarJadwal.add(jadwal);
            aktivitas.add(jadwal);
            simpan();
            beritahu();
        }
    }

    public void hapusJadwal(Jadwal jadwal) {
        if (daftarJadwal.remove(jadwal)) {
            aktivitas.remove(jadwal);
            simpan();
            beritahu();
        }
    }

    // --- Akses Data Pengingat ---

    public List<Pengingat> getDaftarPengingat() {
        return Collections.unmodifiableList(daftarPengingat);
    }

    public void tambahPengingat(Pengingat pengingat) {
        if (pengingat != null) {
            daftarPengingat.add(pengingat);
            simpan();
            beritahu();
        }
    }

    public void hapusPengingat(Pengingat pengingat) {
        if (daftarPengingat.remove(pengingat)) {
            simpan();
            beritahu();
        }
    }

    public void hapusPengingatByAktivitas(String aktivitasId) {
        if (daftarPengingat.removeIf(p -> p.getAktivitasId().equals(aktivitasId))) {
            simpan();
            beritahu();
        }
    }
}