package com.cakrana.view;

import com.cakrana.controller.AgendaController;
import com.cakrana.controller.PengingatController;
import com.cakrana.core.DataManager;
import com.cakrana.core.Pengamat;
import com.cakrana.core.Sesi;
import com.cakrana.model.*;
import com.cakrana.repository.FolderPengguna;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.net.URL;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class AgendaView extends ScrollPane implements Pengamat {

    private static final Locale LOKAL_ID = Locale.forLanguageTag("id-ID");
    private static final DateTimeFormatter FORMAT_BULAN = DateTimeFormatter.ofPattern("MMMM yyyy", LOKAL_ID);
    private static final DateTimeFormatter FORMAT_LIST_TGL = DateTimeFormatter.ofPattern("EEE, dd MMM yyyy", LOKAL_ID);
    private static final DateTimeFormatter FORMAT_JAM = DateTimeFormatter.ofPattern("HH.mm");

    private final AgendaController agendaController;
    private final PengingatController pengingatController;

    private YearMonth bulanDitampilkan = YearMonth.now();
    private LocalDate tanggalDipilih = LocalDate.now();
    private boolean tabArsipAktif = false;

    private final VBox kartuKalender;
    private final VBox kartuDaftar;
    private DatePicker dpTanggalForm;

    public AgendaView() {
        pastikanDataDimuat();
        this.agendaController = new AgendaController(); // membuat penghubung logika ke AgendaController
        this.pengingatController = new PengingatController(); // membuat penghubung logika ke PengingatController
        DataManager.getInstance().daftarkan(this); // mendaftarkan halaman agar otomatis diperbarui saat data berubah

        getStyleClass().add("scroll-transparan"); // menambahkan kelas gaya dari file CSS
        setFitToWidth(true); // menyesuaikan lebar isi agar mengikuti lebar layar

        VBox areaTengah = new VBox(20); // membuat wadah vertikal dengan jarak antar elemen 20px
        areaTengah.setPadding(new Insets(24)); // mengatur jarak batas dalam (padding) wadah

        Label judulHalaman = new Label("Agenda"); // membuat komponen teks label
        judulHalaman.getStyleClass().add("judul-halaman");

        HBox barisAtas = new HBox(16); // membuat wadah mendatar dengan jarak antar elemen 16px

        kartuKalender = new VBox(10);
        kartuKalender.setPrefWidth(340); // mengatur lebar komponen
        kartuKalender.setMinWidth(320); // mengunci batas lebar minimum komponen
        kartuKalender.setPadding(new Insets(20));
        kartuKalender.getStyleClass().add("kartu");

        VBox kartuForm = buatKartuForm();
        HBox.setHgrow(kartuForm, Priority.ALWAYS); // membuat elemen melar mengisi sisa ruang mendatar

        barisAtas.getChildren().addAll(kartuKalender, kartuForm); // memasukkan beberapa elemen sekaligus ke dalam wadah

        kartuDaftar = new VBox(10);
        kartuDaftar.setPadding(new Insets(20));
        kartuDaftar.getStyleClass().add("kartu");

        areaTengah.getChildren().addAll(judulHalaman, barisAtas, kartuDaftar);
        setContent(areaTengah); // memasang wadah utama ke dalam area gulir ScrollPane

        muatUlang();
    }

    private void pastikanDataDimuat() {
        DataManager dm = DataManager.getInstance();
        if (dm.getFolderAktif() == null) {
            FolderPengguna folder = Sesi.getInstance().isAktif()
                    ? Sesi.getInstance().getFolder()
                    : new FolderPengguna("default_user");
            dm.muatUntuk(folder); // memuat data pengguna dari folder CSV
        }
    }

    @Override
    public void diperbarui() {
        muatUlang();
    }

    public void muatUlang() {
        perbaruiKalender();
        perbaruiDaftarAgenda();
    }

    private void perbaruiKalender() {
        kartuKalender.getChildren().clear(); // menghapus seluruh isi elemen di dalam wadah

        HBox headerBulan = new HBox(8);
        headerBulan.setAlignment(Pos.CENTER); // mengatur perataan posisi elemen di dalam wadah

        Button btnPrev = new Button("<"); // membuat komponen tombol klik
        btnPrev.getStyleClass().add("tombol-sekunder");
        btnPrev.setOnAction(e -> { // mengatur aksi yang dijalankan saat tombol diklik
            bulanDitampilkan = bulanDitampilkan.minusMonths(1);
            perbaruiKalender();
        });

        String teksBulan = bulanDitampilkan.format(FORMAT_BULAN);
        teksBulan = teksBulan.substring(0, 1).toUpperCase() + teksBulan.substring(1);
        Label lblBulan = new Label(teksBulan);
        lblBulan.getStyleClass().add("judul-kartu");
        lblBulan.setMaxWidth(Double.MAX_VALUE); // mengizinkan lebar elemen meluas hingga batas maksimal
        lblBulan.setAlignment(Pos.CENTER);
        HBox.setHgrow(lblBulan, Priority.ALWAYS);

        Button btnNext = new Button(">");
        btnNext.getStyleClass().add("tombol-sekunder");
        btnNext.setOnAction(e -> {
            bulanDitampilkan = bulanDitampilkan.plusMonths(1);
            perbaruiKalender();
        });

        headerBulan.getChildren().addAll(btnPrev, lblBulan, btnNext);

        GridPane gridTanggal = new GridPane(); // membuat tata letak kisi baris dan kolom
        gridTanggal.setHgap(4); // mengatur jarak mendatar antar kolom grid
        gridTanggal.setVgap(4); // mengatur jarak vertikal antar baris grid

        String[] inisialHari = {"S", "S", "R", "K", "J", "S", "M"};
        for (int kol = 0; kol < 7; kol++) {
            Label lblHari = new Label(inisialHari[kol]);
            lblHari.getStyleClass().add("label-redup");
            lblHari.setPrefWidth(38);
            lblHari.setAlignment(Pos.CENTER);
            gridTanggal.add(lblHari, kol, 0); // menempatkan elemen pada posisi kolom dan baris grid
        }

        LocalDate tanggalPertama = bulanDitampilkan.atDay(1);
        int kolomMulai = tanggalPertama.getDayOfWeek().getValue() - 1;
        int jumlahHari = bulanDitampilkan.lengthOfMonth();

        int baris = 1;
        int kolom = kolomMulai;

        for (int tgl = 1; tgl <= jumlahHari; tgl++) {
            LocalDate tglSel = bulanDitampilkan.atDay(tgl);
            boolean terpilih = tglSel.equals(tanggalDipilih);
            boolean adaAgenda = !agendaController.getAgendaPadaTanggal(tglSel).isEmpty(); // mengecek apakah ada agenda pada tanggal tersebut

            VBox sel = new VBox(2);
            sel.setPrefSize(38, 36); // mengatur lebar dan tinggi komponen sekaligus
            sel.setAlignment(Pos.CENTER);
            sel.getStyleClass().add(terpilih ? "sel-kalender-aktif" : "sel-kalender");

            Label lblAngka = new Label(String.valueOf(tgl));
            lblAngka.setStyle(terpilih
                    ? "-fx-text-fill: white; -fx-font-weight: bold; -fx-font-size: 13px;" // mengatur gaya visual langsung pada komponen
                    : "-fx-text-fill: #1E293B; -fx-font-size: 13px;");

            Circle titikPenanda = new Circle(2.5); // menggambar bentuk lingkaran kecil penanda
            titikPenanda.setFill(terpilih ? Color.WHITE : Color.web("#17AF5C")); // mengatur warna isi bentuk lingkaran
            titikPenanda.setVisible(adaAgenda); // mengatur tampil atau sembunyinya komponen di layar

            sel.getChildren().addAll(lblAngka, titikPenanda);
            sel.setOnMouseClicked(e -> { // menjalankan aksi saat sel kalender diklik mouse
                tanggalDipilih = tglSel;
                if (dpTanggalForm != null) {
                    dpTanggalForm.setValue(tglSel); // menyinkronkan tanggal form dengan tanggal kalender yang diklik
                }
                perbaruiKalender();
            });

            gridTanggal.add(sel, kolom, baris);

            kolom++;
            if (kolom == 7) {
                kolom = 0;
                baris++;
            }
        }

        kartuKalender.getChildren().addAll(headerBulan, gridTanggal);
    }

    private VBox buatKartuForm() {
        VBox kartuForm = new VBox(12);
        kartuForm.setPadding(new Insets(20));
        kartuForm.getStyleClass().add("kartu");

        ToggleGroup grupJenis = new ToggleGroup(); // membuat grup agar hanya satu tab jenis yang aktif
        ToggleButton tabTugas = new ToggleButton("Tugas"); // membuat tombol pilihan yang bisa aktif/nonaktif
        ToggleButton tabJadwal = new ToggleButton("Jadwal");

        tabTugas.getStyleClass().add("tab-agenda");
        tabJadwal.getStyleClass().add("tab-agenda");
        tabTugas.setToggleGroup(grupJenis); // mendaftarkan tombol ke dalam grup pilihan
        tabJadwal.setToggleGroup(grupJenis);
        tabTugas.setSelected(true); // mengatur status tombol menjadi aktif

        grupJenis.selectedToggleProperty().addListener((obs, lama, baru) -> { // memantau perubahan pilihan tab secara otomatis
            if (baru == null && lama != null) {
                lama.setSelected(true);
            }
        });

        HBox barisTabJenis = new HBox(8, tabTugas, tabJadwal);

        TextField tfJudul = new TextField(); // membuat kotak input teks satu baris
        tfJudul.setPromptText("Judul tugas atau jadwal"); // mengatur teks petunjuk saat kotak input kosong
        tfJudul.getStyleClass().add("input-form");

        dpTanggalForm = new DatePicker(tanggalDipilih); // membuat pemilih tanggal kalender
        dpTanggalForm.setMaxWidth(Double.MAX_VALUE);
        dpTanggalForm.getStyleClass().add("input-form");
        HBox.setHgrow(dpTanggalForm, Priority.ALWAYS);
        dpTanggalForm.setOnAction(e -> {
            if (dpTanggalForm.getValue() != null) {
                tanggalDipilih = dpTanggalForm.getValue();
                bulanDitampilkan = YearMonth.from(tanggalDipilih);
                perbaruiKalender();
            }
        });

        ComboBox<String> cbJam = buatComboJam("14"); // membuat pilihan dropdown jam 00-23
        ComboBox<String> cbMenit = buatComboMenit("00"); // membuat pilihan dropdown menit 00-59
        Label titikDua = new Label(":");
        titikDua.setStyle("-fx-font-weight: bold; -fx-text-fill: #1E293B;");

        HBox wadahJam = new HBox(4, cbJam, titikDua, cbMenit);
        wadahJam.setAlignment(Pos.CENTER_LEFT);

        HBox barisWaktu = new HBox(10, dpTanggalForm, wadahJam);
        barisWaktu.setAlignment(Pos.CENTER_LEFT);

        CheckBox cekSeharian = new CheckBox("Seharian (tanpa jam)"); // membuat kotak centang opsi seharian
        cekSeharian.setStyle("-fx-text-fill: #1E293B; -fx-font-size: 13px;");

        CheckBox cekTahunan = new CheckBox("Berulang tiap tahun");
        cekTahunan.setStyle("-fx-text-fill: #1E293B; -fx-font-size: 13px;");

        HBox barisOpsiJadwal = new HBox(18, cekSeharian, cekTahunan);
        barisOpsiJadwal.setVisible(false);
        barisOpsiJadwal.setManaged(false); // mengatur apakah ruang komponen tetap dihitung tata letak

        TextField tfKeterangan = new TextField();
        tfKeterangan.setPromptText("Keterangan / catatan (opsional)");
        tfKeterangan.getStyleClass().add("input-form");

        ComboBox<String> cbPengingat = new ComboBox<>(); // membuat menu pilihan dropdown pengingat
        cbPengingat.setMaxWidth(Double.MAX_VALUE);
        cbPengingat.getStyleClass().add("input-form");

        Runnable perbaruiOpsiPengingat = () -> {
            cbPengingat.getItems().clear(); // mengosongkan daftar opsi pengingat sebelum diisi ulang
            if (tabTugas.isSelected()) {
                cbPengingat.getItems().addAll(
                        "Ingatkan: 1 jam sebelum",
                        "Ingatkan: 30 menit sebelum",
                        "Ingatkan: 1 hari sebelum",
                        "Ingatkan: Beberapa kali (3h, 1h, 1j)",
                        "Ingatkan: Setiap hari pukul 08.00",
                        "Tanpa pengingat"
                );
                cbPengingat.setValue("Ingatkan: 1 jam sebelum");
            } else if (cekSeharian.isSelected()) {
                cbPengingat.getItems().addAll(
                        "Ingatkan: Hari-H (jam pagi bawaan)",
                        "Ingatkan: H-1 dan Hari-H (jam pagi)",
                        "Ingatkan: H-1 (jam pagi bawaan)",
                        "Tanpa pengingat"
                );
                cbPengingat.setValue("Ingatkan: Hari-H (jam pagi bawaan)");
            } else {
                cbPengingat.getItems().addAll(
                        "Ingatkan: 1 jam sebelum",
                        "Ingatkan: 30 menit sebelum",
                        "Ingatkan: H-1 dan 1 jam sebelum",
                        "Ingatkan: H-1 (jam pagi bawaan)",
                        "Tanpa pengingat"
                );
                cbPengingat.setValue("Ingatkan: 1 jam sebelum");
            }
        };

        cekSeharian.setOnAction(e -> {
            boolean seharian = cekSeharian.isSelected();
            cbJam.setDisable(seharian); // mengunci atau membuka dropdown jam saat seharian dicentang
            cbMenit.setDisable(seharian);
            perbaruiOpsiPengingat.run();
        });

        Label lblError = new Label();
        lblError.setStyle("-fx-text-fill: #DC2626; -fx-font-size: 12px;");
        lblError.setVisible(false);
        lblError.setManaged(false);

        Button btnSimpan = new Button("Tambah tugas");
        btnSimpan.getStyleClass().add("tombol-utama");
        btnSimpan.setMaxWidth(Double.MAX_VALUE);

        tabTugas.setOnAction(e -> {
            barisOpsiJadwal.setVisible(false);
            barisOpsiJadwal.setManaged(false);
            cekSeharian.setSelected(false);
            cbJam.setDisable(false);
            cbMenit.setDisable(false);
            cbJam.setValue("14");
            cbMenit.setValue("00");
            btnSimpan.setText("Tambah tugas"); // mengubah teks pada tombol
            perbaruiOpsiPengingat.run();
        });

        tabJadwal.setOnAction(e -> {
            barisOpsiJadwal.setVisible(true);
            barisOpsiJadwal.setManaged(true);
            cbJam.setValue("09");
            cbMenit.setValue("00");
            btnSimpan.setText("Tambah jadwal");
            perbaruiOpsiPengingat.run();
        });

        perbaruiOpsiPengingat.run();

        btnSimpan.setOnAction(e -> {
            try {
                String judul = tfJudul.getText().trim(); // mengambil teks input dan menghapus spasi di awal/akhir
                if (judul.isEmpty()) {
                    throw new IllegalArgumentException("Judul agenda tidak boleh kosong.");
                }
                LocalDate tgl = dpTanggalForm.getValue();
                if (tgl == null) {
                    throw new IllegalArgumentException("Tanggal agenda wajib dipilih.");
                }

                String keterangan = tfKeterangan.getText().trim();
                String pilihanPengingat = cbPengingat.getValue();

                if (tabTugas.isSelected()) {
                    LocalTime jam = LocalTime.of(
                            Integer.parseInt(cbJam.getValue()),
                            Integer.parseInt(cbMenit.getValue())
                    );
                    Tugas tugasBaru = agendaController.tambahTugas(judul, tgl, jam, keterangan); // menyimpan tugas baru ke CSV
                    AturanPengingat aturan = buatAturanDariPilihan(pilihanPengingat);
                    if (aturan != null) {
                        pengingatController.untukTugas(tugasBaru, aturan); // membuat jadwal pengingat untuk tugas
                    }
                } else {
                    boolean seharian = cekSeharian.isSelected();
                    boolean tahunan = cekTahunan.isSelected();
                    LocalTime jam = seharian ? null : LocalTime.of(
                            Integer.parseInt(cbJam.getValue()),
                            Integer.parseInt(cbMenit.getValue())
                    );
                    Jadwal jadwalBaru = agendaController.tambahJadwal(judul, tgl, seharian, jam, keterangan, tahunan); // menyimpan jadwal baru ke CSV
                    AturanPengingat aturan = buatAturanDariPilihan(pilihanPengingat);
                    if (aturan != null) {
                        pengingatController.untukJadwal(jadwalBaru, aturan); // membuat jadwal pengingat untuk jadwal
                    }
                }

                tfJudul.clear(); // mengosongkan isi kotak input setelah tersimpan
                tfKeterangan.clear();
                lblError.setVisible(false);
                lblError.setManaged(false);
                muatUlang();
            } catch (IllegalArgumentException ex) {
                lblError.setText(ex.getMessage());
                lblError.setVisible(true);
                lblError.setManaged(true);
            }
        });

        kartuForm.getChildren().addAll(
                barisTabJenis,
                tfJudul,
                barisWaktu,
                barisOpsiJadwal,
                tfKeterangan,
                cbPengingat,
                lblError,
                btnSimpan
        );
        return kartuForm;
    }

    private AturanPengingat buatAturanDariPilihan(String pilihan) {
        if (pilihan == null || pilihan.startsWith("Tanpa")) {
            return null;
        }
        return switch (pilihan) {
            case "Ingatkan: 1 jam sebelum" -> new PengingatSekali(60, PengingatSekali.Satuan.MENIT);
            case "Ingatkan: 30 menit sebelum" -> new PengingatSekali(30, PengingatSekali.Satuan.MENIT);
            case "Ingatkan: 1 hari sebelum" -> new PengingatSekali(1, PengingatSekali.Satuan.HARI);
            case "Ingatkan: Beberapa kali (3h, 1h, 1j)" -> PengingatBeberapaKali.bawaan();
            case "Ingatkan: Setiap hari pukul 08.00" -> new PengingatSetiapHari(LocalDate.now(), LocalTime.of(8, 0));
            case "Ingatkan: Hari-H (jam pagi bawaan)" -> new PengingatJadwalSeharian(true, false);
            case "Ingatkan: H-1 dan Hari-H (jam pagi)" -> new PengingatJadwalSeharian(true, true);
            case "Ingatkan: H-1 (jam pagi bawaan)" -> new PengingatJadwalSeharian(false, true);
            case "Ingatkan: H-1 dan 1 jam sebelum" ->
                    new PengingatJadwalDenganJam(PengingatJadwalDenganJam.SebelumAcara.JAM_1, true);
            default -> null;
        };
    }

    private void perbaruiDaftarAgenda() {
        kartuDaftar.getChildren().clear();

        ToggleGroup grupDaftar = new ToggleGroup();
        ToggleButton tabMendatang = new ToggleButton("Mendatang");
        ToggleButton tabArsip = new ToggleButton("Arsip");

        tabMendatang.getStyleClass().add("tab-agenda");
        tabArsip.getStyleClass().add("tab-agenda");
        tabMendatang.setToggleGroup(grupDaftar);
        tabArsip.setToggleGroup(grupDaftar);

        if (tabArsipAktif) {
            tabArsip.setSelected(true);
        } else {
            tabMendatang.setSelected(true);
        }

        tabMendatang.setOnAction(e -> {
            tabArsipAktif = false;
            perbaruiDaftarAgenda();
        });

        tabArsip.setOnAction(e -> {
            tabArsipAktif = true;
            perbaruiDaftarAgenda();
        });

        HBox barisTabDaftar = new HBox(8, tabMendatang, tabArsip);
        barisTabDaftar.setPadding(new Insets(0, 0, 6, 0));
        kartuDaftar.getChildren().add(barisTabDaftar); // menambahkan satu elemen ke dalam wadah

        LocalDate hariIni = LocalDate.now();
        LocalDateTime sekarang = LocalDateTime.now();

        if (!tabArsipAktif) {
            List<ItemAgenda> daftarMendatang = agendaController.getDaftarMendatang(hariIni); // mengambil daftar tugas aktif & jadwal mendatang
            if (daftarMendatang.isEmpty()) {
                Label kosong = new Label("Belum ada agenda mendatang.");
                kosong.getStyleClass().add("label-redup");
                kosong.setPadding(new Insets(10, 0, 4, 0));
                kartuDaftar.getChildren().add(kosong);
                return;
            }
            for (ItemAgenda item : daftarMendatang) {
                kartuDaftar.getChildren().add(buatBarisAgenda(item, hariIni, sekarang));
            }
        } else {
            List<Tugas> daftarArsip = agendaController.getDaftarArsip(); // mengambil daftar tugas yang sudah selesai
            if (daftarArsip.isEmpty()) {
                Label kosong = new Label("Belum ada tugas yang selesai di arsip.");
                kosong.getStyleClass().add("label-redup");
                kosong.setPadding(new Insets(10, 0, 4, 0));
                kartuDaftar.getChildren().add(kosong);
                return;
            }
            for (Tugas tugas : daftarArsip) {
                kartuDaftar.getChildren().add(buatBarisAgenda(tugas, hariIni, sekarang));
            }
        }
    }

    private HBox buatBarisAgenda(ItemAgenda item, LocalDate hariIni, LocalDateTime sekarang) {
        HBox baris = new HBox(12);
        baris.setAlignment(Pos.CENTER_LEFT);
        baris.setPadding(new Insets(10, 0, 10, 0));
        baris.setStyle("-fx-border-color: #E2E8F0; -fx-border-width: 1 0 0 0;");

        Node penandaKiri;
        boolean sudahSelesai = false;

        if (item instanceof Tugas tugas) {
            sudahSelesai = tugas.isSelesai();
            CheckBox cekSelesai = new CheckBox(); // membuat kotak centang status selesai tugas
            cekSelesai.setSelected(sudahSelesai);
            cekSelesai.setOnAction(e -> {
                agendaController.setTugasSelesai(tugas, cekSelesai.isSelected()); // mengubah status selesai tugas dan menyimpan ke CSV
                DataManager.getInstance().simpan();
                muatUlang();
            });
            penandaKiri = cekSelesai;
        } else {
            Circle ikonJadwal = new Circle(7);
            ikonJadwal.setFill(Color.TRANSPARENT);
            ikonJadwal.setStroke(Color.web("#17AF5C")); // mengatur warna garis tepi bentuk
            ikonJadwal.setStrokeWidth(2); // mengatur ketebalan garis tepi bentuk
            penandaKiri = ikonJadwal;
        }

        VBox infoTengah = new VBox(2);
        HBox barisJudul = new HBox(8);
        barisJudul.setAlignment(Pos.CENTER_LEFT);

        Label lblJudul = new Label(item.getNama());
        lblJudul.setStyle(sudahSelesai
                ? "-fx-font-size: 14px; -fx-text-fill: #94A3B8; -fx-strikethrough: true; -fx-cursor: hand;"
                : "-fx-font-size: 14px; -fx-text-fill: #1E293B; -fx-cursor: hand;");
        lblJudul.setOnMouseClicked(e -> bukaDialogUbahAgenda(item)); // membuka dialog ubah saat judul diklik

        barisJudul.getChildren().add(lblJudul);

        if (item instanceof Tugas tugas && tugas.isTerlambat(sekarang)) {
            Label badgeTerlambat = new Label("Terlambat");
            badgeTerlambat.getStyleClass().add("badge-terlambat");
            barisJudul.getChildren().add(badgeTerlambat);
        } else if (item instanceof Jadwal jadwal && jadwal.isTahunan()) {
            Label badgeTahunan = new Label("Tahunan");
            badgeTahunan.getStyleClass().add("badge-frekuensi");
            barisJudul.getChildren().add(badgeTahunan);
        }

        infoTengah.getChildren().add(barisJudul);
        if (item.getKeterangan() != null && !item.getKeterangan().isBlank()) {
            Label lblKet = new Label(item.getKeterangan());
            lblKet.setStyle("-fx-font-size: 12px; -fx-text-fill: #64748B;");
            infoTengah.getChildren().add(lblKet);
        }

        Region pendorong = new Region(); // membuat ruang kosong pendorong tata letak
        HBox.setHgrow(pendorong, Priority.ALWAYS);

        LocalDate tanggalTampil = (item instanceof Jadwal j) ? j.getTanggalTerdekat(hariIni) : item.getTanggal();
        String teksJam = item.isSeharian() ? "seharian" : item.getJam().format(FORMAT_JAM);
        Label lblWaktu = new Label(tanggalTampil.format(FORMAT_LIST_TGL) + " · " + teksJam);
        lblWaktu.getStyleClass().add("label-redup");

        Button btnUbah = new Button("Ubah");
        btnUbah.getStyleClass().add("tombol-baris-sekunder");
        btnUbah.setOnAction(e -> bukaDialogUbahAgenda(item));

        Button btnHapus = new Button("Hapus");
        btnHapus.getStyleClass().add("tombol-baris-hapus");
        btnHapus.setOnAction(e -> konfirmasiHapusAgenda(item));

        baris.getChildren().addAll(penandaKiri, infoTengah, pendorong, lblWaktu, btnUbah, btnHapus);
        return baris;
    }

    private void konfirmasiHapusAgenda(ItemAgenda item) {
        Alert konfirmasi = new Alert(Alert.AlertType.CONFIRMATION); // membuat dialog konfirmasi hapus
        konfirmasi.setTitle("Hapus Agenda");
        konfirmasi.setHeaderText("Hapus \"" + item.getNama() + "\"?");
        konfirmasi.setContentText("Data agenda beserta pengingatnya akan dihapus permanen.");

        Optional<ButtonType> hasil = konfirmasi.showAndWait();
        if (hasil.isPresent() && hasil.get() == ButtonType.OK) {
            if (item instanceof Tugas t) {
                pengingatController.hapusUntukAktivitas(t.getId()); // menghapus pengingat terkait tugas
                agendaController.hapusTugas(t); // menghapus tugas dari daftar dan CSV
            } else if (item instanceof Jadwal j) {
                pengingatController.hapusUntukAktivitas(j.getId()); // menghapus pengingat terkait jadwal
                agendaController.hapusJadwal(j); // menghapus jadwal dari daftar dan CSV
            }
            muatUlang();
        }
    }

    private void bukaDialogUbahAgenda(ItemAgenda item) {
        boolean modeJadwal = (item instanceof Jadwal);

        Stage dialog = new Stage(); // membuat jendela dialog modal baru
        dialog.initModality(Modality.APPLICATION_MODAL); // mengunci interaksi jendela utama selama dialog terbuka
        if (getScene() != null && getScene().getWindow() != null) {
            dialog.initOwner(getScene().getWindow()); // menetapkan jendela utama sebagai induk dialog
        }
        dialog.setTitle(modeJadwal ? "Ubah Jadwal" : "Ubah Tugas");

        VBox wadahForm = new VBox(14);
        wadahForm.setPadding(new Insets(24));
        wadahForm.setStyle("-fx-background-color: white;");
        wadahForm.setPrefWidth(430);

        Label judulDialog = new Label(modeJadwal ? "Ubah Detail Jadwal" : "Ubah Detail Tugas");
        judulDialog.getStyleClass().add("judul-kartu");

        TextField tfNama = new TextField(item.getNama());
        tfNama.getStyleClass().add("input-form");

        DatePicker dpTanggal = new DatePicker(item.getTanggal());
        dpTanggal.setMaxWidth(Double.MAX_VALUE);
        dpTanggal.getStyleClass().add("input-form");
        HBox.setHgrow(dpTanggal, Priority.ALWAYS);

        LocalTime jamAwal = (item.getJam() != null) ? item.getJam() : LocalTime.of(9, 0);
        ComboBox<String> cbJam = buatComboJam(String.format("%02d", jamAwal.getHour()));
        ComboBox<String> cbMenit = buatComboMenit(String.format("%02d", jamAwal.getMinute()));
        HBox wadahJam = new HBox(4, cbJam, new Label(":"), cbMenit);
        wadahJam.setAlignment(Pos.CENTER_LEFT);

        HBox barisWaktu = new HBox(10, dpTanggal, wadahJam);
        barisWaktu.setAlignment(Pos.CENTER_LEFT);

        CheckBox cekSeharian = new CheckBox("Seharian (tanpa jam)");
        cekSeharian.setStyle("-fx-text-fill: #1E293B; -fx-font-size: 13px;");
        CheckBox cekTahunan = new CheckBox("Berulang tiap tahun");
        cekTahunan.setStyle("-fx-text-fill: #1E293B; -fx-font-size: 13px;");
        HBox barisOpsiJadwal = new HBox(16, cekSeharian, cekTahunan);

        if (item instanceof Jadwal j) {
            cekSeharian.setSelected(j.isSeharian());
            cekTahunan.setSelected(j.isTahunan());
            cbJam.setDisable(j.isSeharian());
            cbMenit.setDisable(j.isSeharian());
        } else {
            barisOpsiJadwal.setVisible(false);
            barisOpsiJadwal.setManaged(false);
        }

        cekSeharian.setOnAction(e -> {
            cbJam.setDisable(cekSeharian.isSelected());
            cbMenit.setDisable(cekSeharian.isSelected());
        });

        TextField tfKeterangan = new TextField(item.getKeterangan());
        tfKeterangan.setPromptText("Keterangan (opsional)");
        tfKeterangan.getStyleClass().add("input-form");

        Label lblError = new Label();
        lblError.setStyle("-fx-text-fill: #DC2626; -fx-font-size: 12px;");
        lblError.setVisible(false);
        lblError.setManaged(false);

        Button btnBatal = new Button("Batal");
        btnBatal.getStyleClass().add("tombol-sekunder");
        btnBatal.setOnAction(e -> dialog.close()); // menutup jendela dialog

        Button btnSimpan = new Button("Simpan Perubahan");
        btnSimpan.getStyleClass().add("tombol-utama");
        btnSimpan.setOnAction(e -> {
            try {
                String namaBaru = tfNama.getText().trim();
                if (namaBaru.isEmpty()) {
                    throw new IllegalArgumentException("Judul agenda tidak boleh kosong.");
                }
                LocalDate tglBaru = dpTanggal.getValue();
                if (tglBaru == null) {
                    throw new IllegalArgumentException("Tanggal wajib dipilih.");
                }

                if (item instanceof Tugas t) {
                    LocalTime jamBaru = LocalTime.of(
                            Integer.parseInt(cbJam.getValue()),
                            Integer.parseInt(cbMenit.getValue())
                    );
                    agendaController.ubahTugas(t, namaBaru, tglBaru, jamBaru, tfKeterangan.getText()); // menyimpan perubahan tugas
                } else if (item instanceof Jadwal j) {
                    boolean seharianBaru = cekSeharian.isSelected();
                    LocalTime jamBaru = seharianBaru ? null : LocalTime.of(
                            Integer.parseInt(cbJam.getValue()),
                            Integer.parseInt(cbMenit.getValue())
                    );
                    agendaController.ubahJadwal(j, namaBaru, tglBaru, seharianBaru, jamBaru,
                            tfKeterangan.getText(), cekTahunan.isSelected()); // menyimpan perubahan jadwal
                }

                DataManager.getInstance().simpan();
                muatUlang();
                dialog.close();
            } catch (IllegalArgumentException ex) {
                lblError.setText(ex.getMessage());
                lblError.setVisible(true);
                lblError.setManaged(true);
                dialog.sizeToScene();
            }
        });

        HBox barisTombol = new HBox(10, btnBatal, btnSimpan);
        barisTombol.setAlignment(Pos.CENTER_RIGHT);

        wadahForm.getChildren().addAll(
                judulDialog,
                tfNama,
                barisWaktu,
                barisOpsiJadwal,
                tfKeterangan,
                lblError,
                barisTombol
        );

        Scene sceneDialog = new Scene(wadahForm); // membuat kanvas tampilan untuk jendela dialog
        URL cssUrl = getClass().getResource("/cakrana.css");
        if (cssUrl != null) {
            sceneDialog.getStylesheets().add(cssUrl.toExternalForm()); // menghubungkan berkas CSS ke dialog
        }
        dialog.setScene(sceneDialog);
        dialog.setResizable(false);
        dialog.sizeToScene();
        dialog.showAndWait(); // menampilkan dialog dan menunggu hingga ditutup
    }

    private ComboBox<String> buatComboJam(String nilaiAwal) {
        ComboBox<String> cb = new ComboBox<>();
        for (int jam = 0; jam < 24; jam++) {
            cb.getItems().add(String.format("%02d", jam));
        }
        cb.setValue(nilaiAwal);
        cb.setPrefWidth(82);
        cb.setMinWidth(82);
        cb.getStyleClass().add("input-form");
        return cb;
    }

    private ComboBox<String> buatComboMenit(String nilaiAwal) {
        ComboBox<String> cb = new ComboBox<>();
        for (int menit = 0; menit < 60; menit++) {
            cb.getItems().add(String.format("%02d", menit));
        }
        cb.setValue(nilaiAwal);
        cb.setPrefWidth(82);
        cb.setMinWidth(82);
        cb.getStyleClass().add("input-form");
        return cb;
    }
}