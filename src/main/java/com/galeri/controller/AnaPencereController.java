package com.galeri.controller;

import com.galeri.model.Arac;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.FontWeight;

import java.io.IOException;
import java.net.URL;
import java.util.List;

/** Sol menüdeki düğmelere basınca orta alana ilgili sayfayı (FXML) yükler. */
public class AnaPencereController {

    @FXML private VBox pnlSidebar;
    @FXML private StackPane pnlLogoIkon;
    @FXML private Label lblLogo;
    @FXML private Label lblLogoAlt;
    @FXML private StackPane icerikAlani;
    @FXML private Button btnDashboard;
    @FXML private Button btnAraclar;
    @FXML private Button btnMusteriler;
    @FXML private Button btnKiralama;

    private List<Button> menuButonlari;

    @FXML
    private void initialize() {
        gorunumuUygula();
        menuButonlari = List.of(btnDashboard, btnAraclar, btnMusteriler, btnKiralama);
        GorunumYardimci.menuButonlariniHazirla(menuButonlari);
        dashboardAc(); // uygulama açılınca ilk sayfa
    }

    private void gorunumuUygula() {
        pnlSidebar.setBackground(new Background(new BackgroundFill(
                Color.WHITE, CornerRadii.EMPTY, Insets.EMPTY)));
        pnlSidebar.setBorder(new Border(new BorderStroke(
                Color.web("#E2E8F0"), BorderStrokeStyle.SOLID, CornerRadii.EMPTY, new BorderWidths(0, 1, 0, 0))));

        GorunumYardimci.kutu(pnlLogoIkon, "#0B3B6B", null, 8, 0, Insets.EMPTY);
        GorunumYardimci.yazi(lblLogo, "#0F172A", 16, FontWeight.BOLD);
        GorunumYardimci.yazi(lblLogoAlt, "#64748B", 11.5, FontWeight.NORMAL);
        GorunumYardimci.sayfaArkaplani(icerikAlani);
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

            GorunumYardimci.menuAktifSec(menuButonlari, aktifDugme);

            return loader.getController();
        } catch (IOException e) {
            UiYardimci.hata("Sayfa yüklenemedi: " + e.getMessage());
            return null;
        }
    }
}