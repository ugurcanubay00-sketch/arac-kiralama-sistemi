package com.galeri.controller;

import com.galeri.database.AracDAO;
import com.galeri.database.KiralamaDAO;
import com.galeri.database.MusteriDAO;
import com.galeri.model.Arac;
import com.galeri.model.AracDurumu;
import com.galeri.model.Kiralama;
import com.galeri.model.Musteri;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;
import javafx.scene.text.FontWeight;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Set;

/** Yeni kiralama oluşturma, tutarı otomatik hesaplama ve araç iade alma ekranı. */
public class KiralamaController {

    @FXML private VBox pnlKok;
    @FXML private Label lblBaslik;
    @FXML private VBox pnlFormKart;
    @FXML private Label lblFormBaslik;
    @FXML private VBox pnlOzetKart;
    @FXML private Label lblSureBaslik;
    @FXML private Label lblTutarBaslik;
    @FXML private Button btnKirala;
    @FXML private Label lblListeBaslik;
    @FXML private Button btnIadeAl;
    @FXML private Label lblBos;

    @FXML private ComboBox<Arac> cmbArac;
    @FXML private ComboBox<Musteri> cmbMusteri;
    @FXML private DatePicker dpBaslangic;
    @FXML private DatePicker dpBitis;
    @FXML private Label lblKural;
    @FXML private Label lblGunSayisi;
    @FXML private Label lblToplamTutar;

    @FXML private TableView<Kiralama> tblKiralamalar;
    @FXML private TableColumn<Kiralama, String> colArac;
    @FXML private TableColumn<Kiralama, String> colMusteri;
    @FXML private TableColumn<Kiralama, String> colBaslangic;
    @FXML private TableColumn<Kiralama, String> colBitis;
    @FXML private TableColumn<Kiralama, Number> colTutar;

    private final AracDAO aracDAO = new AracDAO();
    private final MusteriDAO musteriDAO = new MusteriDAO();
    private final KiralamaDAO kiralamaDAO = new KiralamaDAO();

