package com.galeri.controller;

import com.galeri.database.AracDAO;
import com.galeri.model.Arac;
import com.galeri.model.AracDurumu;
import javafx.beans.value.ChangeListener;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.sql.SQLException;
import java.util.Locale;
import java.util.Set;

/** Araç ekleme, düzenleme ve büyük görselli detay modal penceresi kontrolcüsü. */
public class AracFormController {

    @FXML private VBox pnlKok;
    @FXML private Label lblBaslik;
    @FXML private Label lblAltBaslik;

    @FXML private HBox pnlUstKart;
    @FXML private StackPane pnlOnizleme;
    @FXML private StackPane pnlResimKlip;
    @FXML private ImageView imgOnizleme;
    @FXML private Label lblOnizlemeDurum;
    @FXML private TextField txtGorselUrl;
    @FXML private Button btnOnizle;
    @FXML private Label lblUrlIpucu;

    @FXML private ComboBox<String> cmbTip;
    @FXML private ComboBox<AracDurumu> cmbDurum;
    @FXML private TextField txtGunlukUcret;

    @FXML private VBox pnlAltKart;
    @FXML private Label lblBolumBaslik;
    @FXML private TextField txtMarka;
    @FXML private TextField txtModel;
    @FXML private TextField txtPlaka;
    @FXML private ComboBox<String> cmbYakitTuru;
    @FXML private TextField txtModelYili;
    @FXML private TextField txtRenk;
    @FXML private TextField txtKilometre;
    @FXML private TextField txtMotorHacmi;
    @FXML private TextField txtBeygirGucu;
    @FXML private TextField txtHiz;
    @FXML private TextField txtKoltukSayisi;
    @FXML private TextField txtKapiSayisi;
    @FXML private Button btnIptal;
    @FXML private Button btnKaydet;

    private final AracDAO aracDAO = new AracDAO();
    private Stage stage;
    private Arac duzenlenenArac;
    private boolean kaydedildi;
    private String kaydedilenUrl = "";

    private Image aktifOnizleme;
    private final ChangeListener<Boolean> hataDinleyici = (obs, eski, hatali) -> {
        if (Boolean.TRUE.equals(hatali)) {
            imgOnizleme.setImage(null);
            lblOnizlemeDurum.setText("Görsel yüklenemedi\n(Bağlantıyı veya formatı kontrol edin)");
            lblOnizlemeDurum.setVisible(true);
        }
    };
    private final ChangeListener<Number> ilerlemeDinleyici = (obs, eski, ilerleme) -> {
        if (ilerleme.doubleValue() >= 1.0 && aktifOnizleme != null && !aktifOnizleme.isError()) {
            lblOnizlemeDurum.setVisible(false);
        }
    };

    @FXML
    private void initialize() {
        gorunumuUygula();

        cmbTip.setItems(FXCollections.observableArrayList(Arac.TIPLER));
        cmbDurum.setItems(FXCollections.observableArrayList(AracDurumu.BOSTA, AracDurumu.BAKIMDA));
        cmbYakitTuru.setItems(FXCollections.observableArrayList(Arac.YAKIT_TURLERI));

        cmbTip.getSelectionModel().selectFirst();
        cmbDurum.setValue(AracDurumu.BOSTA);
        cmbYakitTuru.getSelectionModel().selectFirst();

        // Görsel önizlemesini yuvarlatılmış köşelerle kırp
        Rectangle klip = new Rectangle(250, 140);
        klip.setArcWidth(16);
        klip.setArcHeight(16);
        pnlResimKlip.setClip(klip);

        // URL kutusundan çıkınca otomatik önizle
        txtGorselUrl.focusedProperty().addListener((obs, eski, odakta) -> {
            if (!odakta) {
                gorselOnizle();
            }
        });
    }

