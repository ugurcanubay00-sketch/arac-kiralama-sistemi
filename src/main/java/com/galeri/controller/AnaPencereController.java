package com.galeri.controller;

import com.galeri.model.Arac;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.net.URL;
import java.util.List;

/** Sol menüdeki düğmelere basınca orta alana ilgili sayfayı (FXML) yükler. */
public class AnaPencereController {

    @FXML private StackPane icerikAlani;
    @FXML private Button btnDashboard;
    @FXML private Button btnAraclar;
    @FXML private Button btnMusteriler;
    @FXML private Button btnKiralama;

    @FXML
    private void initialize() {
        dashboardAc(); // uygulama açılınca ilk sayfa
    }

    @FXML
    private void dashboardAc() {
        sayfaYukle("/view/dashboard.fxml", btnDashboard);
    }

    @FXML
    private void araclarAc() {
        Object controller = sayfaYukle("/view/arac.fxml", btnAraclar);
        if (controller instanceof AracController aracController) {
            aracController.setKiralaYonlendirici(this::kiralamaEkraniAc);
        }
    }

    @FXML
    private void musterilerAc() {
        sayfaYukle("/view/musteri.fxml", btnMusteriler);
    }

    @FXML
    private void kiralamaAc() {
        sayfaYukle("/view/kiralama.fxml", btnKiralama);
    }

    /** Araçlar ekranındaki "Kirala" butonundan çağrılır; aracı Kiralama ekranına seçili olarak aktarır. */
    public void kiralamaEkraniAc(Arac arac) {
        Object controller = sayfaYukle("/view/kiralama.fxml", btnKiralama);
        if (controller instanceof KiralamaController kiralamaController && arac != null) {
            kiralamaController.aracSec(arac);
        }
    }

    /** Sayfayı her seferinde yeniden yüklediğimiz için veriler hep güncel görünür. */
    private Object sayfaYukle(String fxmlYolu, Button aktifDugme) {
        try {
            URL kaynak = getClass().getResource(fxmlYolu);
            if (kaynak == null) {
                UiYardimci.hata("Sayfa dosyası bulunamadı: " + fxmlYolu);
                return null;
            }

            FXMLLoader loader = new FXMLLoader(kaynak);
            Node sayfa = loader.load();
            icerikAlani.getChildren().setAll(sayfa);

            for (Button b : List.of(btnDashboard, btnAraclar, btnMusteriler, btnKiralama)) {
                b.getStyleClass().removeAll("aktif");
            }
            aktifDugme.getStyleClass().add("aktif");

            return loader.getController();
        } catch (IOException e) {
            UiYardimci.hata("Sayfa yüklenemedi: " + e.getMessage());
            return null;
        }
    }
}