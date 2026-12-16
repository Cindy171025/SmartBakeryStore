package com.mycompany.smartbakerystore;

import javafx.application.Platform;
import javafx.beans.value.ChangeListener;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DashboardController {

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
    private String kemasanTerpilih = "Box Mika Kecil";
    private final ObservableList<Kue> daftarKueObservable = FXCollections.observableArrayList();
    private final ObservableList<String> daftarPelangganObservable = FXCollections.observableArrayList();

    private final ObservableList<String> opsiKategoriDefault = FXCollections.observableArrayList(
            "Hampers & Bingkisan",
            "Snack Box",
            "Camilan Harian",
            "Pesanan Khusus"
    );

    private static class ItemKeranjang {
        final String namaKue;
        final Kue objekKue;
        final int qty;
        final double hargaSatuan;
        final double diskonPerUnit;

        ItemKeranjang(String namaKue, Kue objekKue, int qty, double hargaSatuan, double diskonPerUnit) {
            this.namaKue = namaKue;
            this.objekKue = objekKue;
            this.qty = qty;
            this.hargaSatuan = hargaSatuan;
            this.diskonPerUnit = diskonPerUnit;
        }

        double subtotal() {
            return hargaSatuan * qty;
        }

        double totalDiskon() {
            return diskonPerUnit * qty;
        }

        double totalAkhir() {
            return Math.max(0.0, subtotal() - totalDiskon());
        }

        @Override
        public String toString() {
            return namaKue + " (" + qty + "x) - Diskon: Rp " + Math.round(totalDiskon())
                    + " | Total: Rp " + Math.round(totalAkhir());
        }
    }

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

        if (lvKue != null) {
            lvKue.setItems(daftarKueObservable);
        }
        if (listViewKue != null) {
            listViewKue.setItems(daftarKueObservable);
        }
        if (lvPelanggan != null) {
            lvPelanggan.setItems(daftarPelangganObservable);
        }

        if (this.toko == null) {
            this.toko = new SmartBakeryStore("Smart Bakery Store");
        }

        pasangListenerSceneDanTab();
        sinkronkanSemuaKomponen();
        Platform.runLater(this::sinkronkanSemuaKomponen);
    }

    public void setToko(SmartBakeryStore toko) {
        this.toko = (toko != null) ? toko : new SmartBakeryStore("Smart Bakery Store");
        sinkronkanSemuaKomponen();
        Platform.runLater(this::sinkronkanSemuaKomponen);
    }

    private void pasangListenerSceneDanTab() {
        Node anchor = getAnyNode();
        if (anchor != null) {
            ChangeListener<Scene> sceneListener = (obs, oldScene, newScene) -> {
                if (newScene != null) {
                    Platform.runLater(this::sinkronkanSemuaKomponen);
                }
            };
            anchor.sceneProperty().addListener(sceneListener);
        }

        if (btnProsesBeli != null) {
            btnProsesBeli.setOnMouseEntered(e -> isiSemuaComboBox());
        }
        if (btnTambahKue != null) {
            btnTambahKue.setOnMouseEntered(e -> isiSemuaComboBox());
        }
    }

    private Node getAnyNode() {
        if (btnTambahKue != null) return btnTambahKue;
        if (btnProsesBeli != null) return btnProsesBeli;
        if (btnDaftarPelanggan != null) return btnDaftarPelanggan;
        if (lvKue != null) return lvKue;
        if (listViewKue != null) return listViewKue;
        if (lblNamaToko != null) return lblNamaToko;
        return null;
    }

    private void sinkronkanSemuaKomponen() {
        perbaruiLabelToko();
        refreshDaftarKue();
        refreshDaftarPelanggan();
        isiSemuaComboBox();
        perbaruiRingkasan();
        refreshRiwayatTransaksi();
    }

    private Node getRootNode() {
        Node any = getAnyNode();
        if (any != null && any.getScene() != null && any.getScene().getRoot() != null) {
            return any.getScene().getRoot();
        }
        return null;
    }

    @SuppressWarnings("rawtypes")
    private List<ComboBox> kumpulkanSemuaComboBox() {
        List<ComboBox> hasil = new ArrayList<>();
        Node root = getRootNode();
        if (root != null) {
            kumpulkanNodeRekursif(root, ComboBox.class, hasil);
        }
        return hasil;
    }

    private List<String> ambilDaftarNamaKue() {
        List<String> namaList = new ArrayList<>();
        if (this.toko != null && this.toko.getDaftarKue() != null) {
            for (Kue k : this.toko.getDaftarKue()) {
                if (k != null && k.getNama() != null && !k.getNama().trim().isEmpty()) {
                    String n = k.getNama().trim();
                    if (!namaList.contains(n)) {
                        namaList.add(n);
                    }
                }
            }
        }
        for (Kue k : daftarKueObservable) {
            if (k != null && k.getNama() != null && !k.getNama().trim().isEmpty()) {
                String n = k.getNama().trim();
                if (!namaList.contains(n)) {
                    namaList.add(n);
                }
            }
        }
        if (namaList.isEmpty()) {
            namaList.add("Nastar Keju");
            namaList.add("Kue Talam");
            namaList.add("Getuk");
        }
        return namaList;
    }

    private List<String> ambilDaftarNamaPelanggan() {
        List<String> pelangganList = new ArrayList<>();
        if (this.toko != null && this.toko.getSemuaPelangganList() != null) {
            for (Pelanggan p : this.toko.getSemuaPelangganList()) {
                if (p != null && p.getNama() != null && !p.getNama().trim().isEmpty()) {
                    String n = p.getNama().trim();
                    if (!pelangganList.contains(n)) {
                        pelangganList.add(n);
                    }
                }
            }
        }
        if (pelangganList.isEmpty()) {
            pelangganList.add("Pelanggan Umum");
        }
        return pelangganList;
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private void isiSemuaComboBox() {
        List<String> namaKue = ambilDaftarNamaKue();
        List<String> namaPelanggan = ambilDaftarNamaPelanggan();

        List<ComboBox> semua = kumpulkanSemuaComboBox();
        int indexNonKategori = 0;

        for (ComboBox cb : semua) {
            if (cb == null) continue;
            cb.setDisable(false);
            cb.setEditable(false);

            String fxId = (cb.getId() != null) ? cb.getId().toLowerCase() : "";
            String prompt = (cb.getPromptText() != null) ? cb.getPromptText().toLowerCase() : "";

            if (fxId.contains("kategori") || prompt.contains("kategori") || cb == cmbKategori || cb == cbKategori) {
                ObservableList<String> items = FXCollections.observableArrayList(opsiKategoriDefault);
                cb.setItems(items);
                if (cb.getValue() == null && !items.isEmpty()) {
                    cb.getSelectionModel().selectFirst();
                }
                continue;
            }

            if (fxId.contains("pelanggan") || prompt.contains("pelanggan") || cb == cmbPilihPelangganBeli) {
                ObservableList<String> items = FXCollections.observableArrayList(namaPelanggan);
                cb.setItems(items);
                if (cb.getValue() == null && !items.isEmpty()) {
                    cb.getSelectionModel().selectFirst();
                }
                continue;
            }

            if (fxId.contains("kue") || prompt.contains("kue") || cb == cmbPilihKueBeli) {
                ObservableList<String> items = FXCollections.observableArrayList(namaKue);
                cb.setItems(items);
                if (cb.getValue() == null && !items.isEmpty()) {
                    cb.getSelectionModel().selectFirst();
                }
                continue;
            }

            if (indexNonKategori == 0) {
                ObservableList<String> items = FXCollections.observableArrayList(namaPelanggan);
                cb.setItems(items);
                if (cb.getValue() == null && !items.isEmpty()) {
                    cb.getSelectionModel().selectFirst();
                }
            } else if (indexNonKategori == 1) {
                ObservableList<String> items = FXCollections.observableArrayList(namaKue);
                cb.setItems(items);
                if (cb.getValue() == null && !items.isEmpty()) {
                    cb.getSelectionModel().selectFirst();
                }
            } else {
                ObservableList<String> items = FXCollections.observableArrayList(opsiKategoriDefault);
                cb.setItems(items);
            }
            indexNonKategori++;
        }
    }

    @SuppressWarnings("rawtypes")
    private ComboBox cariComboTransaksi(boolean untukPelanggan) {
        for (ComboBox cb : kumpulkanSemuaComboBox()) {
            String fxId = (cb.getId() != null) ? cb.getId().toLowerCase() : "";
            String prompt = (cb.getPromptText() != null) ? cb.getPromptText().toLowerCase() : "";
            if (fxId.contains("kategori") || prompt.contains("kategori")) {
                continue;
            }
            if (untukPelanggan && (fxId.contains("pelanggan") || prompt.contains("pelanggan") || cb == cmbPilihPelangganBeli)) {
                return cb;
            }
            if (!untukPelanggan && (fxId.contains("kue") || prompt.contains("kue") || cb == cmbPilihKueBeli)) {
                return cb;
            }
        }

        List<ComboBox> nonKategori = new ArrayList<>();
        for (ComboBox cb : kumpulkanSemuaComboBox()) {
            String fxId = (cb.getId() != null) ? cb.getId().toLowerCase() : "";
            String prompt = (cb.getPromptText() != null) ? cb.getPromptText().toLowerCase() : "";
            if (!fxId.contains("kategori") && !prompt.contains("kategori")) {
                nonKategori.add(cb);
            }
        }
        if (untukPelanggan && !nonKategori.isEmpty()) {
            return nonKategori.get(0);
        }
        if (!untukPelanggan && nonKategori.size() >= 2) {
            return nonKategori.get(1);
        }
        return null;
    }

    @SuppressWarnings("rawtypes")
    private String getKategoriTerpilih() {
        for (ComboBox cb : kumpulkanSemuaComboBox()) {
            String fxId = (cb.getId() != null) ? cb.getId().toLowerCase() : "";
            String prompt = (cb.getPromptText() != null) ? cb.getPromptText().toLowerCase() : "";
            if (fxId.contains("kategori") || prompt.contains("kategori") || cb == cmbKategori || cb == cbKategori) {
                Object val = cb.getValue();
                if (val != null && !val.toString().trim().isEmpty() && !val.toString().toLowerCase().startsWith("pilih ")) {
                    return val.toString().trim();
                }
            }
        }
        return "Camilan Harian";
    }

    private List<TextField> kumpulkanSemuaTextField() {
        List<TextField> semua = new ArrayList<>();
        Node root = getRootNode();
        if (root != null) {
            kumpulkanNodeRekursif(root, TextField.class, semua);
        }
        return semua;
    }

    private List<TextField> kumpulkanTextFieldFormKue() {
        List<TextField> formFields = new ArrayList<>();
        for (TextField tf : kumpulkanSemuaTextField()) {
            String fxId = (tf.getId() != null) ? tf.getId().toLowerCase() : "";
            String prompt = (tf.getPromptText() != null) ? tf.getPromptText().toLowerCase() : "";
            if (fxId.contains("cari") || prompt.contains("search") || prompt.contains("cari")) {
                continue;
            }
            if (fxId.contains("pelanggan") || fxId.contains("email") || fxId.contains("beli")) {
                continue;
            }
            formFields.add(tf);
        }
        return formFields;
    }

    private TextField cariFieldByIdAtauIndeks(String[] kataKunciId, int indeksFallback) {
        List<TextField> formFields = kumpulkanTextFieldFormKue();
        for (TextField tf : formFields) {
            String fxId = (tf.getId() != null) ? tf.getId().toLowerCase() : "";
            for (String kunci : kataKunciId) {
                if (!fxId.isEmpty() && fxId.contains(kunci)) {
                    return tf;
                }
            }
        }
        return (indeksFallback >= 0 && indeksFallback < formFields.size()) ? formFields.get(indeksFallback) : null;
    }

    private TextField getFieldIdPelanggan() {
        if (txtIdPelanggan != null) return txtIdPelanggan;
        if (tfIdPelanggan != null) return tfIdPelanggan;
        for (TextField tf : kumpulkanSemuaTextField()) {
            String fxId = (tf.getId() != null) ? tf.getId().toLowerCase() : "";
            if (fxId.contains("idpelanggan") || (fxId.contains("id") && fxId.contains("pelanggan"))) {
                return tf;
            }
        }
        return null;
    }

    private TextField getFieldNamaPelanggan() {
        if (txtNamaPelanggan != null) return txtNamaPelanggan;
        if (tfNamaPelanggan != null) return tfNamaPelanggan;
        for (TextField tf : kumpulkanSemuaTextField()) {
            String fxId = (tf.getId() != null) ? tf.getId().toLowerCase() : "";
            if (fxId.contains("namapelanggan") || (fxId.contains("nama") && fxId.contains("pelanggan"))) {
                return tf;
            }
        }
        return null;
    }

    private TextField getFieldEmailPelanggan() {
        if (txtEmailPelanggan != null) return txtEmailPelanggan;
        if (tfEmailPelanggan != null) return tfEmailPelanggan;
        for (TextField tf : kumpulkanSemuaTextField()) {
            String fxId = (tf.getId() != null) ? tf.getId().toLowerCase() : "";
            if (fxId.contains("email")) {
                return tf;
            }
        }
        return null;
    }

    private TextField getFieldJumlahBeli() {
        if (txtJumlahBeli != null) return txtJumlahBeli;
        if (tfJumlahBeli != null) return tfJumlahBeli;
        for (TextField tf : kumpulkanSemuaTextField()) {
            String fxId = (tf.getId() != null) ? tf.getId().toLowerCase() : "";
            if (fxId.contains("beli") || fxId.contains("qty") || fxId.contains("tier") || fxId.contains("berat")) {
                return tf;
            }
        }
        return null;
    }

    private List<Label> kumpulkanSemuaLabel() {
        List<Label> hasil = new ArrayList<>();
        Node root = getRootNode();
        if (root != null) {
            kumpulkanNodeRekursif(root, Label.class, hasil);
        }
        return hasil;
    }

    private <T extends Node> void kumpulkanNodeRekursif(Node current, Class<T> tipe, List<T> out) {
        if (current == null) {
            return;
        }
        if (tipe.isInstance(current)) {
            out.add(tipe.cast(current));
        }
        if (current instanceof Parent) {
            for (Node child : ((Parent) current).getChildrenUnmodifiable()) {
                kumpulkanNodeRekursif(child, tipe, out);
            }
        }
    }

    private TextField getFieldNamaKue() {
        if (txtNamaKue != null) return txtNamaKue;
        if (tfNamaKue != null) return tfNamaKue;
        return cariFieldByIdAtauIndeks(new String[]{"nama"}, 0);
    }

    private TextField getFieldHargaDasar() {
        if (txtHargaDasar != null) return txtHargaDasar;
        if (tfHargaDasar != null) return tfHargaDasar;
        return cariFieldByIdAtauIndeks(new String[]{"harga"}, 1);
    }

    private TextField getFieldJumlahPcs() {
        if (txtJumlahPcs != null) return txtJumlahPcs;
        if (tfJumlahPcs != null) return tfJumlahPcs;
        return cariFieldByIdAtauIndeks(new String[]{"jumlah", "pcs", "stok"}, 2);
    }

    private CheckBox getCheckBoxTersedia() {
        if (chkTersediaEtalase != null) return chkTersediaEtalase;
        return cbTersedia;
    }

    private ListView<Kue> getListViewAktif() {
        return (lvKue != null) ? lvKue : listViewKue;
    }

    private String getTeksPencarianAktif() {
        if (tfCariKue != null && tfCariKue.getText() != null && !tfCariKue.getText().trim().isEmpty()) {
            return tfCariKue.getText().trim();
        }
        if (txtCariNama != null && txtCariNama.getText() != null && !txtCariNama.getText().trim().isEmpty()) {
            return txtCariNama.getText().trim();
        }
        return "";
    }

    @FXML
    private void handleTambahKue() {
        try {
            if (this.toko == null) {
                this.toko = new SmartBakeryStore("Smart Bakery Store");
            }

            TextField fieldNama = getFieldNamaKue();
            TextField fieldHarga = getFieldHargaDasar();
            TextField fieldJumlah = getFieldJumlahPcs();

            String nama = (fieldNama != null && fieldNama.getText() != null)
                    ? fieldNama.getText().trim() : "";
            if (nama.isEmpty()) {
                tampilkanError("Validasi Input", "Nama kue tidak boleh kosong.");
                return;
            }

            String hargaText = (fieldHarga != null && fieldHarga.getText() != null)
                    ? fieldHarga.getText().trim().replaceAll("[^0-9.]", "") : "";
            if (hargaText.isEmpty()) {
                tampilkanError("Format Angka Salah", "Harga Dasar belum diisi atau tidak valid.");
                return;
            }
            int hargaDasar = (int) Math.round(Double.parseDouble(hargaText));
            if (hargaDasar <= 0) {
                tampilkanError("Validasi Input", "Harga dasar harus lebih dari 0.");
                return;
            }

            String stokText = (fieldJumlah != null && fieldJumlah.getText() != null)
                    ? fieldJumlah.getText().trim().replaceAll("[^0-9-]", "") : "";
            if (stokText.isEmpty()) {
                tampilkanError("Format Angka Salah", "Jumlah Pcs belum diisi atau tidak valid.");
                return;
            }
            int jumlahPcs = Integer.parseInt(stokText);
            if (jumlahPcs < 0) {
                tampilkanError("Validasi Input", "Jumlah pcs tidak boleh negatif.");
                return;
            }

            String kategori = getKategoriTerpilih();
            String catatan = "";
            if (txtCatatanVarian != null && txtCatatanVarian.getText() != null) {
                catatan = txtCatatanVarian.getText().trim();
            } else if (taCatatanKue != null && taCatatanKue.getText() != null) {
                catatan = taCatatanKue.getText().trim();
            }

            CheckBox chkAktif = getCheckBoxTersedia();
            boolean tersedia = (chkAktif != null) && chkAktif.isSelected();

            Kue kueBaru = buatObjekKue(nama, hargaDasar, jumlahPcs, kategori, catatan, tersedia);
            toko.tambahKue(kueBaru);

            refreshDaftarKue();
            isiSemuaComboBox();
            handleResetForm();

            if (lblStatus != null) {
                lblStatus.setText("Kue \"" + nama + "\" berhasil ditambahkan.");
            }
        } catch (NumberFormatException e) {
            tampilkanError("Format Angka Salah", "Pastikan Harga Dasar dan Jumlah Pcs diisi angka yang valid.");
        } catch (Exception e) {
            tampilkanError("Gagal Menambahkan Kue", e.getMessage());
        }
    }

    private Kue buatObjekKue(String nama, int hargaDasar, int jumlahPcs,
                            String kategori, String catatan, boolean tersedia) throws Exception {
        if (rbKueBasah != null && rbKueBasah.isSelected()) {
            return new KueBasah(nama, hargaDasar, jumlahPcs);
        } else if (rbKueTart != null && rbKueTart.isSelected()) {
            return new KueTart(nama, hargaDasar, jumlahPcs);
        } else if (rbKueTradisional != null && rbKueTradisional.isSelected()) {
            return new KueTradisional(nama, hargaDasar, jumlahPcs);
        } else {
            return new KueKering(nama, hargaDasar, jumlahPcs);
        }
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
            tampilkanError("Belum Ada Pilihan", "Silakan pilih kue pada daftar etalase terlebih dahulu.");
            return;
        }
        tampilkanDetailKue(terpilih);
    }

    @FXML
    private void handleAksiKue() {
        handleTambahKue();
    }

    private Kue cariObjekKueByNama(String nama) {
        if (nama == null || nama.trim().isEmpty() || this.toko == null || this.toko.getDaftarKue() == null) {
            return null;
        }
        for (Kue k : this.toko.getDaftarKue()) {
            if (k != null && k.getNama() != null && k.getNama().equalsIgnoreCase(nama.trim())) {
                return k;
            }
        }
        return null;
    }

    private double ambilHargaSatuanKonsisten(Kue kue) {
        if (kue == null) {
            return 10000.0;
        }
        String teksLower = kue.toString().toLowerCase();
        Matcher m = Pattern.compile("harga dasar\\s*:?\\s*rp\\s*([0-9]+(?:\\.[0-9]+)?)").matcher(teksLower);
        if (m.find()) {
            try {
                return Double.parseDouble(m.group(1));
            } catch (NumberFormatException ignored) {
            }
        }
        return kue.hitungHarga();
    }

    private double ambilDiskonPerUnit(Kue kue, double hargaSatuan, int qty) {
        if (kue instanceof DapatDiskon) {
            double diskonModel = ((DapatDiskon) kue).hitungDiskon();
            if (diskonModel > 0 && diskonModel <= hargaSatuan) {
                return diskonModel;
            }
        }
        if (qty >= 10) {
            return hargaSatuan * 0.10;
        }
        if (qty >= 5) {
            return hargaSatuan * 0.05;
        }
        return 0.0;
    }

    private ItemKeranjang buatItemKeranjang(String namaKue, int qty) {
        Kue kue = cariObjekKueByNama(namaKue);
        if (kue == null && this.toko != null && this.toko.getDaftarKue() != null && !this.toko.getDaftarKue().isEmpty()) {
            kue = this.toko.getDaftarKue().get(0);
        }
        String namaFinal = (kue != null && kue.getNama() != null) ? kue.getNama() : namaKue;
        double hargaSatuan = ambilHargaSatuanKonsisten(kue);
        double diskonPerUnit = ambilDiskonPerUnit(kue, hargaSatuan, qty);
        return new ItemKeranjang(namaFinal, kue, qty, hargaSatuan, diskonPerUnit);
    }

    private List<ItemKeranjang> bukaDialogKeranjangMultiKue(String namaPelanggan,
                                                           String namaKueAwal,
                                                           int qtyAwal,
                                                           ComboBox<String> cbKemasanDialog) {
        Dialog<List<ItemKeranjang>> dialog = new Dialog<>();
        dialog.setTitle("Transaksi Multi-Kue — " + namaPelanggan);
        dialog.setHeaderText("Tambah 1 atau Beberapa Kue Sekaligus untuk Pelanggan: " + namaPelanggan);

        ButtonType btnBayar = new ButtonType("Bayar & Catat", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(btnBayar, ButtonType.CANCEL);

        ObservableList<String> daftarKue = FXCollections.observableArrayList(ambilDaftarNamaKue());
        ObservableList<ItemKeranjang> keranjang = FXCollections.observableArrayList();
        keranjang.add(buatItemKeranjang(namaKueAwal, qtyAwal));

        ComboBox<String> cbKue = new ComboBox<>(daftarKue);
        cbKue.setValue(namaKueAwal);
        cbKue.setPrefWidth(220);

        TextField tfQty = new TextField(String.valueOf(qtyAwal));
        tfQty.setPrefWidth(80);

        Button btnTambahKeKeranjang = new Button("+ Tambah Kue");
        Button btnHapusItem = new Button("Hapus Item");

        ListView<ItemKeranjang> lvKeranjang = new ListView<>(keranjang);
        lvKeranjang.setPrefHeight(150);

        Label lblRingkasanKeranjang = new Label();

        Runnable updateRingkasan = () -> {
            int totalQty = 0;
            double totalDiskon = 0.0;
            double totalBayar = 0.0;
            for (ItemKeranjang item : keranjang) {
                totalQty += item.qty;
                totalDiskon += item.totalDiskon();
                totalBayar += item.totalAkhir();
            }
            lblRingkasanKeranjang.setText("Total Item: " + keranjang.size() + " jenis (" + totalQty + " pcs)"
                    + " | Diskon: Rp " + Math.round(totalDiskon)
                    + " | Bayar: Rp " + Math.round(totalBayar));
        };
        updateRingkasan.run();

        btnTambahKeKeranjang.setOnAction(e -> {
            String kDipilih = cbKue.getValue();
            if (kDipilih == null || kDipilih.trim().isEmpty()) {
                return;
            }
            int q;
            try {
                String angka = tfQty.getText().trim().replaceAll("[^0-9]", "");
                q = angka.isEmpty() ? 1 : Integer.parseInt(angka);
                if (q <= 0) {
                    tampilkanError("Jumlah Tidak Valid", "Jumlah kue harus lebih dari 0.");
                    return;
                }
            } catch (NumberFormatException ex) {
                tampilkanError("Format Angka Salah", "Jumlah kue harus angka.");
                return;
            }

            boolean digabung = false;
            for (int i = 0; i < keranjang.size(); i++) {
                ItemKeranjang lama = keranjang.get(i);
                if (lama.namaKue.equalsIgnoreCase(kDipilih.trim())) {
                    int qtyBaru = lama.qty + q;
                    keranjang.set(i, buatItemKeranjang(lama.namaKue, qtyBaru));
                    digabung = true;
                    break;
                }
            }
            if (!digabung) {
                keranjang.add(buatItemKeranjang(kDipilih.trim(), q));
            }
            tfQty.setText("1");
            updateRingkasan.run();
        });

        btnHapusItem.setOnAction(e -> {
            int idx = lvKeranjang.getSelectionModel().getSelectedIndex();
            if (idx >= 0) {
                keranjang.remove(idx);
                updateRingkasan.run();
            }
        });

        GridPane formTambah = new GridPane();
        formTambah.setHgap(8);
        formTambah.setVgap(8);
        formTambah.add(new Label("Pilih Kue:"), 0, 0);
        formTambah.add(cbKue, 1, 0);
        formTambah.add(new Label("Qty:"), 2, 0);
        formTambah.add(tfQty, 3, 0);

        HBox tombolAksi = new HBox(8, btnTambahKeKeranjang, btnHapusItem, cbKemasanDialog);

        VBox konten = new VBox(10,
                formTambah,
                tombolAksi,
                new Label("Daftar Kue yang Dibeli Sekaligus:"),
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

        Optional<List<ItemKeranjang>> hasil = dialog.showAndWait();
        return hasil.orElse(null);
    }

    @FXML
    @SuppressWarnings("rawtypes")
    private void handleProsesBeli() {
        if (this.toko == null) {
            this.toko = new SmartBakeryStore("Smart Bakery Store");
        }

        isiSemuaComboBox();

        ComboBox cbKue = cariComboTransaksi(false);
        ComboBox cbPel = cariComboTransaksi(true);

        String namaKueDipilih = (cbKue != null && cbKue.getValue() != null)
                ? cbKue.getValue().toString().trim() : "";
        if (namaKueDipilih.isEmpty()) {
            List<String> daftarNama = ambilDaftarNamaKue();
            namaKueDipilih = daftarNama.isEmpty() ? "Kue Etalase" : daftarNama.get(0);
        }

        TextField fieldJml = getFieldJumlahBeli();
        int jumlahAwal = 1;
        if (fieldJml != null && fieldJml.getText() != null && !fieldJml.getText().trim().isEmpty()) {
            try {
                String angkaSaja = fieldJml.getText().trim().replaceAll("[^0-9]", "");
                if (!angkaSaja.isEmpty()) {
                    jumlahAwal = Integer.parseInt(angkaSaja);
                }
                if (jumlahAwal <= 0) {
                    tampilkanError("Jumlah Tidak Valid", "Jumlah pembelian harus lebih dari 0.");
                    return;
                }
            } catch (NumberFormatException e) {
                tampilkanError("Format Angka Salah", "Jumlah beli harus berupa angka.");
                return;
            }
        }

        LocalDate tanggal = (dpTanggalTransaksi != null && dpTanggalTransaksi.getValue() != null)
                ? dpTanggalTransaksi.getValue() : LocalDate.now();
        String namaPelanggan = (cbPel != null && cbPel.getValue() != null && !cbPel.getValue().toString().isBlank())
                ? cbPel.getValue().toString().trim() : "Pelanggan Umum";

        ComboBox<String> cbKemasanDialog = new ComboBox<>(FXCollections.observableArrayList(
                "Box Mika Kecil", "Box Kardus Sedang", "Box Hampers Premium", "Kertas Bungkus", "Dibungkus"
        ));
        cbKemasanDialog.setValue(kemasanTerpilih);

        List<ItemKeranjang> itemsDibeli = bukaDialogKeranjangMultiKue(
                namaPelanggan, namaKueDipilih, jumlahAwal, cbKemasanDialog
        );
        if (itemsDibeli == null || itemsDibeli.isEmpty()) {
            return;
        }

        if (cbKemasanDialog.getValue() != null && !cbKemasanDialog.getValue().trim().isEmpty()) {
            kemasanTerpilih = cbKemasanDialog.getValue().trim();
        }

        String waktuCatat = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        StringBuilder ringkasanStruk = new StringBuilder();
        double grandTotalDiskon = 0.0;
        double grandTotalBayar = 0.0;

        try (PrintWriter out = new PrintWriter(new FileWriter("log_transaksi.txt", true))) {
            for (ItemKeranjang item : itemsDibeli) {
                double totalDiskonItem = item.totalDiskon();
                double totalBayarItem = item.totalAkhir();
                grandTotalDiskon += totalDiskonItem;
                grandTotalBayar += totalBayarItem;

                String barisLog = "[" + waktuCatat + "] Tgl: " + tanggal
                        + " | Pelanggan: " + namaPelanggan
                        + " | Kue: " + item.namaKue
                        + " | Qty: " + item.qty
                        + " | Diskon: Rp " + Math.round(totalDiskonItem)
                        + " | Total: Rp " + Math.round(totalBayarItem)
                        + " | Kemasan: " + kemasanTerpilih;

                out.println(barisLog);
                ringkasanStruk.append("- ").append(item.namaKue)
                        .append(" (").append(item.qty).append("x)")
                        .append(" | Diskon: Rp ").append(Math.round(totalDiskonItem))
                        .append(" | Total: Rp ").append(Math.round(totalBayarItem))
                        .append("\n");
            }
        } catch (IOException e) {
            tampilkanError("Gagal Menulis Log", "Tidak dapat menulis ke log_transaksi.txt: " + e.getMessage());
            return;
        }

        if (fieldJml != null) {
            fieldJml.setText("1");
        }
        refreshRiwayatTransaksi();
        if (lblStatus != null) {
            lblStatus.setText("Transaksi " + itemsDibeli.size() + " jenis kue untuk \"" + namaPelanggan + "\" tercatat.");
        }

        String isiPopup = "Pelanggan : " + namaPelanggan + "\n"
                + "Tanggal   : " + tanggal + "\n"
                + "Kemasan   : " + kemasanTerpilih + "\n"
                + "Item Dibeli:\n" + ringkasanStruk
                + "Total Diskon: Rp " + Math.round(grandTotalDiskon) + "\n"
                + "Total Bayar : Rp " + Math.round(grandTotalBayar);

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Pembelian Berhasil");
        alert.setHeaderText("Transaksi Multi-Kue Tercatat");
        alert.setContentText(isiPopup);
        alert.showAndWait();
    }

    @FXML
    private void handleMuatLog() {
        refreshRiwayatTransaksi();
        if (lblStatus != null) {
            lblStatus.setText("Log transaksi dimuat ulang dari log_transaksi.txt.");
        }
    }

    @FXML
    private void handleAksiPelanggan(ActionEvent event) {
        Object source = (event != null) ? event.getSource() : null;
        if (source == btnResetPelanggan) {
            TextField fId = getFieldIdPelanggan();
            TextField fNama = getFieldNamaPelanggan();
            TextField fEmail = getFieldEmailPelanggan();
            if (fId != null) fId.clear();
            if (fNama != null) fNama.clear();
            if (fEmail != null) fEmail.clear();
            if (lblStatus != null) {
                lblStatus.setText("Form pelanggan direset.");
            }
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
        if (this.toko.getDaftarKue() != null) {
            for (Kue k : this.toko.getDaftarKue()) {
                if (keyword.isEmpty() || (k.getNama() != null && k.getNama().toLowerCase().contains(keyword))) {
                    daftarKueObservable.add(k);
                }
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

        if (lblStatus != null) {
            lblStatus.setText("Dipilih: " + terpilih.getNama());
        }

        if (event != null && event.getClickCount() >= 2) {
            tampilkanDetailKue(terpilih);
        }
    }

    private void tampilkanDetailKue(Kue kue) {
        if (kue == null) {
            return;
        }
        StringBuilder detail = new StringBuilder();
        detail.append(kue.toString());
        detail.append("\nHarga Akhir : Rp ").append(kue.hitungHarga());
        if (kue instanceof DapatDiskon) {
            detail.append("\nDiskon      : Rp ").append(((DapatDiskon) kue).hitungDiskon());
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Detail Kue");
        alert.setHeaderText("Informasi Kue Terpilih");
        alert.setContentText(detail.toString());
        alert.showAndWait();
    }

    @FXML
    private void handleLihatDetail() {
        ListView<Kue> targetList = getListViewAktif();
        Kue terpilih = (targetList != null) ? targetList.getSelectionModel().getSelectedItem() : null;
        if (terpilih == null) {
            tampilkanError("Belum Ada Pilihan", "Silakan pilih kue pada daftar etalase terlebih dahulu.");
            return;
        }
        tampilkanDetailKue(terpilih);
    }

    @FXML
    private void handleKeyFormKue(KeyEvent event) {
        if (event == null) {
            return;
        }
        if (event.getCode() == KeyCode.ESCAPE) {
            handleResetForm();
            if (lblStatus != null) {
                lblStatus.setText("Form kue direset (ESC).");
            }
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

        if (lblStatus != null) {
            lblStatus.setText("Jenis kue dipilih: " + jenisTerpilih);
        }
    }

    @FXML
    private void handleUbahNamaToko() {
        if (this.toko == null) {
            this.toko = new SmartBakeryStore("Smart Bakery Store");
        }

        TextInputDialog dialog = new TextInputDialog(this.toko.getNamaToko());
        dialog.setTitle("Ubah Nama Toko");
        dialog.setHeaderText("Perbarui Nama Toko Bakery");
        dialog.setContentText("Masukkan nama toko baru:");

        Optional<String> hasil = dialog.showAndWait();
        hasil.ifPresent(namaBaru -> {
            if (!namaBaru.trim().isEmpty()) {
                this.toko.setNamaToko(namaBaru.trim());
                perbaruiLabelToko();
                if (lblStatus != null) {
                    lblStatus.setText("Nama toko diubah menjadi \"" + this.toko.getNamaToko() + "\".");
                }
            }
        });
    }

    @FXML
    private void handleSimpanData() {
        if (this.toko == null) {
            this.toko = new SmartBakeryStore("Smart Bakery Store");
        }
        this.toko.simpanDataKeFile();
        if (lblStatus != null) {
            lblStatus.setText("Data berhasil disimpan ke data_bakery.dat.");
        }
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Simpan Data");
        alert.setHeaderText("Penyimpanan Berhasil");
        alert.setContentText("Seluruh data kue & pelanggan telah disimpan ke data_bakery.dat.");
        alert.showAndWait();
    }

    @FXML
    private void handleLogout() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Konfirmasi Logout");
        alert.setHeaderText("Keluar dari Aplikasi?");
        alert.setContentText("Pastikan data sudah disimpan sebelum keluar.");

        Optional<ButtonType> pilihan = alert.showAndWait();
        if (pilihan.isPresent() && pilihan.get() == ButtonType.OK) {
            Platform.exit();
        }
    }

    @FXML
    private void handleCariNama() {
        if (this.toko == null) {
            this.toko = new SmartBakeryStore("Smart Bakery Store");
        }

        String keyword = getTeksPencarianAktif();
        if (keyword.isEmpty()) {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Cari Kue");
            dialog.setHeaderText("Pencarian Kue di Etalase");
            dialog.setContentText("Masukkan nama kue:");
            Optional<String> input = dialog.showAndWait();
            if (input.isEmpty() || input.get().trim().isEmpty()) {
                return;
            }
            keyword = input.get().trim();
        }

        try {
            String info = this.toko.cariKueEksakTeks(keyword);
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Hasil Pencarian Kue");
            alert.setHeaderText("Kue Ditemukan");
            alert.setContentText(info);
            alert.showAndWait();
        } catch (ProdukKueTidakDitemukanException e) {
            tampilkanError("Pencarian Gagal", e.getMessage());
        }
    }

    @FXML
    private void handlePilihKemasan() {
        ChoiceDialog<String> dialog = new ChoiceDialog<>(kemasanTerpilih,
                "Box Mika Kecil", "Box Kardus Sedang", "Box Hampers Premium", "Kertas Bungkus", "Dibungkus");
        dialog.setTitle("Pilih Kemasan");
        dialog.setHeaderText("Pilih Jenis Kemasan Kue");
        dialog.setContentText("Kemasan:");

        Optional<String> pilihan = dialog.showAndWait();
        pilihan.ifPresent(kemasan -> {
            kemasanTerpilih = kemasan;
            if (lblStatus != null) {
                lblStatus.setText("Kemasan dipilih: " + kemasanTerpilih);
            }
        });
    }

    @FXML
    private void handleHapusKue() {
        handleHapusTerpilih();
    }

    @FXML
    private void handleHapusTerpilih() {
        ListView<Kue> targetList = getListViewAktif();
        if (this.toko == null || targetList == null) {
            return;
        }
        int index = targetList.getSelectionModel().getSelectedIndex();
        if (index < 0) {
            tampilkanError("Belum Ada Pilihan", "Silakan pilih salah satu kue pada daftar etalase terlebih dahulu.");
            return;
        }

        Alert konfirmasi = new Alert(Alert.AlertType.CONFIRMATION);
        konfirmasi.setTitle("Konfirmasi Hapus");
        konfirmasi.setHeaderText("Hapus Kue Terpilih?");
        konfirmasi.setContentText("Apakah Anda yakin ingin menghapus kue ini dari etalase?");

        Optional<ButtonType> hasil = konfirmasi.showAndWait();
        if (hasil.isPresent() && hasil.get() == ButtonType.OK) {
            try {
                this.toko.hapusKue(index);
                refreshDaftarKue();
                isiSemuaComboBox();
                if (lblStatus != null) {
                    lblStatus.setText("Kue terpilih berhasil dihapus dari etalase.");
                }
            } catch (Exception e) {
                tampilkanError("Gagal Menghapus Kue", e.getMessage());
            }
        }
    }

    @FXML
    private void handleTambahPelanggan() {
        if (this.toko == null) {
            this.toko = new SmartBakeryStore("Smart Bakery Store");
        }

        TextField fId = getFieldIdPelanggan();
        TextField fNama = getFieldNamaPelanggan();
        TextField fEmail = getFieldEmailPelanggan();

        String id = (fId != null && fId.getText() != null) ? fId.getText().trim() : "";
        String nama = (fNama != null && fNama.getText() != null) ? fNama.getText().trim() : "";
        String email = (fEmail != null && fEmail.getText() != null) ? fEmail.getText().trim() : "";

        if (id.isEmpty() || nama.isEmpty()) {
            tampilkanError("Validasi Pelanggan", "ID Pelanggan dan Nama Pelanggan wajib diisi.");
            return;
        }

        Pelanggan p = new Pelanggan(id, nama);
        this.toko.tambahPelanggan(p);

        if (fId != null) fId.clear();
        if (fNama != null) fNama.clear();
        if (fEmail != null) fEmail.clear();

        refreshDaftarPelanggan();
        isiSemuaComboBox();
        perbaruiRingkasan();
        if (lblStatus != null) {
            lblStatus.setText("Pelanggan \"" + nama + "\" berhasil ditambahkan.");
        }
    }

    @FXML
    private void handleCariPelanggan() {
        if (this.toko == null) {
            this.toko = new SmartBakeryStore("Smart Bakery Store");
        }
        String id = (txtCariPelanggan != null && txtCariPelanggan.getText() != null)
                ? txtCariPelanggan.getText().trim() : "";
        String hasil = this.toko.cariPelangganTeks(id);
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Cari Pelanggan");
        alert.setHeaderText("Hasil Pencarian Pelanggan");
        alert.setContentText(hasil);
        alert.showAndWait();
    }

    @FXML
    private void handleRefreshRiwayat() {
        refreshRiwayatTransaksi();
        if (lblStatus != null) {
            lblStatus.setText("Riwayat transaksi diperbarui.");
        }
    }

    @FXML
    private void handleResetForm() {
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

    private void perbaruiLabelToko() {
        if (lblNamaToko != null && this.toko != null) {
            lblNamaToko.setText(this.toko.getNamaToko().toUpperCase());
        }
    }

    private void refreshDaftarKue() {
        daftarKueObservable.clear();
        if (this.toko != null && this.toko.getDaftarKue() != null) {
            daftarKueObservable.addAll(this.toko.getDaftarKue());
        }
        perbaruiRingkasan();
    }

    private void refreshDaftarPelanggan() {
        daftarPelangganObservable.clear();
        if (this.toko != null && this.toko.getSemuaPelangganList() != null) {
            for (Pelanggan p : this.toko.getSemuaPelangganList()) {
                if (p != null) {
                    daftarPelangganObservable.add(p.getIdPelanggan() + " - " + p.getNama());
                }
            }
        }
    }

    private void refreshRiwayatTransaksi() {
        if (this.toko == null) {
            return;
        }
        String teksRiwayat = this.toko.getRiwayatTransaksiTeks();
        if (taLogTransaksi != null) {
            taLogTransaksi.setText(teksRiwayat);
        }
        if (txtAreaRiwayat != null) {
            txtAreaRiwayat.setText(teksRiwayat);
        }
    }

    private void perbaruiRingkasan() {
        int totalKue = (this.toko != null && this.toko.getDaftarKue() != null)
                ? this.toko.getDaftarKue().size() : daftarKueObservable.size();
        int totalPelanggan = (this.toko != null) ? this.toko.getJumlahPelanggan() : 0;

        if (lblRingkasan != null) {
            lblRingkasan.setText("Kue: " + totalKue + " | Pelanggan: " + totalPelanggan);
        }
        if (lblTotalKue != null) {
            lblTotalKue.setText(String.valueOf(totalKue));
        }
        if (lblTotalPelanggan != null) {
            lblTotalPelanggan.setText(String.valueOf(totalPelanggan));
        }
        for (Label lbl : kumpulkanSemuaLabel()) {
            if (lbl.getText() != null && lbl.getText().startsWith("Kue:") && lbl.getText().contains("Pelanggan:")) {
                lbl.setText("Kue: " + totalKue + " | Pelanggan: " + totalPelanggan);
            }
        }
    }

    private void tampilkanError(String header, String pesan) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Kesalahan Sistem");
        alert.setHeaderText(header);
        alert.setContentText(pesan);
        alert.showAndWait();
    }
}