    private void gorunumuUygula() {
        GorunumYardimci.sayfaArkaplani(pnlKok);
        GorunumYardimci.yazi(lblBaslik, "#0F172A", 20, FontWeight.BOLD);
        GorunumYardimci.yazi(lblAltBaslik, "#64748B", 12.5, FontWeight.NORMAL);

        GorunumYardimci.kartStili(pnlUstKart, 12);
        GorunumYardimci.kartStili(pnlAltKart, 12);
        GorunumYardimci.kutu(pnlOnizleme, "#F8FAFC", "#E2E8F0", 10, 1, Insets.EMPTY);

        GorunumYardimci.yazi(lblOnizlemeDurum, "#64748B", 12, FontWeight.NORMAL);
        GorunumYardimci.yazi(lblUrlIpucu, "#64748B", 11, FontWeight.NORMAL);
        GorunumYardimci.yazi(lblBolumBaslik, "#0F172A", 14, FontWeight.BOLD);

        GorunumYardimci.alanEtiketleriniStille(pnlUstKart, Set.of(lblOnizlemeDurum, lblUrlIpucu));
        GorunumYardimci.alanEtiketleriniStille(pnlAltKart, Set.of(lblBolumBaslik));

        GorunumYardimci.ikincilButon(btnOnizle);
        GorunumYardimci.ikincilButon(btnIptal);
        GorunumYardimci.birincilButon(btnKaydet);

        for (TextField alan : new TextField[]{
                txtGorselUrl, txtGunlukUcret, txtMarka, txtModel, txtPlaka,
                txtModelYili, txtRenk, txtKilometre, txtMotorHacmi,
                txtBeygirGucu, txtHiz, txtKoltukSayisi, txtKapiSayisi}) {
            GorunumYardimci.girdiStili(alan);
        }
        GorunumYardimci.girdiStili(cmbTip);
        GorunumYardimci.girdiStili(cmbDurum);
        GorunumYardimci.girdiStili(cmbYakitTuru);
    }

    public void setStage(Stage stage) {
        this.stage = stage;
        stage.setOnHidden(e -> onizlemeDinleyicileriniTemizle());
    }

    /** Düzenleme modu için mevcut aracı forma yükler; null verilirse yeni araç ekleme modu açılır. */
    public void setArac(Arac arac) {
        this.duzenlenenArac = arac;
        if (arac == null) {
            lblBaslik.setText("Yeni Araç Ekle");
            lblAltBaslik.setText("Araç görsel bağlantısını ve teknik özelliklerini girin.");
            btnKaydet.setText("Aracı Ekle");
            return;
        }

        lblBaslik.setText(arac.getMarka() + " " + arac.getModel());
        btnKaydet.setText("Değişiklikleri Kaydet");

        if (arac.getDurum() == AracDurumu.KIRADA) {
            cmbDurum.setItems(FXCollections.observableArrayList(AracDurumu.values()));
            cmbDurum.setDisable(true);
            lblAltBaslik.setText(arac.getPlaka() + " · Araç kirada olduğu için durumu yalnızca iade işlemiyle değişir.");
        } else {
            cmbDurum.setItems(FXCollections.observableArrayList(AracDurumu.BOSTA, AracDurumu.BAKIMDA));
            cmbDurum.setDisable(false);
            lblAltBaslik.setText(arac.getPlaka() + " · Araç detaylarını güncelleyip kaydedebilirsiniz.");
        }

        cmbTip.setValue(arac.getTip());
        cmbDurum.setValue(arac.getDurum());
        txtGunlukUcret.setText(String.format(Locale.ROOT, "%.2f", arac.getGunlukUcret()));
        txtMarka.setText(arac.getMarka());
        txtModel.setText(arac.getModel());
        txtPlaka.setText(arac.getPlaka());
        cmbYakitTuru.setValue(arac.getYakitTuru());
        txtModelYili.setText(arac.getModelYili() > 0 ? String.valueOf(arac.getModelYili()) : "");
        txtRenk.setText(arac.getRenk());
        txtKilometre.setText(String.valueOf(arac.getKilometre()));
        txtMotorHacmi.setText(arac.getMotorHacmi());
        txtBeygirGucu.setText(arac.getBeygirGucu() > 0 ? String.valueOf(arac.getBeygirGucu()) : "");
        txtHiz.setText(arac.getHiz() > 0 ? String.valueOf(arac.getHiz()) : "");
        txtKoltukSayisi.setText(arac.getKoltukSayisi() > 0 ? String.valueOf(arac.getKoltukSayisi()) : "");
        txtKapiSayisi.setText(arac.getKapiSayisi() > 0 ? String.valueOf(arac.getKapiSayisi()) : "");
        txtGorselUrl.setText(arac.getGorselUrl());

        gorselOnizle();
    }

    public boolean isKaydedildi() {
        return kaydedildi;
    }

    public String getKaydedilenUrl() {
        return kaydedilenUrl;
    }

