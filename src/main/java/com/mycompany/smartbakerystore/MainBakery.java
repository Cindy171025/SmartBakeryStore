package com.mycompany.smartbakerystore;

import java.util.ArrayList;
import java.util.List;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainBakery extends Application {

    private static class ItemKeranjang {
        final Kue kue;
        final double jumlah;

        ItemKeranjang(Kue kue, double jumlah) {
            this.kue = kue;
            this.jumlah = jumlah;
        }
    }

    private SmartBakeryStore toko;
    private Stage primaryStage;
    private Scene sceneLogin;
    private Scene sceneDashboard;

    private Label lblKasirAktif;
    private Label lblStatistik;
    private Label lblStatusBar;
    private TextArea taEtalase;
    private TextArea taPelanggan;
    private TextArea taKeranjang;
    private TextArea taTransaksi;
    private TextField tfCari;
    private TextField tfIdPelanggan;
    private ComboBox<String> cbPilihPelanggan;
    private ComboBox<String> cbPilihKue;
    private TextField tfJumlahBeli;

    private final List<ItemKeranjang> daftarKeranjang = new ArrayList<>();

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;

        toko = new SmartBakeryStore("Smart Bakery Store");
        toko.bukaToko();
        toko.muatDataDariFile();

        sceneLogin = buatSceneLogin();
        sceneDashboard = buatSceneDashboard();

        primaryStage.setTitle("Smart Bakery Store - Login Kasir");
        primaryStage.setScene(sceneLogin);
        primaryStage.setResizable(false);
        primaryStage.setMinWidth(420);
        primaryStage.setMinHeight(320);
        primaryStage.centerOnScreen();

        primaryStage.setOnCloseRequest(event -> {
            toko.simpanDataKeFile();
            System.out.println("Aplikasi ditutup. Data tersimpan ke data_bakery.dat.");
        });

        primaryStage.show();
    }

    private Scene buatSceneLogin() {
        VBox rootLogin = new VBox(14);
        rootLogin.setPadding(new Insets(24));
        rootLogin.setAlignment(Pos.CENTER);
        rootLogin.setStyle("-fx-background-color: #fdf8f3;");

        Label lblJudul = new Label("SMART BAKERY STORE");
        lblJudul.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #7c2d12;");

        Label lblSub = new Label("Login Kasir (admin / 1234)");
        lblSub.setStyle("-fx-font-size: 12px; -fx-text-fill: #57534e;");

        GridPane gridForm = new GridPane();
        gridForm.setHgap(10);
        gridForm.setVgap(10);
        gridForm.setAlignment(Pos.CENTER);

        Label lblUser = new Label("Username:");
        TextField tfUser = new TextField();
        tfUser.setPromptText("Masukkan username...");
        tfUser.setPrefWidth(200);

        Label lblPass = new Label("Password:");
        PasswordField pfPass = new PasswordField();
        pfPass.setPromptText("Masukkan password...");
        pfPass.setPrefWidth(200);

        gridForm.add(lblUser, 0, 0);
        gridForm.add(tfUser, 1, 0);
        gridForm.add(lblPass, 0, 1);
        gridForm.add(pfPass, 1, 1);

        Label lblInfo = new Label("Enter: Masuk | ESC: Reset");
        lblInfo.setStyle("-fx-font-size: 11px; -fx-text-fill: #78716c;");

        Button btnMasuk = new Button("Masuk");
        btnMasuk.setPrefWidth(95);
        btnMasuk.setStyle("-fx-background-color: #b45309; -fx-text-fill: white; -fx-font-weight: bold;");

        Button btnReset = new Button("Reset");
        btnReset.setPrefWidth(95);
        btnReset.setStyle("-fx-background-color: #e7e5e4; -fx-text-fill: #292524;");

        HBox boxTombol = new HBox(10, btnMasuk, btnReset);
        boxTombol.setAlignment(Pos.CENTER);

        rootLogin.getChildren().addAll(lblJudul, lblSub, gridForm, boxTombol, lblInfo);
        Scene scene = new Scene(rootLogin, 420, 310);

        Runnable aksiLogin = () -> {
            String user = tfUser.getText().trim();
            String pass = pfPass.getText();
            if (user.equalsIgnoreCase("admin") && pass.equals("1234")) {
                lblKasirAktif.setText("Kasir: " + user);
                perbaruiTampilanData();
                lblStatusBar.setText("Login berhasil sebagai " + user + ".");

                primaryStage.setTitle("Smart Bakery Store - Dashboard Kasir");
                primaryStage.setScene(sceneDashboard);
                primaryStage.setResizable(true);
                primaryStage.setMinWidth(840);
                primaryStage.setMinHeight(560);
                primaryStage.centerOnScreen();

                tfUser.clear();
                pfPass.clear();
                lblInfo.setText("Enter: Masuk | ESC: Reset");
                lblInfo.setStyle("-fx-font-size: 11px; -fx-text-fill: #78716c;");
            } else {
                lblInfo.setText("Login gagal! Gunakan admin / 1234.");
                lblInfo.setStyle("-fx-font-size: 11px; -fx-text-fill: #dc2626;");
            }
        };

        btnMasuk.setOnAction(e -> aksiLogin.run());
        pfPass.setOnAction(e -> aksiLogin.run());
        btnReset.setOnAction(e -> {
            tfUser.clear();
            pfPass.clear();
            lblInfo.setText("Form login dibersihkan.");
            lblInfo.setStyle("-fx-font-size: 11px; -fx-text-fill: #78716c;");
        });

        btnMasuk.setOnMouseEntered(e ->
                btnMasuk.setStyle("-fx-background-color: #92400e; -fx-text-fill: white; -fx-font-weight: bold;"));
        btnMasuk.setOnMouseExited(e ->
                btnMasuk.setStyle("-fx-background-color: #b45309; -fx-text-fill: white; -fx-font-weight: bold;"));

        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                tfUser.clear();
                pfPass.clear();
                lblInfo.setText("Shortcut [ESC]: Form direset.");
                lblInfo.setStyle("-fx-font-size: 11px; -fx-text-fill: #0284c7;");
            }
        });

        return scene;
    }

    private Scene buatSceneDashboard() {
        BorderPane rootDashboard = new BorderPane();

        // Top (HBox)
        HBox navbar = new HBox(15);
        navbar.setPadding(new Insets(12, 18, 12, 18));
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setStyle("-fx-background-color: #7c2d12;");

        Label lblApp = new Label("SMART BAKERY STORE - KASIR & ETALASE");
        lblApp.setStyle("-fx-text-fill: white; -fx-font-size: 15px; -fx-font-weight: bold;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        lblKasirAktif = new Label("Kasir: -");
        lblKasirAktif.setStyle("-fx-text-fill: #ffedd5; -fx-font-size: 13px;");

        Button btnLogout = new Button("Logout");
        btnLogout.setStyle("-fx-background-color: #dc2626; -fx-text-fill: white; -fx-font-weight: bold;");

        navbar.getChildren().addAll(lblApp, spacer, lblKasirAktif, btnLogout);
        rootDashboard.setTop(navbar);

        // Left (VBox)
        VBox sidebar = new VBox(12);
        sidebar.setPadding(new Insets(15));
        sidebar.setPrefWidth(220);
        sidebar.setStyle("-fx-background-color: #fff7ed; -fx-border-color: #fed7aa; -fx-border-width: 0 1 0 0;");

        Label lblPanel = new Label("PANEL TOKO");
        lblPanel.setStyle("-fx-font-weight: bold; -fx-text-fill: #7c2d12;");

        lblStatistik = new Label();
        lblStatistik.setWrapText(true);
        lblStatistik.setStyle("-fx-font-size: 12px; -fx-text-fill: #44403c;");

        Button btnSimpan = new Button("Simpan Data (.dat)");
        btnSimpan.setMaxWidth(Double.MAX_VALUE);

        Button btnRefresh = new Button("Muat Ulang Data");
        btnRefresh.setMaxWidth(Double.MAX_VALUE);

        Label lblHint = new Label("Double-click area daftar untuk refresh.");
        lblHint.setWrapText(true);
        lblHint.setStyle("-fx-font-size: 11px; -fx-text-fill: #78716c;");

        sidebar.getChildren().addAll(lblPanel, lblStatistik, btnSimpan, btnRefresh, lblHint);
        rootDashboard.setLeft(sidebar);

        // Center (TabPane)
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        // --- TAB 1: ETALASE KUE ---
        VBox tabKueBox = new VBox(12);
        tabKueBox.setPadding(new Insets(15));

        Label lblFormHeader = new Label("Tambah Kue ke Etalase");
        lblFormHeader.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #7c2d12;");

        GridPane gridKue = new GridPane();
        gridKue.setHgap(10);
        gridKue.setVgap(8);

        ComboBox<String> cbJenis = new ComboBox<>();
        cbJenis.getItems().addAll("Kue Kering", "Kue Basah", "Kue Tart", "Kue Tradisional");
        cbJenis.setValue("Kue Kering");
        cbJenis.setPrefWidth(220);

        TextField tfNama = new TextField();
        tfNama.setPromptText("Contoh: Nastar Keju");
        tfNama.setPrefWidth(220);

        TextField tfHarga = new TextField();
        tfHarga.setPromptText("Contoh: 55000");
        tfHarga.setPrefWidth(220);

        Label lblKhusus = new Label("Jumlah Pcs:");
        TextField tfKhusus = new TextField();
        tfKhusus.setPromptText("Contoh: 24");
        tfKhusus.setPrefWidth(220);

        Button btnTambah = new Button("Tambah Kue");
        btnTambah.setStyle("-fx-background-color: #15803d; -fx-text-fill: white; -fx-font-weight: bold;");

        gridKue.add(new Label("Jenis Kue:"), 0, 0);
        gridKue.add(cbJenis, 1, 0);
        gridKue.add(new Label("Nama Kue:"), 0, 1);
        gridKue.add(tfNama, 1, 1);
        gridKue.add(new Label("Harga Satuan (Rp):"), 0, 2);
        gridKue.add(tfHarga, 1, 2);
        gridKue.add(lblKhusus, 0, 3);
        gridKue.add(tfKhusus, 1, 3);
        gridKue.add(btnTambah, 1, 4);

        HBox barCari = new HBox(10);
        barCari.setAlignment(Pos.CENTER_LEFT);
        tfCari = new TextField();
        tfCari.setPromptText("Live search nama kue...");
        HBox.setHgrow(tfCari, Priority.ALWAYS);
        Button btnCekKue = new Button("Cek Kue");
        barCari.getChildren().addAll(new Label("Cari Kue:"), tfCari, btnCekKue);

        taEtalase = new TextArea();
        taEtalase.setEditable(false);
        taEtalase.setPrefRowCount(7);
        taEtalase.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 12px;");
        VBox.setVgrow(taEtalase, Priority.ALWAYS);

        tabKueBox.getChildren().addAll(lblFormHeader, gridKue, barCari, taEtalase);
        Tab tabKue = new Tab("Etalase Kue", tabKueBox);

        // --- TAB 2: PELANGGAN ---
        VBox tabPelangganBox = new VBox(12);
        tabPelangganBox.setPadding(new Insets(15));

        Label lblPelangganHeader = new Label("Daftar & Tambah Pelanggan");
        lblPelangganHeader.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #7c2d12;");

        GridPane gridPelanggan = new GridPane();
        gridPelanggan.setHgap(10);
        gridPelanggan.setVgap(8);

        tfIdPelanggan = new TextField();
        tfIdPelanggan.setPromptText("Contoh: PLG-01");
        tfIdPelanggan.setPrefWidth(220);

        TextField tfNamaPelanggan = new TextField();
        tfNamaPelanggan.setPromptText("Contoh: Cindy");
        tfNamaPelanggan.setPrefWidth(220);

        Button btnTambahPelanggan = new Button("Simpan Pelanggan");
        btnTambahPelanggan.setStyle("-fx-background-color: #b45309; -fx-text-fill: white; -fx-font-weight: bold;");

        Button btnCariPelanggan = new Button("Cari ID");

        HBox aksiPelanggan = new HBox(8, btnTambahPelanggan, btnCariPelanggan);

        gridPelanggan.add(new Label("ID Pelanggan:"), 0, 0);
        gridPelanggan.add(tfIdPelanggan, 1, 0);
        gridPelanggan.add(new Label("Nama Pelanggan:"), 0, 1);
        gridPelanggan.add(tfNamaPelanggan, 1, 1);
        gridPelanggan.add(aksiPelanggan, 1, 2);

        taPelanggan = new TextArea();
        taPelanggan.setEditable(false);
        taPelanggan.setPrefRowCount(8);
        taPelanggan.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 12px;");
        VBox.setVgrow(taPelanggan, Priority.ALWAYS);

        tabPelangganBox.getChildren().addAll(lblPelangganHeader, gridPelanggan, taPelanggan);
        Tab tabPelanggan = new Tab("Pelanggan", tabPelangganBox);

        // --- TAB 3: TRANSAKSI ---
        VBox tabTransaksiBox = new VBox(10);
        tabTransaksiBox.setPadding(new Insets(15));

        Label lblTransaksiHeader = new Label("Proses Transaksi Pembelian");
        lblTransaksiHeader.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #7c2d12;");

        GridPane gridTransaksi = new GridPane();
        gridTransaksi.setHgap(10);
        gridTransaksi.setVgap(8);

        cbPilihPelanggan = new ComboBox<>();
        cbPilihPelanggan.setPrefWidth(260);

        cbPilihKue = new ComboBox<>();
        cbPilihKue.setPrefWidth(260);

        tfJumlahBeli = new TextField("1");
        tfJumlahBeli.setPromptText("Contoh: 2 atau 1.5 (Kg / pcs / biji / tier)");
        tfJumlahBeli.setPrefWidth(260);

        Button btnTambahItem = new Button("Tambah ke Daftar Beli");
        btnTambahItem.setStyle("-fx-background-color: #b45309; -fx-text-fill: white; -fx-font-weight: bold;");

        Button btnKosongkanDaftar = new Button("Kosongkan Daftar");

        Button btnProsesBeli = new Button("Proses Semua Pembelian");
        btnProsesBeli.setStyle("-fx-background-color: #15803d; -fx-text-fill: white; -fx-font-weight: bold;");

        HBox boxAksiBeli = new HBox(8, btnTambahItem, btnKosongkanDaftar, btnProsesBeli);

        gridTransaksi.add(new Label("Pilih Pelanggan:"), 0, 0);
        gridTransaksi.add(cbPilihPelanggan, 1, 0);
        gridTransaksi.add(new Label("Pilih Kue:"), 0, 1);
        gridTransaksi.add(cbPilihKue, 1, 1);
        gridTransaksi.add(new Label("Jumlah / Berat / Tier:"), 0, 2);
        gridTransaksi.add(tfJumlahBeli, 1, 2);
        gridTransaksi.add(boxAksiBeli, 1, 3);

        taKeranjang = new TextArea();
        taKeranjang.setEditable(false);
        taKeranjang.setPrefRowCount(4);
        taKeranjang.setPromptText("Daftar kue yang akan dibeli pelanggan...");
        taKeranjang.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 12px;");

        taTransaksi = new TextArea();
        taTransaksi.setEditable(false);
        taTransaksi.setPrefRowCount(6);
        taTransaksi.setStyle("-fx-font-family: 'Monospaced'; -fx-font-size: 12px;");
        VBox.setVgrow(taTransaksi, Priority.ALWAYS);

        tabTransaksiBox.getChildren().addAll(lblTransaksiHeader, gridTransaksi, taKeranjang, taTransaksi);
        Tab tabTransaksi = new Tab("Transaksi", tabTransaksiBox);

        tabPane.getTabs().addAll(tabKue, tabPelanggan, tabTransaksi);
        rootDashboard.setCenter(tabPane);

        // Bottom (HBox)
        HBox statusBar = new HBox();
        statusBar.setPadding(new Insets(8, 15, 8, 15));
        statusBar.setStyle("-fx-background-color: #f5f5f4; -fx-border-color: #d6d3d1; -fx-border-width: 1 0 0 0;");
        lblStatusBar = new Label("Siap digunakan.");
        lblStatusBar.setStyle("-fx-font-size: 12px; -fx-text-fill: #44403c;");
        statusBar.getChildren().add(lblStatusBar);
        rootDashboard.setBottom(statusBar);

        // Events - Kue
        cbJenis.setOnAction(e -> {
            String jenis = cbJenis.getValue();
            if ("Kue Kering".equals(jenis)) {
                lblKhusus.setText("Jumlah Pcs:");
                tfKhusus.setPromptText("Contoh: 24");
            } else if ("Kue Basah".equals(jenis)) {
                lblKhusus.setText("Berat (Kg):");
                tfKhusus.setPromptText("Contoh: 1.5");
            } else if ("Kue Tart".equals(jenis)) {
                lblKhusus.setText("Ukuran Tier:");
                tfKhusus.setPromptText("Contoh: 2");
            } else {
                lblKhusus.setText("Jumlah Biji:");
                tfKhusus.setPromptText("Contoh: 10");
            }
        });

        btnTambah.setOnAction(e -> {
            try {
                String jenis = cbJenis.getValue();
                String nama = tfNama.getText().trim();
                double harga = Double.parseDouble(tfHarga.getText().trim());

                if (nama.isEmpty()) {
                    lblStatusBar.setText("Gagal: Nama kue wajib diisi!");
                    return;
                }

                Kue kueBaru;
                if ("Kue Kering".equals(jenis)) {
                    int pcs = Integer.parseInt(tfKhusus.getText().trim());
                    kueBaru = new KueKering(nama, pcs, harga);
                } else if ("Kue Basah".equals(jenis)) {
                    double berat = Double.parseDouble(tfKhusus.getText().trim());
                    kueBaru = new KueBasah(nama, berat, harga);
                } else if ("Kue Tart".equals(jenis)) {
                    double tier = Double.parseDouble(tfKhusus.getText().trim());
                    kueBaru = new KueTart(nama, tier, harga);
                } else {
                    int biji = Integer.parseInt(tfKhusus.getText().trim());
                    kueBaru = new KueTradisional(nama, biji, harga);
                }

                toko.tambahKue(kueBaru);
                if (kueBaru instanceof DapatDibungkus) {
                    ((DapatDibungkus) kueBaru).bungkus();
                }

                tfNama.clear();
                tfHarga.clear();
                tfKhusus.clear();
                perbaruiTampilanData();
                lblStatusBar.setText("Sukses menambahkan " + jenis + " \"" + nama + "\".");
            } catch (NumberFormatException ex) {
                lblStatusBar.setText("Error: Harga dan parameter jumlah/berat/tier harus berupa angka!");
            } catch (Exception ex) {
                lblStatusBar.setText("Error: " + ex.getMessage());
            }
        });

        btnCekKue.setOnAction(e -> {
            try {
                String info = toko.cariKueEksakTeks(tfCari.getText());
                lblStatusBar.setText(info);
            } catch (ProdukKueTidakDitemukanException ex) {
                lblStatusBar.setText("Error: " + ex.getMessage());
            }
        });

        // Events - Pelanggan
        btnTambahPelanggan.setOnAction(e -> {
            String id = tfIdPelanggan.getText().trim();
            String nama = tfNamaPelanggan.getText().trim();
            if (id.isEmpty() || nama.isEmpty()) {
                lblStatusBar.setText("Gagal: ID dan Nama pelanggan wajib diisi!");
                return;
            }
            toko.tambahPelanggan(new Pelanggan(id, nama));
            tfIdPelanggan.clear();
            tfNamaPelanggan.clear();
            perbaruiTampilanData();
            lblStatusBar.setText("Pelanggan \"" + nama + "\" berhasil ditambahkan.");
        });

        btnCariPelanggan.setOnAction(e -> {
            String hasilCari = toko.cariPelangganTeks(tfIdPelanggan.getText());
            lblStatusBar.setText(hasilCari);
        });

        // Events - Transaksi (Multi-kue untuk 1 pelanggan)
        btnTambahItem.setOnAction(e -> {
            int idxKue = cbPilihKue.getSelectionModel().getSelectedIndex();
            if (idxKue < 0) {
                lblStatusBar.setText("Gagal: Pilih kue terlebih dahulu!");
                return;
            }
            try {
                double jumlahBeli = Double.parseDouble(tfJumlahBeli.getText().trim());
                if (jumlahBeli <= 0) {
                    lblStatusBar.setText("Gagal: Jumlah/berat/tier harus lebih dari 0!");
                    return;
                }
                Kue kueDipilih = toko.getKueInt(idxKue);
                daftarKeranjang.add(new ItemKeranjang(kueDipilih, jumlahBeli));
                perbaruiTampilanKeranjang();
                tfJumlahBeli.setText("1");
                lblStatusBar.setText("Ditambahkan ke daftar beli: " + kueDipilih.getNama() + " (" + jumlahBeli + ").");
            } catch (NumberFormatException ex) {
                lblStatusBar.setText("Error: Jumlah / berat / tier pembelian harus berupa angka!");
            }
        });

        btnKosongkanDaftar.setOnAction(e -> {
            daftarKeranjang.clear();
            perbaruiTampilanKeranjang();
            lblStatusBar.setText("Daftar kue yang akan dibeli dikosongkan.");
        });

        btnProsesBeli.setOnAction(e -> {
            int idxPelanggan = cbPilihPelanggan.getSelectionModel().getSelectedIndex();
            if (idxPelanggan < 0) {
                lblStatusBar.setText("Gagal: Pilih pelanggan terlebih dahulu!");
                return;
            }

            Pelanggan plg = toko.getSemuaPelangganList().get(idxPelanggan);

            // Jika daftar beli kosong, tetap bisa memproses kue yang sedang dipilih di ComboBox
            if (daftarKeranjang.isEmpty()) {
                int idxKue = cbPilihKue.getSelectionModel().getSelectedIndex();
                if (idxKue < 0) {
                    lblStatusBar.setText("Gagal: Tambahkan kue ke daftar beli atau pilih kue terlebih dahulu!");
                    return;
                }
                try {
                    double jumlahBeli = Double.parseDouble(tfJumlahBeli.getText().trim());
                    Kue kueDipilih = toko.getKueInt(idxKue);
                    String hasil = TransaksiPembelian.prosesBeli(plg, kueDipilih, jumlahBeli);
                    perbaruiTampilanData();
                    lblStatusBar.setText(hasil);
                } catch (NumberFormatException ex) {
                    lblStatusBar.setText("Error: Jumlah / berat / tier pembelian harus berupa angka!");
                }
                return;
            }

            int sukses = 0;
            String pesanTerakhir = "";
            for (ItemKeranjang item : new ArrayList<>(daftarKeranjang)) {
                String hasil = TransaksiPembelian.prosesBeli(plg, item.kue, item.jumlah);
                pesanTerakhir = hasil;
                if (!hasil.startsWith("Gagal:")) {
                    sukses++;
                }
            }

            daftarKeranjang.clear();
            perbaruiTampilanData();
            if (sukses > 0) {
                lblStatusBar.setText("Selesai memproses " + sukses + " item untuk " + plg.getNama() + ".");
            } else {
                lblStatusBar.setText(pesanTerakhir);
            }
        });

        // Events - Sidebar & Navigasi
        btnSimpan.setOnAction(e -> {
            toko.simpanDataKeFile();
            lblStatusBar.setText("Data tersimpan ke data_bakery.dat.");
        });

        btnRefresh.setOnAction(e -> {
            tfCari.clear();
            perbaruiTampilanData();
            lblStatusBar.setText("Data etalase, pelanggan, dan transaksi dimuat ulang.");
        });

        btnLogout.setOnAction(e -> {
            toko.simpanDataKeFile();
            primaryStage.setTitle("Smart Bakery Store - Login Kasir");
            primaryStage.setScene(sceneLogin);
            primaryStage.setResizable(false);
            primaryStage.setMinWidth(420);
            primaryStage.setMinHeight(310);
            primaryStage.centerOnScreen();
        });

        tfCari.setOnKeyReleased(e -> {
            String kata = tfCari.getText();
            taEtalase.setText(toko.cariKueLiveTeks(kata));
            lblStatusBar.setText("Filter pencarian: \"" + kata + "\"");
        });

        btnTambah.setOnMouseEntered(e ->
                btnTambah.setStyle("-fx-background-color: #166534; -fx-text-fill: white; -fx-font-weight: bold;"));
        btnTambah.setOnMouseExited(e ->
                btnTambah.setStyle("-fx-background-color: #15803d; -fx-text-fill: white; -fx-font-weight: bold;"));

        taEtalase.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                tfCari.clear();
                perbaruiTampilanData();
                lblStatusBar.setText("Double-click: Etalase diperbarui.");
            }
        });

        Scene scene = new Scene(rootDashboard, 880, 580);
        return scene;
    }

    private void perbaruiTampilanKeranjang() {
        if (daftarKeranjang.isEmpty()) {
            taKeranjang.setText("Daftar beli masih kosong. Pilih kue & jumlah lalu klik 'Tambah ke Daftar Beli'.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < daftarKeranjang.size(); i++) {
            ItemKeranjang item = daftarKeranjang.get(i);
            sb.append(i + 1).append(". ").append(item.kue.getNama())
              .append(" | Jumlah: ").append(item.jumlah).append("\n");
        }
        taKeranjang.setText(sb.toString());
    }

    private void perbaruiTampilanData() {
        taEtalase.setText(toko.getEtalaseTeks());
        taPelanggan.setText(toko.getDaftarPelangganTeks());
        taTransaksi.setText(toko.getRiwayatTransaksiTeks());
        perbaruiTampilanKeranjang();

        lblStatistik.setText(
                "Toko: " + toko.getNamaToko() + "\n"
                + "Dapur: " + toko.getInfoDapur() + "\n"
                + "Total Kue      : " + toko.getJumlahKue() + "\n"
                + "Total Pelanggan: " + toko.getJumlahPelanggan()
        );

        cbPilihPelanggan.getItems().clear();
        for (Pelanggan p : toko.getSemuaPelangganList()) {
            cbPilihPelanggan.getItems().add(p.getIdPelanggan() + " - " + p.getNama());
        }
        if (!cbPilihPelanggan.getItems().isEmpty() && cbPilihPelanggan.getSelectionModel().isEmpty()) {
            cbPilihPelanggan.getSelectionModel().selectFirst();
        }

        cbPilihKue.getItems().clear();
        for (Kue k : toko.getDaftarKue()) {
            cbPilihKue.getItems().add(k.getNama() + " (Rp " + String.format("%.0f", k.hitungHarga()) + ")");
        }
        if (!cbPilihKue.getItems().isEmpty() && cbPilihKue.getSelectionModel().isEmpty()) {
            cbPilihKue.getSelectionModel().selectFirst();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}