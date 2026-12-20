package com.galeri;

import com.galeri.controller.UiYardimci;
import com.galeri.database.VeritabaniBaglantisi;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.sql.SQLException;

/** Uygulamanın giriş noktası: veritabanını hazırlar, ana pencereyi açar. */
public class Main extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        try {
            // Tablolar yoksa otomatik oluşturulur.
            VeritabaniBaglantisi.getInstance().tablolariOlustur();
        } catch (SQLException e) {
            UiYardimci.hata("Veritabanı hazırlanamadı:\n" + e.getMessage());
            Platform.exit();
            return;
        }

        Parent kok = FXMLLoader.load(getClass().getResource("/view/ana-pencere.fxml"));
        stage.setTitle("Araç Kiralama ve Oto Galeri Yönetim Sistemi");
        stage.setScene(new Scene(kok));
        stage.setMinWidth(1050);
        stage.setMinHeight(660);
        stage.show();
    }

    @Override
    public void stop() {
        VeritabaniBaglantisi.getInstance().kapat();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