    @FXML
    private void gorselOnizle() {
        onizlemeDinleyicileriniTemizle();
        String ham = txtGorselUrl.getText();
        if (ham == null || ham.isBlank()) {
            imgOnizleme.setImage(null);
            lblOnizlemeDurum.setText("Görsel önizlemesi\nURL girip 'Önizle'ye basın");
            lblOnizlemeDurum.setVisible(true);
            return;
        }

        String temiz = ham.trim();
        String kucuk = temiz.toLowerCase(Locale.ROOT);
        if (!kucuk.startsWith("http://") && !kucuk.startsWith("https://")) {
            imgOnizleme.setImage(null);
            lblOnizlemeDurum.setText("Bağlantı http:// veya https://\nile başlamalıdır");
            lblOnizlemeDurum.setVisible(true);
            return;
        }

        try {
            Image gorsel = new Image(temiz, 600, 400, true, true, true);
            aktifOnizleme = gorsel;
            imgOnizleme.setImage(gorsel);

            if (gorsel.isError()) {
                imgOnizleme.setImage(null);
                lblOnizlemeDurum.setText("Görsel yüklenemedi\n(Bağlantıyı kontrol edin)");
                lblOnizlemeDurum.setVisible(true);
            } else if (gorsel.getProgress() >= 1.0) {
                lblOnizlemeDurum.setVisible(false);
            } else {
                lblOnizlemeDurum.setText("Yükleniyor...");
                lblOnizlemeDurum.setVisible(true);
                gorsel.errorProperty().addListener(hataDinleyici);
                gorsel.progressProperty().addListener(ilerlemeDinleyici);
            }
        } catch (IllegalArgumentException e) {
            imgOnizleme.setImage(null);
            lblOnizlemeDurum.setText("Geçersiz görsel bağlantısı");
            lblOnizlemeDurum.setVisible(true);
        }
    }

    @FXML
    private void kaydet() {
        try {
            int id = (duzenlenenArac == null) ? 0 : duzenlenenArac.getId();
            Arac arac = formdanArac(id);

            if (duzenlenenArac == null) {
                if (arac.getDurum() == AracDurumu.KIRADA) {
                    UiYardimci.uyari("Yeni araç 'Kirada' olarak eklenemez. 'Boşta' seçip Kiralama ekranından kiralayın.");
                    return;
                }
                aracDAO.ekle(arac);
            } else {
                if (duzenlenenArac.getDurum() == AracDurumu.KIRADA && arac.getDurum() != AracDurumu.KIRADA) {
                    UiYardimci.uyari("Kiradaki aracın durumu elle değiştirilemez. Önce Kiralama ekranından iade alın.");
                    return;
                }
                if (duzenlenenArac.getDurum() != AracDurumu.KIRADA && arac.getDurum() == AracDurumu.KIRADA) {
                    UiYardimci.uyari("Araç 'Kirada' durumuna sadece Kiralama ekranından geçer.");
                    return;
                }
                aracDAO.guncelle(arac);
            }

            kaydedilenUrl = arac.getGorselUrl();
            kaydedildi = true;
            if (stage != null) {
                stage.close();
            }
        } catch (IllegalArgumentException e) {
            UiYardimci.uyari(e.getMessage());
        } catch (SQLException e) {
            UiYardimci.hata(UiYardimci.veritabaniHatasi(e));
        }
    }

    @FXML
    private void iptal() {
        if (stage != null) {
            stage.close();
        }
    }

    private Arac formdanArac(int id) {
        double ucret;
        try {
            ucret = Double.parseDouble(txtGunlukUcret.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Günlük ücret sayı olmalıdır (örn. 1500 veya 1500,50).");
        }

        int modelYili = tamSayiOku(txtModelYili, "Model yılı");
        int kilometre = tamSayiOku(txtKilometre, "Kilometre");
        int beygirGucu = tamSayiOku(txtBeygirGucu, "Beygir gücü");
        int hiz = tamSayiOku(txtHiz, "Maksimum hız");
        int koltukSayisi = tamSayiOku(txtKoltukSayisi, "Koltuk sayısı");
        int kapiSayisi = tamSayiOku(txtKapiSayisi, "Kapı sayısı");

        return Arac.olustur(
                cmbTip.getValue(),
                id,
                txtMarka.getText(),
                txtModel.getText(),
                txtPlaka.getText(),
                ucret,
                cmbDurum.getValue(),
                cmbYakitTuru.getValue(),
                hiz,
                koltukSayisi,
                kapiSayisi,
                modelYili,
                txtRenk.getText(),
                kilometre,
                txtMotorHacmi.getText(),
                beygirGucu,
                txtGorselUrl.getText());
    }

    private int tamSayiOku(TextField alan, String alanAdi) {
        String metin = alan.getText();
        if (metin == null || metin.isBlank()) {
            return 0;
        }
        try {
            return Integer.parseInt(metin.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(alanAdi + " tam sayı olmalıdır.");
        }
    }

    private void onizlemeDinleyicileriniTemizle() {
        if (aktifOnizleme != null) {
            aktifOnizleme.errorProperty().removeListener(hataDinleyici);
            aktifOnizleme.progressProperty().removeListener(ilerlemeDinleyici);
            aktifOnizleme = null;
        }
    }
}