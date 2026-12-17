package com.mycompany.smartbakerystore.view;

import java.util.List;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TextInputDialog;

/**
 * Kelas utilitas tampilan dialog JavaFX untuk lapisan View/Controller.
 *
 * @author Cindy Oktia
 * @version 2.0
 */
public class DialogHelper {
    public static void tampilkanAlert(AlertType tipe, String judul, String header, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(header);
        alert.setContentText(pesan);
        alert.showAndWait();
    }

    public static void tampilkanAlert(AlertType tipe, String judul, String pesan) {
        tampilkanAlert(tipe, judul, null, pesan);
    }

    public static boolean tampilkanKonfirmasi(String judul, String header, String pesan) {
        Alert konfirmasi = new Alert(AlertType.CONFIRMATION);
        konfirmasi.setTitle(judul);
        konfirmasi.setHeaderText(header);
        konfirmasi.setContentText(pesan);
        Optional<ButtonType> hasil = konfirmasi.showAndWait();
        return hasil.isPresent() && hasil.get() == ButtonType.OK;
    }

    public static Optional<String> tampilkanInputTeks(String judul, String header, String prompt, String defaultVal) {
        TextInputDialog dialog = new TextInputDialog(defaultVal);
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(prompt);
        return dialog.showAndWait();
    }

    public static <T> Optional<T> tampilkanPilihan(String judul, String header, String prompt, T defaultVal, List<T> opsi) {
        ChoiceDialog<T> dialog = new ChoiceDialog<>(defaultVal, opsi);
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(prompt);
        return dialog.showAndWait();
    }
}
