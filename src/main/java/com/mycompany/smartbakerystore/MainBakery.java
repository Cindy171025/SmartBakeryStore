package com.mycompany.smartbakerystore;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class MainBakery extends Application {

    @Override
    public void start(Stage primaryStage) {
        try {
            URL fxmlLocation = getClass().getResource("/fxml/DashboardView.fxml");
            if (fxmlLocation == null) {
                throw new IOException("File /fxml/DashboardView.fxml tidak ditemukan di classpath.");
            }

            FXMLLoader loader = new FXMLLoader(fxmlLocation);
            Parent root = loader.load();

            DashboardController controller = loader.getController();
            SmartBakeryStore toko = new SmartBakeryStore("Smart Bakery Store");
            toko.muatDataDariFile();

            if (controller != null) {
                controller.setToko(toko);
            }

            Scene scene = new Scene(root);
            primaryStage.setTitle("Smart Bakery Store");
            primaryStage.setScene(scene);
            primaryStage.show();
        } catch (Exception e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Kesalahan Aplikasi");
            alert.setHeaderText("Gagal Membuka Halaman Utama");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}