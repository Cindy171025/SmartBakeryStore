package com.mycompany.smartbakerystore.controller;

import com.mycompany.smartbakerystore.model.Kue;
import com.mycompany.smartbakerystore.model.KueBasah;
import com.mycompany.smartbakerystore.model.KueKering;
import com.mycompany.smartbakerystore.model.KueTart;
import com.mycompany.smartbakerystore.model.KueTradisional;
import com.mycompany.smartbakerystore.model.Pelanggan;
import com.mycompany.smartbakerystore.model.ProdukKueTidakDitemukanException;
import com.mycompany.smartbakerystore.model.SmartBakeryStore;
import com.mycompany.smartbakerystore.model.TransaksiPembelian;
import com.mycompany.smartbakerystore.view.DialogHelper;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Controller utama untuk menghubungkan DashboardView.fxml dengan model SmartBakeryStore.
 * Menangani validasi antarmuka, transaksi multi-kue dengan biaya kemasan per box/wadah,
 * rincian total harga kue, diskon, dan total bayar yang sinkron di struk maupun log riwayat,
 * pembersihan stok habis otomatis, penggabungan stok ke kue lama, serta sinkronisasi UI.
 *
 * @author Cindy Oktia
 * @version 2.7
 */
public class DashboardController {

    private static final String NAMA_TOKO_DEFAULT = "Smart Bakery Store";
    private static final int QTY_DEFAULT = 1;
    private static final int BATAS_DISKON_TIER_1 = 5;
    private static final int BATAS_DISKON_TIER_2 = 10;
    private static final double PERSEN_DISKON_TIER_1 = 0.02;
    private static final double PERSEN_DISKON_TIER_2 = 0.05;
    private static final double HARGA_CADANGAN = 10000.0;
    private static final String PELANGGAN_UMUM_ID = "PLG-00";
    private static final String PELANGGAN_UMUM_NAMA = "Pelanggan Umum";
    private static final DateTimeFormatter FORMAT_WAKTU_LOG =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private static final List<String> OPSI_KATEGORI = List.of(
            "Hampers & Bingkisan",
            "Snack Box",
            "Camilan Harian",
            "Pesanan Khusus"
    );

    private static final List<String> OPSI_KEMASAN = List.of(
            "Box Mika Kecil",
            "Box Kardus Sedang",
            "Box Hampers Premium",
            "Kertas Bungkus",
            "Dibungkus"
    );

    private static final Map<String, Double> TARIF_KEMASAN_PER_BOX = Map.of(
            "Box Mika Kecil", 5000.0,
            "Box Kardus Sedang", 7500.0,
            "Box Hampers Premium", 15000.0,
            "Kertas Bungkus", 2000.0,
            "Dibungkus", 0.0
    );

    private record EntriKeranjang(
            String namaKue,
            String kemasan,
            int qty,
            double subtotalKue,
            double biayaBox,
            double diskonRupiah,
            double totalBayarItem,
            TransaksiPembelian.ItemTransaksi itemTransaksi
    ) {}

    @FXML private RadioButton rbKueKering;
    @FXML private RadioButton rbKueBasah;
    @FXML private RadioButton rbKueTart;
    @FXML private RadioButton rbKueTradisional;

    @FXML private TextField txtNamaKue;
    @FXML private TextField tfNamaKue;
    @FXML private TextField txtHargaDasar;
    @FXML private TextField tfHargaDasar;
    @FXML private ComboBox<String> cmbKategori;
    @FXML private ComboBox<String> cbKategori;
    @FXML private DatePicker dpTanggalMasuk;
    @FXML private TextField txtJumlahPcs;
    @FXML private TextField tfJumlahPcs;
    @FXML private TextArea txtCatatanVarian;
    @FXML private TextArea taCatatanKue;
    @FXML private CheckBox chkTersediaEtalase;
    @FXML private CheckBox cbTersedia;

    @FXML private TextField tfCariKue;
    @FXML private TextField txtCariNama;
    @FXML private TextField txtIdPelanggan;
    @FXML private TextField tfIdPelanggan;
    @FXML private TextField txtNamaPelanggan;
    @FXML private TextField tfNamaPelanggan;
    @FXML private TextField txtEmailPelanggan;
    @FXML private TextField tfEmailPelanggan;
    @FXML private TextField txtCariPelanggan;
    @FXML private TextField txtJumlahBeli;
    @FXML private TextField tfJumlahBeli;
    @FXML private ComboBox<String> cmbPilihKueBeli;
    @FXML private ComboBox<String> cmbPilihPelangganBeli;
    @FXML private DatePicker dpTanggalTransaksi;
    @FXML private TextArea taLogTransaksi;
    @FXML private TextArea txtAreaRiwayat;

    @FXML private Button btnTambahKue;
    @FXML private Button btnResetForm;
    @FXML private Button btnDaftarPelanggan;
    @FXML private Button btnResetPelanggan;
    @FXML private Button btnProsesBeli;
    @FXML private Button btnMuatLog;

    @FXML private ListView<Kue> lvKue;
    @FXML private ListView<Kue> listViewKue;
    @FXML private ListView<String> lvPelanggan;

    @FXML private Label lblNamaToko;
    @FXML private Label lblStatus;
    @FXML private Label lblRingkasan;
    @FXML private Label lblTotalKue;
    @FXML private Label lblTotalPelanggan;

    private ToggleGroup jenisKueGroup;
    private SmartBakeryStore toko;
    private String kemasanTerpilih = OPSI_KEMASAN.get(0);
    private final ObservableList<Kue> daftarKueObservable = FXCollections.observableArrayList();
    private final ObservableList<String> daftarPelangganObservable = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        jenisKueGroup = new ToggleGroup();
        if (rbKueKering != null) rbKueKering.setToggleGroup(jenisKueGroup);
        if (rbKueBasah != null) rbKueBasah.setToggleGroup(jenisKueGroup);
        if (rbKueTart != null) rbKueTart.setToggleGroup(jenisKueGroup);
        if (rbKueTradisional != null) rbKueTradisional.setToggleGroup(jenisKueGroup);

        if (rbKueKering != null) {
            rbKueKering.setSelected(true);
        }
        if (dpTanggalMasuk != null && dpTanggalMasuk.getValue() == null) {
            dpTanggalMasuk.setValue(LocalDate.now());
        }
        if (dpTanggalTransaksi != null && dpTanggalTransaksi.getValue() == null) {
            dpTanggalTransaksi.setValue(LocalDate.now());
        }

