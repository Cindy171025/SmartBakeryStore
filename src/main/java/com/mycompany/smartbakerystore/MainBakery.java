package com.mycompany.smartbakerystore;

import com.mycompany.smartbakerystore.controller.DashboardController;
import com.mycompany.smartbakerystore.model.SmartBakeryStore;
import com.mycompany.smartbakerystore.view.DialogHelper;
import java.io.IOException;
import java.util.Optional;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

/**
 * Bootstrapper utama aplikasi SmartBakeryStore dengan arsitektur MVC.
 * Menangani autentikasi login awal, inisialisasi Model, pemuatan FXML,
 * penyuntikan Model ke Controller, serta shortcut keyboard.
 *
 * @author Cindy Oktia
 * @version 2.1
 */
public class MainBakery extends Application {
    private static final String PATH_DASHBOARD_FXML = "/fxml/DashboardView.fxml";
    private static final String JUDUL_WINDOW = "Smart Bakery Store - MVC";
    private static final double LEBAR_WINDOW = 980.0;
    private static final double TINGGI_WINDOW = 680.0;

    private static final String USERNAME_VALID = "bakerycindy";
    private static final String PASSWORD_VALID = "cindy17";
    private static final int MAKS_PERCOBAAN_LOGIN = 3;

    private SmartBakeryStore toko;

    /**
     * Memulai aplikasi setelah melewati proses login username dan password.
     *
     * @param primaryStage stage utama JavaFX
     */
    @Override
    public void start(Stage primaryStage) {
        if (!prosesLoginBerhasil()) {
            Platform.exit();
            return;
        }

        toko = new SmartBakeryStore("Smart Bakery Store");
        muatDataAwal();

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(PATH_DASHBOARD_FXML));
            Parent root = loader.load();

            DashboardController controller = loader.getController();
            controller.setToko(toko);

            Scene scene = new Scene(root, LEBAR_WINDOW, TINGGI_WINDOW);
            pasangShortcut(scene, primaryStage, controller);

            primaryStage.setTitle(JUDUL_WINDOW);
            primaryStage.setScene(scene);
            primaryStage.show();
        } catch (IOException e) {
            DialogHelper.tampilkanAlert(
                    AlertType.ERROR,
                    "Gagal Memuat View",
                    "Tidak dapat memuat berkas FXML: " + PATH_DASHBOARD_FXML,
                    e.getMessage()
            );
        }
    }

    /**
     * Menampilkan dialog login username dan password sebelum masuk ke dashboard.
     *
     * @return {@code true} jika kredensial valid, {@code false} jika dibatalkan atau gagal
     */
    private boolean prosesLoginBerhasil() {
        int percobaan = 0;
        while (percobaan < MAKS_PERCOBAAN_LOGIN) {
            Dialog<String[]> dialog = new Dialog<>();
            dialog.setTitle("Login - Smart Bakery Store");
            dialog.setHeaderText("Masuk ke Dashboard Toko Kue\n(Username: bakerycindy | Password: cindy17)");

            ButtonType btnMasuk = new ButtonType("Masuk", ButtonBar.ButtonData.OK_DONE);
            dialog.getDialogPane().getButtonTypes().addAll(btnMasuk, ButtonType.CANCEL);

            TextField txtUsername = new TextField();
            txtUsername.setPromptText("Masukkan username");

            PasswordField txtPassword = new PasswordField();
            txtPassword.setPromptText("Masukkan password");

            GridPane grid = new GridPane();
            grid.setHgap(10);
            grid.setVgap(10);
            grid.setPadding(new Insets(16));
            grid.add(new Label("Username:"), 0, 0);
            grid.add(txtUsername, 1, 0);
            grid.add(new Label("Password:"), 0, 1);
            grid.add(txtPassword, 1, 1);

            dialog.getDialogPane().setContent(grid);
            Platform.runLater(txtUsername::requestFocus);

            dialog.setResultConverter(button -> {
                if (button == btnMasuk) {
                    return new String[]{
                            txtUsername.getText() != null ? txtUsername.getText().trim() : "",
                            txtPassword.getText() != null ? txtPassword.getText() : ""
                    };
                }
                return null;
            });

            Optional<String[]> hasil = dialog.showAndWait();
            if (hasil.isEmpty()) {
                return false;
            }

            String userInput = hasil.get()[0];
            String passInput = hasil.get()[1];
            if (USERNAME_VALID.equals(userInput) && PASSWORD_VALID.equals(passInput)) {
                return true;
            }

            percobaan++;
            int sisa = MAKS_PERCOBAAN_LOGIN - percobaan;
            if (sisa > 0) {
                DialogHelper.tampilkanAlert(
                        AlertType.WARNING,
                        "Login Gagal",
                        "Username atau password salah. Sisa percobaan: " + sisa + "x."
                );
            } else {
                DialogHelper.tampilkanAlert(
                        AlertType.ERROR,
                        "Akses Ditolak",
                        "Batas percobaan login telah habis."
                );
            }
        }
        return false;
    }

    /**
     * Memuat data tersimpan dari berkas serialisasi saat aplikasi dibuka.
     * Jika berkas belum ada atau berasal dari struktur paket lama, mulai dari data kosong
     * tanpa mengganggu tampilan awal pengguna.
     */
    private void muatDataAwal() {
        try {
            toko.muatDataDariFile();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Info muat data awal: " + e.getMessage());
        }
    }

    /**
     * Memasang shortcut Ctrl+S untuk menyimpan data dan ESC untuk menutup aplikasi.
     *
     * @param scene      scene aktif
     * @param stage      stage utama
     * @param controller controller dashboard
     */
    private void pasangShortcut(Scene scene, Stage stage, DashboardController controller) {
        scene.getAccelerators().put(
                new KeyCodeCombination(KeyCode.S, KeyCombination.CONTROL_DOWN),
                controller::handleSimpanData
        );
        scene.getAccelerators().put(
                new KeyCodeCombination(KeyCode.ESCAPE),
                stage::close
        );
    }

    /**
     * Titik masuk utama program.
     *
     * @param args argumen baris perintah
     */
    public static void main(String[] args) {
        launch(args);
    }
}