    @FXML
    private void initialize() {
        gorunumuUygula();

        // Tablo sütunları
        colArac.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAracBilgisi()));
        colMusteri.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMusteriAdSoyad()));
        colBaslangic.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getBaslangicTarihi().format(UiYardimci.TARIH)));
        colBitis.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getBitisTarihi().format(UiYardimci.TARIH)));
        colTutar.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().getToplamTutar()));
        UiYardimci.paraSutunu(colTutar);

        // Takvim kuralları: geçmiş günler seçilemez; bitiş, başlangıçtan en az 1 gün sonra olmalı.
        dpBaslangic.setEditable(false);
        dpBitis.setEditable(false);
        dpBaslangic.setConverter(UiYardimci.tarihDonusturucu());
        dpBitis.setConverter(UiYardimci.tarihDonusturucu());
        dpBaslangic.setDayCellFactory(dp -> new DateCell() {
            @Override
            public void updateItem(LocalDate gun, boolean bos) {
                super.updateItem(gun, bos);
                setDisable(bos || gun.isBefore(LocalDate.now()));
            }
        });
        dpBitis.setDayCellFactory(dp -> new DateCell() {
            @Override
            public void updateItem(LocalDate gun, boolean bos) {
                super.updateItem(gun, bos);
                LocalDate baslangic = dpBaslangic.getValue();
                setDisable(bos || baslangic == null || !gun.isAfter(baslangic));
            }
        });
        dpBaslangic.setValue(LocalDate.now());

        // Araç, başlangıç veya bitiş değişince tutar OTOMATİK yeniden hesaplanır.
        cmbArac.valueProperty().addListener((gozlem, eski, yeni) -> hesapla());
        dpBaslangic.valueProperty().addListener((gozlem, eski, yeni) -> hesapla());
        dpBitis.valueProperty().addListener((gozlem, eski, yeni) -> hesapla());

        listeleriYenile();
        hesapla();
    }

    private void gorunumuUygula() {
        GorunumYardimci.sayfaArkaplani(pnlKok);
        GorunumYardimci.yazi(lblBaslik, "#0F172A", 24, FontWeight.BOLD);

        // Sol form kartı
        GorunumYardimci.kartStili(pnlFormKart, 12);
        GorunumYardimci.yazi(lblFormBaslik, "#0F172A", 16, FontWeight.BOLD);
        GorunumYardimci.yazi(lblKural, "#64748B", 12.5, FontWeight.NORMAL);
        GorunumYardimci.alanEtiketleriniStille(pnlFormKart, Set.of(lblFormBaslik, lblKural));

        for (Control girdi : new Control[]{cmbArac, cmbMusteri, dpBaslangic, dpBitis}) {
            GorunumYardimci.girdiStili(girdi);
        }

        // Sağ sarı özet kartı (gölgeyi kartStili'nden alıp rengi sıcak sarıya çevirir)
        GorunumYardimci.kartStili(pnlOzetKart, 12);
        GorunumYardimci.kutu(pnlOzetKart, "#FFFBEB", "#FDE68A", 12, 1);
        GorunumYardimci.yazi(lblSureBaslik, "#92400E", 12.5, FontWeight.SEMI_BOLD);
        GorunumYardimci.yazi(lblGunSayisi, "#0F172A", 17, FontWeight.BOLD);
        GorunumYardimci.yazi(lblTutarBaslik, "#92400E", 12.5, FontWeight.SEMI_BOLD);
        GorunumYardimci.yazi(lblToplamTutar, "#78350F", 24, FontWeight.BOLD);
        GorunumYardimci.birincilButon(btnKirala);

        // Alt liste bölümü
        GorunumYardimci.yazi(lblListeBaslik, "#0F172A", 16, FontWeight.BOLD);
        GorunumYardimci.tehlikeButon(btnIadeAl);
        GorunumYardimci.yazi(lblBos, "#64748B", 12.5, FontWeight.NORMAL);
    }

    /** Araçlar ekranındaki "Kirala" butonundan çağrılır; ilgili aracı seçim kutusunda seçer. */
    public void aracSec(Arac arac) {
        if (arac == null || arac.getDurum() != AracDurumu.BOSTA) {
            return;
        }
        for (Arac aday : cmbArac.getItems()) {
            if (aday.getId() == arac.getId()) {
                cmbArac.getSelectionModel().select(aday);
                hesapla();
                cmbMusteri.requestFocus();
                return;
            }
        }
    }

    @FXML
    private void kirala() {
        Arac arac = cmbArac.getValue();
        Musteri musteri = cmbMusteri.getValue();
        if (arac == null || musteri == null) {
            UiYardimci.uyari("Lütfen boştaki araçlardan birini ve bir müşteri seçin.");
            return;
        }
        try {
            LocalDate baslangic = dpBaslangic.getValue();
            LocalDate bitis = dpBitis.getValue();
            if (baslangic == null || bitis == null) {
                UiYardimci.uyari("Başlangıç ve bitiş tarihini seçin.");
                return;
            }
            // Kiralama nesnesi tarihleri kendisi de kontrol eder (bitiş > başlangıç).
            Kiralama kiralama = new Kiralama(arac.getId(), musteri.getId(), baslangic, bitis, 0);
            // POLYMORPHISM: arac değişkeni Binek, SUV veya Ticari olabilir; doğru fiyat kuralı kendiliğinden çalışır.
            kiralama.setToplamTutar(arac.fiyatHesapla(kiralama.getGunSayisi()));

            kiralamaDAO.kirala(kiralama); // kayıt eklenir + araç KIRADA olur
            UiYardimci.bilgi(arac.getPlaka() + " plakalı araç " + musteri.getAdSoyad() + " adına kiralandı.\n"
                    + "Toplam tutar: " + UiYardimci.para(kiralama.getToplamTutar()));

            dpBitis.setValue(null);
            listeleriYenile();
        } catch (IllegalArgumentException e) {
            UiYardimci.uyari(e.getMessage());
        } catch (SQLException e) {
            UiYardimci.hata(UiYardimci.veritabaniHatasi(e));
            listeleriYenile();
        }
    }

    @FXML
    private void iadeAl() {
        Kiralama secili = tblKiralamalar.getSelectionModel().getSelectedItem();
        if (secili == null) {
            UiYardimci.uyari("Önce tablodan iade alınacak kiralamayı seçin.");
            return;
        }
        if (!UiYardimci.onay(secili.getAracBilgisi() + " iade alınsın mı?")) {
            return;
        }
        try {
            kiralamaDAO.iadeAl(secili.getId()); // kiralama kapanır + araç BOSTA olur
            listeleriYenile();
        } catch (SQLException e) {
            UiYardimci.hata(UiYardimci.veritabaniHatasi(e));
        }
    }

    /** Seçim kutularını ve tabloyu veritabanından yeniden doldurur. */
    private void listeleriYenile() {
        try {
            cmbArac.setItems(FXCollections.observableArrayList(aracDAO.bostakiler()));
            cmbMusteri.setItems(FXCollections.observableArrayList(musteriDAO.tumunuGetir()));
            tblKiralamalar.setItems(FXCollections.observableArrayList(kiralamaDAO.aktifKiralamalar()));
        } catch (SQLException e) {
            UiYardimci.hata("Veriler okunamadı: " + UiYardimci.veritabaniHatasi(e));
        }
    }

    /** Gün farkını ve araç sınıfına göre toplam tutarı ekranda gösterir. */
    private void hesapla() {
        Arac arac = cmbArac.getValue();
        LocalDate baslangic = dpBaslangic.getValue();
        LocalDate bitis = dpBitis.getValue();

        lblKural.setText(arac == null ? "Fiyat kuralını görmek için araç seçin." : arac.getFiyatKurali());

        if (arac == null || baslangic == null || bitis == null) {
            lblGunSayisi.setText("-");
            lblToplamTutar.setText("-");
            return;
        }
        long gun = ChronoUnit.DAYS.between(baslangic, bitis);
        if (gun < 1) {
            lblGunSayisi.setText("Bitiş, başlangıçtan sonra olmalı");
            lblToplamTutar.setText("-");
            return;
        }
        lblGunSayisi.setText(gun + " gün");
        lblToplamTutar.setText(UiYardimci.para(arac.fiyatHesapla((int) gun)));
    }
}