        CheckBox chkAktif = getCheckBoxTersedia();
        if (chkAktif != null) {
            chkAktif.setSelected(true);
        }

        if (lvKue != null) lvKue.setItems(daftarKueObservable);
        if (listViewKue != null) listViewKue.setItems(daftarKueObservable);
        if (lvPelanggan != null) lvPelanggan.setItems(daftarPelangganObservable);

        pastikanTokoSiap();
        pasangListenerTampilan();
        sinkronkanSemuaKomponen();
        Platform.runLater(this::sinkronkanSemuaKomponen);
    }

    public void setToko(SmartBakeryStore toko) {
        this.toko = (toko != null) ? toko : new SmartBakeryStore(NAMA_TOKO_DEFAULT);
        sinkronkanSemuaKomponen();
        Platform.runLater(this::sinkronkanSemuaKomponen);
    }

    @FXML
    public void handleTambahKue() {
        try {
            SmartBakeryStore modelToko = pastikanTokoSiap();
            Kue kueInput = ekstrakKueDariForm();
            int indexLama = cariIndexKueByNama(modelToko, kueInput.getNama());

            String pesanStatus;
            if (indexLama >= 0) {
                Kue kueLama = modelToko.getDaftarKue().get(indexLama);
                int stokSebelum = Math.max(0, kueLama.getStok());
                int stokTambahan = Math.max(0, kueInput.getStok());
                int totalStokBaru = stokSebelum + stokTambahan;
                double hargaBaru = (kueInput.getHargaDasar() > 0)
                        ? kueInput.getHargaDasar()
                        : kueLama.getHargaDasar();

                Kue kueGabungan = buatSalinanKueDenganStok(kueLama, kueInput, hargaBaru, totalStokBaru);
                modelToko.hapusKue(indexLama);
                modelToko.tambahKue(kueGabungan);

                pesanStatus = "Stok kue \"" + kueGabungan.getNama() + "\" ditambahkan ke data lama (total: "
                        + kueGabungan.getStok() + " pcs).";
            } else {
                modelToko.tambahKue(kueInput);
                pesanStatus = "Kue \"" + kueInput.getNama() + "\" berhasil ditambahkan.";
            }

            refreshDaftarKue();
            isiSemuaComboBox();
            handleResetForm();
            perbaruiStatus(pesanStatus);
        } catch (NumberFormatException e) {
            DialogHelper.tampilkanAlert(
                    AlertType.ERROR,
                    "Format Angka Salah",
                    "Pastikan Harga Dasar dan Jumlah Pcs diisi angka yang valid."
            );
        } catch (IllegalArgumentException e) {
            DialogHelper.tampilkanAlert(
                    AlertType.WARNING,
                    "Validasi Input",
                    e.getMessage()
            );
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(
                    AlertType.ERROR,
                    "Gagal Menambahkan Kue",
                    e.getMessage()
            );
        }
    }

    private int cariIndexKueByNama(SmartBakeryStore modelToko, String namaKue) {
        if (modelToko == null || namaKue == null || namaKue.isBlank()) {
            return -1;
        }
        List<Kue> daftar = modelToko.getDaftarKue();
        for (int i = 0; i < daftar.size(); i++) {
            Kue k = daftar.get(i);
            if (k != null && k.getNama() != null && k.getNama().equalsIgnoreCase(namaKue.trim())) {
                return i;
            }
        }
        return -1;
    }

    private Kue buatSalinanKueDenganStok(Kue kueLama, Kue kueInput, double hargaBaru, int totalStokBaru) {
        String namaFinal = (kueLama.getNama() != null && !kueLama.getNama().isBlank())
                ? kueLama.getNama()
                : kueInput.getNama();

        Kue hasil;
        if (kueLama instanceof KueBasah) {
            hasil = new KueBasah(namaFinal, hargaBaru, totalStokBaru);
        } else if (kueLama instanceof KueTart) {
            hasil = new KueTart(namaFinal, hargaBaru, totalStokBaru);
        } else if (kueLama instanceof KueTradisional) {
            hasil = new KueTradisional(namaFinal, hargaBaru, totalStokBaru);
        } else {
            hasil = new KueKering(namaFinal, hargaBaru, totalStokBaru);
        }

        String kategoriFinal = (kueInput.getKategori() != null && !kueInput.getKategori().isBlank())
                ? kueInput.getKategori()
                : kueLama.getKategori();
        hasil.setKategori(kategoriFinal);

        LocalDate tanggalFinal = (kueInput.getTanggalMasuk() != null)
                ? kueInput.getTanggalMasuk()
                : kueLama.getTanggalMasuk();
        hasil.setTanggalMasuk(tanggalFinal);

        String catatanFinal = (kueInput.getCatatan() != null && !kueInput.getCatatan().isBlank())
                ? kueInput.getCatatan()
                : kueLama.getCatatan();
        hasil.setCatatan(catatanFinal);

        hasil.setTersedia(totalStokBaru > 0 && kueInput.isTersedia());
        return hasil;
    }

    @FXML
    private void handleAksiKue(ActionEvent event) {
        Object source = (event != null) ? event.getSource() : null;
        if (source == btnTambahKue) {
            handleTambahKue();
            return;
        }
        if (source == btnResetForm) {
            handleResetForm();
            return;
        }

        ListView<Kue> targetList = getListViewAktif();
        Kue terpilih = (targetList != null) ? targetList.getSelectionModel().getSelectedItem() : null;
        if (terpilih == null) {
            DialogHelper.tampilkanAlert(
                    AlertType.WARNING,
                    "Belum Ada Pilihan",
                    "Silakan pilih kue pada daftar etalase terlebih dahulu."
            );
            return;
        }
        tampilkanDetailKue(terpilih);
    }

    @FXML
    private void handleAksiKue() {
        handleTambahKue();
    }

    @FXML
    public void handleProsesBeli() {
        SmartBakeryStore modelToko = pastikanTokoSiap();
        isiSemuaComboBox();

        Pelanggan pelanggan = ambilPelangganTerpilih();
        String namaKueAwal = ambilNamaKueAwal();
        int jumlahAwal = ambilJumlahBeliInput();
        LocalDate tanggal = (dpTanggalTransaksi != null && dpTanggalTransaksi.getValue() != null)
                ? dpTanggalTransaksi.getValue()
                : LocalDate.now();

        List<EntriKeranjang> hasilKeranjang =
                bukaDialogKeranjangMultiKue(pelanggan.getNama(), namaKueAwal, jumlahAwal);
        if (hasilKeranjang == null || hasilKeranjang.isEmpty()) {
            return;
        }

        List<TransaksiPembelian.ItemTransaksi> itemsDibeli = new ArrayList<>();
        Map<String, String> ringkasanKemasanItem = new LinkedHashMap<>();
        int totalPcs = 0;
        double totalHargaKue = 0.0;
        double totalBiayaBox = 0.0;
        double totalDiskon = 0.0;
        double totalBayarAkhir = 0.0;

        for (EntriKeranjang entri : hasilKeranjang) {
            itemsDibeli.add(entri.itemTransaksi());
            totalPcs += entri.qty();
            totalHargaKue += entri.subtotalKue();
            totalBiayaBox += entri.biayaBox();
            totalDiskon += entri.diskonRupiah();
            totalBayarAkhir += entri.totalBayarItem();

            String kunci = entri.namaKue() + " [" + entri.kemasan() + "]";
            ringkasanKemasanItem.merge(kunci, entri.qty() + " pcs", (a, b) -> a + " + " + b);
        }

        String kemasanRingkas = (ringkasanKemasanItem.size() == 1)
                ? hasilKeranjang.get(0).kemasan()
                : "Beragam (" + String.join(", ", ringkasanKemasanItem.entrySet().stream()
                        .map(e -> e.getKey() + ": " + e.getValue())
                        .toList()) + ")";

        try {
            modelToko.prosesPembelianMultiKue(
                    pelanggan, itemsDibeli, tanggal, kemasanRingkas
            );
            int jumlahDihapusHabis = hapusKueHabisStok(modelToko);

            catatanLogSinkron(
                    pelanggan.getNama(),
                    tanggal,
                    totalPcs,
                    totalHargaKue,
                    totalBiayaBox,
                    totalDiskon,
                    totalBayarAkhir,
                    kemasanRingkas
            );

            TextField fieldJml = getFieldJumlahBeli();
            if (fieldJml != null) {
                fieldJml.setText(String.valueOf(QTY_DEFAULT));
            }
            refreshDaftarKue();
            isiSemuaComboBox();
            refreshRiwayatTransaksi();

            String infoHabis = (jumlahDihapusHabis > 0)
                    ? "\nKeterangan Stok: " + jumlahDihapusHabis + " kue habis stok otomatis dihapus."
                    : "";

            String strukRapi = "Pelanggan       : " + pelanggan.getNama() + "\n"
                    + "Tanggal         : " + tanggal + "\n"
                    + "Total Kue       : " + totalPcs + " pcs\n"
                    + "Total Harga Kue : Rp " + Math.round(totalHargaKue) + "\n"
                    + "Biaya Box/Wadah : Rp " + Math.round(totalBiayaBox) + "\n"
                    + "Diskon          : Rp " + Math.round(totalDiskon) + "\n"
                    + "----------------------------------------\n"
                    + "Total Bayar     : Rp " + Math.round(totalBayarAkhir) + "\n"
                    + "Kemasan         : " + kemasanRingkas
                    + infoHabis;

            perbaruiStatus("Total Bayar: Rp " + Math.round(totalBayarAkhir)
                    + " (Kue: Rp " + Math.round(totalHargaKue)
                    + " + Box: Rp " + Math.round(totalBiayaBox)
                    + " - Diskon: Rp " + Math.round(totalDiskon) + ")");

            DialogHelper.tampilkanAlert(
                    AlertType.INFORMATION,
                    "Pembelian Berhasil",
                    "Ringkasan Struk Pembelian",
                    strukRapi
            );
        } catch (IllegalArgumentException | IllegalStateException e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Transaksi Ditolak", e.getMessage());
        } catch (IOException e) {
            DialogHelper.tampilkanAlert(
                    AlertType.ERROR,
                    "Gagal Menulis Log",
                    "Tidak dapat menulis ke berkas log: " + e.getMessage()
            );
        }
    }

    private void catatanLogSinkron(
            String namaPelanggan,
            LocalDate tanggal,
            int totalPcs,
            double totalHargaKue,
            double totalBiayaBox,
            double totalDiskon,
            double totalBayarAkhir,
            String kemasanRingkas
    ) throws IOException {
        Path berkasLog = Path.of(SmartBakeryStore.DEFAULT_FILE_LOG);
        String waktuSekarang = LocalDateTime.now().format(FORMAT_WAKTU_LOG);
        String barisRingkasan = "[" + waktuSekarang + "] Tgl: " + tanggal
                + " | Pelanggan: " + namaPelanggan
                + " | Qty: " + totalPcs + " pcs"
                + " | Harga Kue: Rp " + Math.round(totalHargaKue)
                + " | Box: Rp " + Math.round(totalBiayaBox)
                + " | Diskon: Rp " + Math.round(totalDiskon)
                + " | Total Bayar: Rp " + Math.round(totalBayarAkhir)
                + " | Kemasan: " + kemasanRingkas
                + System.lineSeparator();

        Files.writeString(
                berkasLog,
                barisRingkasan,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
        );
    }

    private int hapusKueHabisStok(SmartBakeryStore modelToko) {
        if (modelToko == null) {
            return 0;
        }
        List<Kue> semuaKue = modelToko.getDaftarKue();
        int dihapus = 0;
        for (int i = semuaKue.size() - 1; i >= 0; i--) {
            Kue k = semuaKue.get(i);
            if (k != null && k.getStok() <= 0) {
                modelToko.hapusKue(i);
                dihapus++;
            }
        }
        return dihapus;
    }

    @FXML
    public void handleMuatLog() {
        refreshRiwayatTransaksi();
        perbaruiStatus("Log transaksi dimuat ulang dari " + SmartBakeryStore.DEFAULT_FILE_LOG + ".");
    }

    @FXML
    private void handleAksiPelanggan(ActionEvent event) {
        Object source = (event != null) ? event.getSource() : null;
        if (source == btnResetPelanggan) {
            bersihkanFormPelanggan();
            perbaruiStatus("Form pelanggan direset.");
            return;
        }
        handleTambahPelanggan();
    }

    @FXML
    private void handleLiveSearch(KeyEvent event) {
        handleLiveSearch();
    }

    @FXML
    private void handleLiveSearch() {
        ListView<Kue> targetList = getListViewAktif();
        if (this.toko == null || targetList == null) {
            return;
        }
        String keyword = getTeksPencarianAktif().toLowerCase();

        daftarKueObservable.clear();
        for (Kue k : this.toko.getDaftarKue()) {
            if (keyword.isEmpty() || (k.getNama() != null && k.getNama().toLowerCase().contains(keyword))) {
                daftarKueObservable.add(k);
            }
        }
        perbaruiRingkasan();
    }

    @FXML
    private void handleCariExactKue() {
        handleCariNama();
    }

    @FXML
    private void handleKlikDaftarKue(MouseEvent event) {
        ListView<Kue> targetList = getListViewAktif();
        if (targetList == null) {
            return;
        }
        Kue terpilih = targetList.getSelectionModel().getSelectedItem();
        if (terpilih == null) {
            return;
        }

        perbaruiStatus("Dipilih: " + terpilih.getNama());
        if (event != null && event.getClickCount() >= 2) {
            tampilkanDetailKue(terpilih);
        }
    }

    @FXML
    private void handleLihatDetail() {
        ListView<Kue> targetList = getListViewAktif();
        Kue terpilih = (targetList != null) ? targetList.getSelectionModel().getSelectedItem() : null;
        if (terpilih == null) {
            DialogHelper.tampilkanAlert(
                    AlertType.WARNING,
                    "Belum Ada Pilihan",
                    "Silakan pilih kue pada daftar etalase terlebih dahulu."
            );
            return;
        }
        tampilkanDetailKue(terpilih);
    }

    @FXML
    private void handleKeyFormKue(KeyEvent event) {
        if (event != null && event.getCode() == KeyCode.ESCAPE) {
            handleResetForm();
            perbaruiStatus("Form kue direset (ESC).");
        }
    }

    @FXML
    private void handleKeyFormPelanggan(KeyEvent event) {
        if (event != null && event.getCode() == KeyCode.ESCAPE) {
            bersihkanFormPelanggan();
            perbaruiStatus("Form pelanggan direset (ESC).");
        }
    }

    @FXML
    private void handlePilihJenis() {
        String jenisTerpilih = "Kue Kering";
        if (rbKueBasah != null && rbKueBasah.isSelected()) {
            jenisTerpilih = "Kue Basah";
        } else if (rbKueTart != null && rbKueTart.isSelected()) {
            jenisTerpilih = "Kue Tart";
        } else if (rbKueTradisional != null && rbKueTradisional.isSelected()) {
            jenisTerpilih = "Kue Tradisional";
        }
        perbaruiStatus("Jenis kue dipilih: " + jenisTerpilih);
    }

    @FXML
    public void handleUbahNamaToko() {
        SmartBakeryStore modelToko = pastikanTokoSiap();
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Ubah Nama Toko",
                "Perbarui Nama Toko Bakery",
                "Masukkan nama toko baru:",
                modelToko.getNamaToko()
        );
        hasil.ifPresent(namaBaru -> {
            try {
                modelToko.setNamaToko(namaBaru);
                perbaruiLabelToko();
                perbaruiStatus("Nama toko diubah menjadi \"" + modelToko.getNamaToko() + "\".");
            } catch (IllegalArgumentException e) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Nama Tidak Valid", e.getMessage());
            }
        });
    }

    @FXML
    public void handleSimpanData() {
        SmartBakeryStore modelToko = pastikanTokoSiap();
        try {
            modelToko.simpanDataKeFile();
            perbaruiStatus("Data berhasil disimpan ke " + SmartBakeryStore.DEFAULT_FILE_DATABASE + ".");
            DialogHelper.tampilkanAlert(
                    AlertType.INFORMATION,
                    "Simpan Data",
                    "Penyimpanan Berhasil",
                    "Seluruh data kue & pelanggan telah disimpan ke " + SmartBakeryStore.DEFAULT_FILE_DATABASE + "."
            );
        } catch (IOException e) {
            DialogHelper.tampilkanAlert(
                    AlertType.ERROR,
                    "Gagal Menyimpan Data",
                    "Terjadi kesalahan saat menyimpan berkas: " + e.getMessage()
            );
        }
    }

    @FXML
    public void handleLogout() {
        boolean setuju = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Logout",
                "Keluar dari Aplikasi?",
                "Pastikan data sudah disimpan sebelum keluar."
        );
        if (setuju) {
            Platform.exit();
        }
    }

    @FXML
    public void handleCariNama() {
        SmartBakeryStore modelToko = pastikanTokoSiap();
        String keyword = getTeksPencarianAktif();
        if (keyword.isEmpty()) {
            Optional<String> input = DialogHelper.tampilkanInputTeks(
                    "Cari Kue",
                    "Pencarian Kue di Etalase",
                    "Masukkan nama kue:",
                    ""
            );
            if (input.isEmpty() || input.get().trim().isEmpty()) {
                return;
            }
            keyword = input.get().trim();
        }

        try {
            Kue ditemukan = modelToko.cariKueEksak(keyword);
            DialogHelper.tampilkanAlert(
                    AlertType.INFORMATION,
                    "Hasil Pencarian Kue",
                    "Kue Ditemukan",
                    ditemukan.getInfoTeks() + "\nKemasan: " + ditemukan.getJenisKemasan()
            );
        } catch (ProdukKueTidakDitemukanException e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Pencarian Gagal", e.getMessage());
        }
    }

    @FXML
    public void handlePilihKemasan() {
        Optional<String> pilihan = DialogHelper.tampilkanPilihan(
                "Pilih Kemasan",
                "Pilih Jenis Kemasan Kue",
                "Kemasan:",
                kemasanTerpilih,
                OPSI_KEMASAN
        );
        pilihan.ifPresent(kemasan -> {
            kemasanTerpilih = kemasan;
            perbaruiStatus("Kemasan dipilih: " + kemasanTerpilih
                    + " (Rp " + Math.round(ambilTarifBox(kemasanTerpilih)) + "/box)");
        });
    }

    @FXML
    private void handleHapusKue() {
        handleHapusTerpilih();
    }

    @FXML
    public void handleHapusTerpilih() {
        ListView<Kue> targetList = getListViewAktif();
        if (this.toko == null || targetList == null) {
            return;
        }
        int index = targetList.getSelectionModel().getSelectedIndex();
        if (index < 0) {
            DialogHelper.tampilkanAlert(
                    AlertType.WARNING,
                    "Belum Ada Pilihan",
                    "Silakan pilih salah satu kue pada daftar etalase terlebih dahulu."
            );
            return;
        }

        boolean yakin = DialogHelper.tampilkanKonfirmasi(
                "Konfirmasi Hapus",
                "Hapus Kue Terpilih?",
                "Apakah Anda yakin ingin menghapus kue ini dari etalase?"
        );
        if (yakin) {
            try {
                this.toko.hapusKue(index);
                refreshDaftarKue();
                isiSemuaComboBox();
                perbaruiStatus("Kue terpilih berhasil dihapus dari etalase.");
            } catch (IndexOutOfBoundsException e) {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Menghapus Kue", e.getMessage());
            }
        }
    }

    @FXML
    public void handleTambahPelanggan() {
        SmartBakeryStore modelToko = pastikanTokoSiap();

        TextField fId = getFieldIdPelanggan();
        TextField fNama = getFieldNamaPelanggan();
        TextField fEmail = getFieldEmailPelanggan();

        String id = (fId != null && fId.getText() != null) ? fId.getText().trim() : "";
        String nama = (fNama != null && fNama.getText() != null) ? fNama.getText().trim() : "";
        String email = (fEmail != null && fEmail.getText() != null && !fEmail.getText().isBlank())
                ? fEmail.getText().trim()
                : "-";

        try {
            Pelanggan p = new Pelanggan(id, nama, email);
            modelToko.tambahPelanggan(p);

            bersihkanFormPelanggan();
            refreshDaftarPelanggan();
            isiSemuaComboBox();
            perbaruiRingkasan();
            perbaruiStatus("Pelanggan \"" + p.getNama() + "\" berhasil ditambahkan.");
        } catch (IllegalArgumentException e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Pelanggan", e.getMessage());
        }
    }

    @FXML
    public void handleCariPelanggan() {
        SmartBakeryStore modelToko = pastikanTokoSiap();
        String kunci = (txtCariPelanggan != null && txtCariPelanggan.getText() != null)
                ? txtCariPelanggan.getText().trim()
                : "";
        Pelanggan hasil = modelToko.cariPelangganByIdAtauNama(kunci);
        String pesan = (hasil != null)
                ? "Ditemukan: " + hasil.getIdPelanggan() + " - " + hasil.getNama() + " (" + hasil.getEmail() + ")"
                : "Pelanggan dengan kata kunci \"" + kunci + "\" tidak ditemukan.";

        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Cari Pelanggan", "Hasil Pencarian Pelanggan", pesan);
    }

    @FXML
    private void handleRefreshRiwayat() {
        refreshRiwayatTransaksi();
        perbaruiStatus("Riwayat transaksi diperbarui.");
    }

    @FXML
    public void handleResetForm() {
        TextField fieldNama = getFieldNamaKue();
        TextField fieldHarga = getFieldHargaDasar();
        TextField fieldJumlah = getFieldJumlahPcs();
        CheckBox chkAktif = getCheckBoxTersedia();

        if (fieldNama != null) fieldNama.clear();
        if (fieldHarga != null) fieldHarga.clear();
        if (fieldJumlah != null) fieldJumlah.clear();
        if (txtCatatanVarian != null) txtCatatanVarian.clear();
        if (taCatatanKue != null) taCatatanKue.clear();
        if (rbKueKering != null) rbKueKering.setSelected(true);
        isiSemuaComboBox();
        if (dpTanggalMasuk != null) dpTanggalMasuk.setValue(LocalDate.now());
        if (chkAktif != null) chkAktif.setSelected(true);
    }

    private SmartBakeryStore pastikanTokoSiap() {
        if (this.toko == null) {
            this.toko = new SmartBakeryStore(NAMA_TOKO_DEFAULT);
        }
        return this.toko;
    }

    private void pasangListenerTampilan() {
        if (cmbPilihKueBeli != null) {
            cmbPilihKueBeli.valueProperty().addListener((obs, lama, baru) -> {
                if (baru != null && !baru.isBlank()) {
                    perbaruiStatus("Kue dipilih untuk transaksi: " + baru);
                }
            });
        }
        if (cmbPilihPelangganBeli != null) {
            cmbPilihPelangganBeli.valueProperty().addListener((obs, lama, baru) -> {
                if (baru != null && !baru.isBlank()) {
                    perbaruiStatus("Pelanggan dipilih: " + baru);
                }
            });
        }
    }

    private void sinkronkanSemuaKomponen() {
        perbaruiLabelToko();
        isiSemuaComboBox();
        refreshDaftarKue();
        refreshDaftarPelanggan();
        refreshRiwayatTransaksi();
        perbaruiRingkasan();
    }

    private void perbaruiLabelToko() {
        SmartBakeryStore modelToko = pastikanTokoSiap();
        if (lblNamaToko != null) {
            lblNamaToko.setText(modelToko.getNamaToko());
        }
    }

    private void perbaruiStatus(String pesan) {
        if (lblStatus != null) {
            lblStatus.setText(pesan);
        }
    }

    private void perbaruiRingkasan() {
        SmartBakeryStore modelToko = pastikanTokoSiap();
        int jmlKue = modelToko.getJumlahKue();
        int jmlPelanggan = modelToko.getJumlahPelanggan();

        if (lblTotalKue != null) {
            lblTotalKue.setText("Total Kue: " + jmlKue);
        }
        if (lblTotalPelanggan != null) {
            lblTotalPelanggan.setText("Total Pelanggan: " + jmlPelanggan);
        }
        if (lblRingkasan != null) {
            lblRingkasan.setText("Kue: " + jmlKue + " | Pelanggan: " + jmlPelanggan);
        }
    }

    private void refreshDaftarKue() {
        SmartBakeryStore modelToko = pastikanTokoSiap();
        String keyword = getTeksPencarianAktif().toLowerCase();
        daftarKueObservable.clear();
        for (Kue k : modelToko.getDaftarKue()) {
            if (keyword.isEmpty() || (k.getNama() != null && k.getNama().toLowerCase().contains(keyword))) {
                daftarKueObservable.add(k);
            }
        }
        perbaruiRingkasan();
    }

    private void refreshDaftarPelanggan() {
        SmartBakeryStore modelToko = pastikanTokoSiap();
        daftarPelangganObservable.clear();
        for (Pelanggan p : modelToko.getSemuaPelangganList()) {
            daftarPelangganObservable.add(p.getIdPelanggan() + " - " + p.getNama() + " (" + p.getEmail() + ")");
        }
        perbaruiRingkasan();
    }

    private void refreshRiwayatTransaksi() {
        SmartBakeryStore modelToko = pastikanTokoSiap();
        String riwayat = modelToko.getRiwayatTransaksiTeks();
        Path berkasLog = Path.of(SmartBakeryStore.DEFAULT_FILE_LOG);
        if (Files.exists(berkasLog)) {
            try {
                riwayat = Files.readString(berkasLog, StandardCharsets.UTF_8);
            } catch (IOException ignored) {
                // Gunakan fallback riwayat dari model jika berkas tidak dapat dibaca
            }
        }
        if (taLogTransaksi != null) {
            taLogTransaksi.setText(riwayat);
        }
        if (txtAreaRiwayat != null) {
            txtAreaRiwayat.setText(riwayat);
        }
    }

    private void isiSemuaComboBox() {
        ComboBox<String> katBox = (cmbKategori != null) ? cmbKategori : cbKategori;
        if (katBox != null && katBox.getItems().isEmpty()) {
            katBox.getItems().addAll(OPSI_KATEGORI);
        }

        List<String> namaKueList = ambilDaftarNamaKue();
        if (cmbPilihKueBeli != null) {
            String pilihanLama = cmbPilihKueBeli.getValue();
            cmbPilihKueBeli.getItems().setAll(namaKueList);
            if (pilihanLama != null && namaKueList.contains(pilihanLama)) {
                cmbPilihKueBeli.setValue(pilihanLama);
            } else if (!namaKueList.isEmpty()) {
                cmbPilihKueBeli.setValue(namaKueList.get(0));
            }
        }

        if (cmbPilihPelangganBeli != null) {
            String pilihanLama = cmbPilihPelangganBeli.getValue();
            List<String> opsiPelanggan = new ArrayList<>();
            for (Pelanggan p : pastikanTokoSiap().getSemuaPelangganList()) {
                opsiPelanggan.add(p.getIdPelanggan() + " - " + p.getNama());
            }
            cmbPilihPelangganBeli.getItems().setAll(opsiPelanggan);
            if (pilihanLama != null && opsiPelanggan.contains(pilihanLama)) {
                cmbPilihPelangganBeli.setValue(pilihanLama);
            } else if (!opsiPelanggan.isEmpty()) {
                cmbPilihPelangganBeli.setValue(opsiPelanggan.get(0));
            }
        }
    }

    private List<String> ambilDaftarNamaKue() {
        List<String> hasil = new ArrayList<>();
        for (Kue k : pastikanTokoSiap().getDaftarKue()) {
            if (k.getNama() != null && !k.getNama().isBlank()) {
                hasil.add(k.getNama());
            }
        }
        return hasil;
    }

    private Kue ekstrakKueDariForm() {
        TextField fieldNama = getFieldNamaKue();
        TextField fieldHarga = getFieldHargaDasar();
        TextField fieldJumlah = getFieldJumlahPcs();

        String nama = (fieldNama != null && fieldNama.getText() != null)
                ? fieldNama.getText().trim()
                : "";
        String hargaText = (fieldHarga != null && fieldHarga.getText() != null)
                ? fieldHarga.getText().trim().replaceAll("[^0-9.]", "")
                : "";
        String stokText = (fieldJumlah != null && fieldJumlah.getText() != null)
                ? fieldJumlah.getText().trim().replaceAll("[^0-9-]", "")
                : "";

        if (hargaText.isEmpty() || stokText.isEmpty()) {
            throw new NumberFormatException("Harga dasar atau jumlah stok kosong.");
        }

        double hargaDasar = Double.parseDouble(hargaText);
        int jumlahPcs = Integer.parseInt(stokText);

        Kue kueBaru;
        if (rbKueBasah != null && rbKueBasah.isSelected()) {
            kueBaru = new KueBasah(nama, hargaDasar, jumlahPcs);
        } else if (rbKueTart != null && rbKueTart.isSelected()) {
            kueBaru = new KueTart(nama, hargaDasar, jumlahPcs);
        } else if (rbKueTradisional != null && rbKueTradisional.isSelected()) {
            kueBaru = new KueTradisional(nama, hargaDasar, jumlahPcs);
        } else {
            kueBaru = new KueKering(nama, hargaDasar, jumlahPcs);
        }

        kueBaru.setKategori(getKategoriTerpilih());
        if (dpTanggalMasuk != null) {
            kueBaru.setTanggalMasuk(dpTanggalMasuk.getValue());
        }
        if (txtCatatanVarian != null && txtCatatanVarian.getText() != null) {
            kueBaru.setCatatan(txtCatatanVarian.getText().trim());
        } else if (taCatatanKue != null && taCatatanKue.getText() != null) {
            kueBaru.setCatatan(taCatatanKue.getText().trim());
        }
        CheckBox chkAktif = getCheckBoxTersedia();
        kueBaru.setTersedia(chkAktif == null || chkAktif.isSelected());
        return kueBaru;
    }

    private Pelanggan ambilPelangganTerpilih() {
        String terpilih = (cmbPilihPelangganBeli != null) ? cmbPilihPelangganBeli.getValue() : null;
        if (terpilih != null && !terpilih.isBlank()) {
            String kunci = terpilih.contains(" - ") ? terpilih.split(" - ", 2)[0].trim() : terpilih.trim();
            Pelanggan ditemukan = pastikanTokoSiap().cariPelangganByIdAtauNama(kunci);
            if (ditemukan != null) {
                return ditemukan;
            }
        }
        return new Pelanggan(PELANGGAN_UMUM_ID, PELANGGAN_UMUM_NAMA);
    }

    private String ambilNamaKueAwal() {
        if (cmbPilihKueBeli != null && cmbPilihKueBeli.getValue() != null && !cmbPilihKueBeli.getValue().isBlank()) {
            return cmbPilihKueBeli.getValue().trim();
        }
        ListView<Kue> listAktif = getListViewAktif();
        if (listAktif != null && listAktif.getSelectionModel().getSelectedItem() != null) {
            return listAktif.getSelectionModel().getSelectedItem().getNama();
        }
        List<String> daftar = ambilDaftarNamaKue();
        return daftar.isEmpty() ? "" : daftar.get(0);
    }

    private int ambilJumlahBeliInput() {
        TextField fieldJml = getFieldJumlahBeli();
        if (fieldJml == null || fieldJml.getText() == null) {
            return QTY_DEFAULT;
        }
        String angka = fieldJml.getText().trim().replaceAll("[^0-9]", "");
        if (angka.isEmpty()) {
            return QTY_DEFAULT;
        }
        try {
            return Math.max(QTY_DEFAULT, Integer.parseInt(angka));
        } catch (NumberFormatException e) {
            return QTY_DEFAULT;
        }
    }

    private List<EntriKeranjang> bukaDialogKeranjangMultiKue(
            String namaPelanggan, String namaKueAwal, int qtyAwal) {

        Dialog<List<EntriKeranjang>> dialog = new Dialog<>();
        dialog.setTitle("Transaksi Multi-Kue - " + namaPelanggan);
        dialog.setHeaderText("Pilih Kue & Box/Kemasan (1x Biaya per Box) untuk: " + namaPelanggan
                + "\nTarif Box: Mika Kecil (Rp 5.000), Kardus Sedang (Rp 7.500), Hampers (Rp 15.000), Bungkus (Rp 2.000)"
                + "\nDiskon Jumlah: >=5 pcs (2%), >=10 pcs (5%)");

        ButtonType btnBayar = new ButtonType("Bayar & Catat", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnBayar, ButtonType.CANCEL);

        ObservableList<String> daftarKue = FXCollections.observableArrayList(ambilDaftarNamaKue());
        ObservableList<EntriKeranjang> keranjang = FXCollections.observableArrayList();
        ObservableList<String> tampilanKeranjang = FXCollections.observableArrayList();

        ComboBox<String> cbKue = new ComboBox<>(daftarKue);
        if (!daftarKue.isEmpty()) {
            cbKue.setValue(daftarKue.contains(namaKueAwal) ? namaKueAwal : daftarKue.get(0));
        }
        cbKue.setPrefWidth(190);

        TextField tfQty = new TextField(String.valueOf(Math.max(QTY_DEFAULT, qtyAwal)));
        tfQty.setPrefWidth(65);

        ComboBox<String> cbKemasanItem = new ComboBox<>(FXCollections.observableArrayList(OPSI_KEMASAN));
        cbKemasanItem.setValue(kemasanTerpilih);
        cbKemasanItem.setPrefWidth(185);

        Label lblRingkasanKeranjang = new Label();

        Runnable segarkanPreview = () -> {
            tampilanKeranjang.clear();
            int totalQty = 0;
            double totalKue = 0.0;
            double totalBox = 0.0;
            double totalDiskon = 0.0;
            double totalBayar = 0.0;

            for (EntriKeranjang entri : keranjang) {
                totalQty += entri.qty();
                totalKue += entri.subtotalKue();
                totalBox += entri.biayaBox();
                totalDiskon += entri.diskonRupiah();
                totalBayar += entri.totalBayarItem();

                tampilanKeranjang.add(entri.namaKue()
                        + " (" + entri.qty() + " pcs) | Kemasan: " + entri.kemasan()
                        + " (Box: Rp " + Math.round(entri.biayaBox()) + ")"
                        + " | Kue: Rp " + Math.round(entri.subtotalKue())
                        + " | Diskon: Rp " + Math.round(entri.diskonRupiah())
                        + " | Bayar: Rp " + Math.round(entri.totalBayarItem()));
            }

            lblRingkasanKeranjang.setText("Total (" + totalQty + " pcs) -> "
                    + "Harga Kue: Rp " + Math.round(totalKue)
                    + " | Box: Rp " + Math.round(totalBox)
                    + " | Diskon: Rp " + Math.round(totalDiskon)
                    + " | Total Bayar: Rp " + Math.round(totalBayar));
        };

        Runnable tambahAtauGabungItem = () -> {
            String kDipilih = cbKue.getValue();
            if (kDipilih == null || kDipilih.isBlank()) {
                return;
            }
            String kemasanDipilih = (cbKemasanItem.getValue() != null && !cbKemasanItem.getValue().isBlank())
                    ? cbKemasanItem.getValue().trim()
                    : kemasanTerpilih;

            int q;
            try {
                String angka = tfQty.getText().trim().replaceAll("[^0-9]", "");
                q = angka.isEmpty() ? QTY_DEFAULT : Integer.parseInt(angka);
                if (q <= 0) {
                    DialogHelper.tampilkanAlert(AlertType.WARNING, "Jumlah Tidak Valid", "Jumlah kue harus > 0.");
                    return;
                }
            } catch (NumberFormatException ex) {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Format Angka Salah", "Jumlah kue harus berupa angka.");
                return;
            }

            boolean digabung = false;
            for (int i = 0; i < keranjang.size(); i++) {
                EntriKeranjang lama = keranjang.get(i);
                if (lama.namaKue().equalsIgnoreCase(kDipilih.trim())
                        && lama.kemasan().equalsIgnoreCase(kemasanDipilih)) {
                    int qtyBaru = lama.qty() + q;
                    keranjang.set(i, buatEntriKeranjang(lama.namaKue(), kemasanDipilih, qtyBaru));
                    digabung = true;
                    break;
                }
            }
            if (!digabung) {
                keranjang.add(buatEntriKeranjang(kDipilih.trim(), kemasanDipilih, q));
            }
            kemasanTerpilih = kemasanDipilih;
            tfQty.setText(String.valueOf(QTY_DEFAULT));
            segarkanPreview.run();
        };

        if (!daftarKue.isEmpty()) {
            tambahAtauGabungItem.run();
        }

        Button btnTambahKeKeranjang = new Button("+ Tambah Kue");
        btnTambahKeKeranjang.setOnAction(e -> tambahAtauGabungItem.run());

        Button btnHapusItem = new Button("Hapus Item");
        ListView<String> lvKeranjang = new ListView<>(tampilanKeranjang);
        lvKeranjang.setPrefHeight(160);

        btnHapusItem.setOnAction(e -> {
            int idx = lvKeranjang.getSelectionModel().getSelectedIndex();
            if (idx >= 0) {
                keranjang.remove(idx);
                segarkanPreview.run();
            }
        });

        GridPane formTambah = new GridPane();
        formTambah.setHgap(8);
        formTambah.setVgap(8);
        formTambah.add(new Label("Kue:"), 0, 0);
        formTambah.add(cbKue, 1, 0);
        formTambah.add(new Label("Kemasan:"), 2, 0);
        formTambah.add(cbKemasanItem, 3, 0);
        formTambah.add(new Label("Qty:"), 4, 0);
        formTambah.add(tfQty, 5, 0);

        HBox tombolAksi = new HBox(8, btnTambahKeKeranjang, btnHapusItem);

        VBox konten = new VBox(
                10,
                formTambah,
                tombolAksi,
                new Label("Rincian Item Keranjang:"),
                lvKeranjang,
                lblRingkasanKeranjang
        );
        konten.setPadding(new Insets(12));
        dialog.getDialogPane().setContent(konten);

        dialog.setResultConverter(buttonType -> {
            if (buttonType == btnBayar && !keranjang.isEmpty()) {
                return new ArrayList<>(keranjang);
            }
            return null;
        });

        return dialog.showAndWait().orElse(null);
    }

    private EntriKeranjang buatEntriKeranjang(String namaKue, String kemasan, int qty) {
        SmartBakeryStore modelToko = pastikanTokoSiap();
        Kue kue = cariObjekKueByNama(namaKue);
        if (kue == null && !modelToko.getDaftarKue().isEmpty()) {
            kue = modelToko.getDaftarKue().get(0);
        }
        String namaFinal = (kue != null && kue.getNama() != null) ? kue.getNama() : namaKue;
        double hargaSatuanKue = ambilHargaSatuanKueMurni(kue);
        double subtotalKue = hargaSatuanKue * qty;
        double biayaBox = ambilTarifBox(kemasan);

        double persenDiskon = 0.0;
        if (qty >= BATAS_DISKON_TIER_2) {
            persenDiskon = PERSEN_DISKON_TIER_2;
        } else if (qty >= BATAS_DISKON_TIER_1) {
            persenDiskon = PERSEN_DISKON_TIER_1;
        }

        double diskonRupiah = Math.min(subtotalKue, subtotalKue * persenDiskon);
        double totalBayarItem = Math.max(0.0, subtotalKue + biayaBox - diskonRupiah);
        double diskonPerUnit = (qty > 0) ? (diskonRupiah / qty) : 0.0;

        TransaksiPembelian.ItemTransaksi item =
                new TransaksiPembelian.ItemTransaksi(namaFinal, qty, hargaSatuanKue, diskonPerUnit);

        return new EntriKeranjang(
                namaFinal,
                kemasan,
                qty,
                subtotalKue,
                biayaBox,
                diskonRupiah,
                totalBayarItem,
                item
        );
    }

    private Kue cariObjekKueByNama(String namaKue) {
        if (namaKue == null || namaKue.isBlank()) {
            return null;
        }
        for (Kue k : pastikanTokoSiap().getDaftarKue()) {
            if (k.getNama() != null && k.getNama().equalsIgnoreCase(namaKue.trim())) {
                return k;
            }
        }
        return null;
    }

    private double ambilHargaSatuanKueMurni(Kue kue) {
        if (kue == null) {
            return HARGA_CADANGAN;
        }
        if (kue.getHargaDasar() > 0) {
            return kue.getHargaDasar();
        }
        double hargaHitung = kue.hitungHarga();
        return (hargaHitung > 0) ? hargaHitung : HARGA_CADANGAN;
    }

    private double ambilTarifBox(String kemasan) {
        if (kemasan == null || kemasan.isBlank()) {
            return 0.0;
        }
        return TARIF_KEMASAN_PER_BOX.getOrDefault(kemasan.trim(), 0.0);
    }

    private void tampilkanDetailKue(Kue kue) {
        String info = kue.getInfoTeks()
                + "\nKemasan Default: " + kue.getJenisKemasan()
                + "\nStok: " + kue.getStok()
                + "\nHarga Satuan Kue: Rp " + Math.round(ambilHargaSatuanKueMurni(kue));
        DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Detail Kue", kue.getNama(), info);
    }

    private void bersihkanFormPelanggan() {
        TextField fId = getFieldIdPelanggan();
        TextField fNama = getFieldNamaPelanggan();
        TextField fEmail = getFieldEmailPelanggan();
        if (fId != null) fId.clear();
        if (fNama != null) fNama.clear();
        if (fEmail != null) fEmail.clear();
    }

    private ListView<Kue> getListViewAktif() {
        return (lvKue != null) ? lvKue : listViewKue;
    }

    private String getTeksPencarianAktif() {
        if (tfCariKue != null && tfCariKue.getText() != null && !tfCariKue.getText().trim().isEmpty()) {
            return tfCariKue.getText().trim();
        }
        if (txtCariNama != null && txtCariNama.getText() != null) {
            return txtCariNama.getText().trim();
        }
        return "";
    }

    private String getKategoriTerpilih() {
        ComboBox<String> katBox = (cmbKategori != null) ? cmbKategori : cbKategori;
        if (katBox != null && katBox.getValue() != null && !katBox.getValue().isBlank()) {
            return katBox.getValue().trim();
        }
        return OPSI_KATEGORI.get(0);
    }

    private CheckBox getCheckBoxTersedia() {
        return (chkTersediaEtalase != null) ? chkTersediaEtalase : cbTersedia;
    }

    private TextField getFieldNamaKue() {
        return (txtNamaKue != null) ? txtNamaKue : tfNamaKue;
    }

    private TextField getFieldHargaDasar() {
        return (txtHargaDasar != null) ? txtHargaDasar : tfHargaDasar;
    }

    private TextField getFieldJumlahPcs() {
        return (txtJumlahPcs != null) ? txtJumlahPcs : tfJumlahPcs;
    }

    private TextField getFieldJumlahBeli() {
        return (txtJumlahBeli != null) ? txtJumlahBeli : tfJumlahBeli;
    }

    private TextField getFieldIdPelanggan() {
        return (txtIdPelanggan != null) ? txtIdPelanggan : tfIdPelanggan;
    }

    private TextField getFieldNamaPelanggan() {
        return (txtNamaPelanggan != null) ? txtNamaPelanggan : tfNamaPelanggan;
    }

    private TextField getFieldEmailPelanggan() {
        return (txtEmailPelanggan != null) ? txtEmailPelanggan : tfEmailPelanggan;
    }
}
