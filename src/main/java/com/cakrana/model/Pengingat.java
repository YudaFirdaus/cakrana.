package com.cakrana.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

public class Pengingat {
    private final String id;
    private final String aktivitasId;
    private final String jenisAktivitas;
    private boolean aktif;
    private AturanPengingat aturan;
    private LocalTime jamKebiasaan;
    private final LocalDateTime dibuatPada;
    private final Set<LocalDateTime> waktuSudahBerbunyi;

    // Konstruktor baru untuk Tugas atau Jadwal (memakai Strategy AturanPengingat)
    public Pengingat(String aktivitasId, String jenisAktivitas,
                     AturanPengingat aturan, LocalDateTime dibuatPada) {
        this(UUID.randomUUID().toString(), aktivitasId, jenisAktivitas, true,
                aturan, null, dibuatPada, Set.of());
    }

    // Konstruktor baru untuk Kebiasaan (opsional pada jam pilihan)
    public Pengingat(String aktivitasId, LocalTime jamKebiasaan, LocalDateTime dibuatPada) {
        this(UUID.randomUUID().toString(), aktivitasId, "KEBIASAAN", true,
                new TanpaPengingat(), jamKebiasaan, dibuatPada, Set.of());
    }

    // Konstruktor lengkap untuk memuat data dari CSV (Anggota 3)
    public Pengingat(String id, String aktivitasId, String jenisAktivitas, boolean aktif,
                     AturanPengingat aturan, LocalTime jamKebiasaan,
                     LocalDateTime dibuatPada, Set<LocalDateTime> waktuSudahBerbunyi) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("ID pengingat tidak boleh kosong.");
        }
        if (aktivitasId == null || aktivitasId.isBlank()) {
            throw new IllegalArgumentException("ID aktivitas terkait tidak boleh kosong.");
        }
        if (jenisAktivitas == null || jenisAktivitas.isBlank()) {
            throw new IllegalArgumentException("Jenis aktivitas tidak boleh kosong.");
        }
        if (dibuatPada == null) {
            throw new IllegalArgumentException("Waktu pembuatan pengingat tidak boleh kosong.");
        }
        this.id = id;
        this.aktivitasId = aktivitasId;
        this.jenisAktivitas = jenisAktivitas;
        this.aktif = aktif;
        this.aturan = (aturan != null) ? aturan : new TanpaPengingat();
        this.jamKebiasaan = jamKebiasaan;
        this.dibuatPada = dibuatPada;
        this.waktuSudahBerbunyi = (waktuSudahBerbunyi != null)
                ? new HashSet<>(waktuSudahBerbunyi) : new HashSet<>();
    }

    public String getId() {
        return id;
    }

    public String getAktivitasId() {
        return aktivitasId;
    }

    public String getJenisAktivitas() {
        return jenisAktivitas;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    public AturanPengingat getAturan() {
        return aturan;
    }

    public void setAturan(AturanPengingat aturan) {
        this.aturan = (aturan != null) ? aturan : new TanpaPengingat();
    }

    public LocalTime getJamKebiasaan() {
        return jamKebiasaan;
    }

    public void setJamKebiasaan(LocalTime jamKebiasaan) {
        this.jamKebiasaan = jamKebiasaan;
    }

    public LocalDateTime getDibuatPada() {
        return dibuatPada;
    }

    public Set<LocalDateTime> getWaktuSudahBerbunyi() {
        return Collections.unmodifiableSet(waktuSudahBerbunyi);
    }

    public void tandaiSudahBerbunyi(LocalDateTime waktu) {
        if (waktu != null) {
            waktuSudahBerbunyi.add(waktu);
        }
    }

    // Mengambil daftar waktu bunyi yang sudah jatuh tempo s.d. 'sekarang' dan belum pernah berbunyi
    public List<LocalDateTime> ambilJadwalJatuhTempo(Aktivitas aktivitas, LocalDateTime sekarang,
                                                     LocalTime jamPagiBawaan) {
        if (!aktif || aktivitas == null || sekarang == null
                || !aktivitas.getId().equals(aktivitasId)) {
            return List.of();
        }

        if (aktivitas instanceof Tugas tugas) {
            return cekJatuhTempoTugas(tugas, sekarang, jamPagiBawaan);
        }
        if (aktivitas instanceof Jadwal jadwal) {
            return cekJatuhTempoJadwal(jadwal, sekarang, jamPagiBawaan);
        }
        if (aktivitas instanceof Kebiasaan kebiasaan) {
            return cekJatuhTempoKebiasaan(kebiasaan, sekarang);
        }
        return List.of();
    }

    private List<LocalDateTime> cekJatuhTempoTugas(Tugas tugas, LocalDateTime sekarang,
                                                   LocalTime jamPagiBawaan) {
        // Aturan Bagian 4.4: pengingat berhenti bila tugas selesai atau deadline lewat
        if (tugas.isSelesai() || sekarang.isAfter(tugas.getDeadline())) {
            return List.of();
        }
        List<LocalDateTime> kandidat = aturan.hitungWaktuBunyi(tugas.getDeadline(), jamPagiBawaan);
        return saringBelumBerbunyi(kandidat, sekarang);
    }

    private List<LocalDateTime> cekJatuhTempoJadwal(Jadwal jadwal, LocalDateTime sekarang,
                                                    LocalTime jamPagiBawaan) {
        LocalDate tanggalAcara = jadwal.getTanggal();
        if (jadwal.isTahunan() && sekarang.getYear() >= tanggalAcara.getYear()) {
            tanggalAcara = tanggalAcara.withYear(sekarang.getYear());
        }
        LocalTime jamAcara = jadwal.isSeharian() ? LocalTime.MIN : jadwal.getJam();
        LocalDateTime waktuAcuan = LocalDateTime.of(tanggalAcara, jamAcara);

        List<LocalDateTime> kandidat = aturan.hitungWaktuBunyi(waktuAcuan, jamPagiBawaan);
        return saringBelumBerbunyi(kandidat, sekarang);
    }

    private List<LocalDateTime> cekJatuhTempoKebiasaan(Kebiasaan kebiasaan, LocalDateTime sekarang) {
        if (kebiasaan.isArsip() || jamKebiasaan == null) {
            return List.of();
        }

        List<LocalDateTime> hasil = new ArrayList<>();
        LocalDate mulai = dibuatPada.toLocalDate();
        LocalDate akhir = sekarang.toLocalDate();

        for (LocalDate tgl = mulai; !tgl.isAfter(akhir); tgl = tgl.plusDays(1)) {
            if (tgl.isBefore(kebiasaan.getTanggalMulai())) {
                continue;
            }
            Frekuensi f = kebiasaan.getFrekuensiPada(tgl);
            if (f == null) {
                continue;
            }

            // Berhenti bila hari itu sudah dicentang, atau target mingguan pekan itu sudah tercapai
            boolean perluBunyi;
            if (f.isBerbasisMingguan()) {
                perluBunyi = !kebiasaan.isSelesaiPada(tgl)
                        && !f.isTercapaiPada(tgl, kebiasaan.getTanggalSelesai());
            } else {
                perluBunyi = f.isWajibPada(tgl) && !kebiasaan.isSelesaiPada(tgl);
            }

            if (perluBunyi) {
                LocalDateTime waktuBunyi = LocalDateTime.of(tgl, jamKebiasaan);
                if (!waktuBunyi.isBefore(dibuatPada)
                        && !waktuBunyi.isAfter(sekarang)
                        && !waktuSudahBerbunyi.contains(waktuBunyi)) {
                    hasil.add(waktuBunyi);
                }
            }
        }
        return List.copyOf(hasil);
    }

    private List<LocalDateTime> saringBelumBerbunyi(List<LocalDateTime> kandidat, LocalDateTime sekarang) {
        List<LocalDateTime> hasil = new ArrayList<>();
        for (LocalDateTime waktu : kandidat) {
            if (!waktu.isBefore(dibuatPada)
                    && !waktu.isAfter(sekarang)
                    && !waktuSudahBerbunyi.contains(waktu)) {
                hasil.add(waktu);
            }
        }
        return List.copyOf(hasil);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Pengingat that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
