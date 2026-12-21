package com.galeri.controller;

import com.galeri.database.AracDAO;
import com.galeri.database.KiralamaDAO;
import com.galeri.model.AracDurumu;
import com.galeri.model.Kiralama;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.FontWeight;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Locale;

/** Gösterge paneli: özet kartları ve aktif kiralamalar tablosu. */
public class DashboardController {

    private static final Locale TR_LOCALE = Locale.forLanguageTag("tr-TR");

    @FXML private Label lblToplamArac;
    @FXML private Label lblToplamAracAlt;
    @FXML private Label lblBostaArac;
    @FXML private Label lblBostaAracAlt;
    @FXML private Label lblKiradaArac;
    @FXML private Label lblKiradaAracAlt;
    @FXML private Label lblToplamCiro;
    @FXML private Label lblToplamCiroAlt;
    @FXML private Label lblAktifSayisi;
    @FXML private VBox pnlKok;
    @FXML private Label lblBaslik;
    @FXML private Label lblAltBaslik;
    @FXML private Button btnYenile;

    @FXML private VBox kartToplam;
    @FXML private VBox kartBosta;
    @FXML private VBox kartKirada;
    @FXML private VBox kartCiro;

    @FXML private Label lblToplamBaslik;
    @FXML private Label lblBostaBaslik;
    @FXML private Label lblKiradaBaslik;
    @FXML private Label lblCiroBaslik;

    @FXML private Region noktaGri;
    @FXML private Region noktaYesil;
    @FXML private Region noktaSari;
    @FXML private Region noktaMavi;

    @FXML private Label lblBolumBaslik;
    @FXML private Label lblBosBaslik;
    @FXML private Label lblBosAlt;

    @FXML private TableView<Kiralama> tblAktifKiralamalar;
    @FXML private TableColumn<Kiralama, String> colArac;
    @FXML private TableColumn<Kiralama, String> colMusteri;
    @FXML private TableColumn<Kiralama, String> colBaslangic;
    @FXML private TableColumn<Kiralama, String> colBitis;
    @FXML private TableColumn<Kiralama, String> colKalan;
    @FXML private TableColumn<Kiralama, Number> colTutar;

    private final AracDAO aracDAO = new AracDAO();
    private final KiralamaDAO kiralamaDAO = new KiralamaDAO();

    @FXML
    private void initialize() {
        gorunumuUygula();

        colArac.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAracBilgisi()));
        colMusteri.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMusteriAdSoyad()));
        colBaslangic.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getBaslangicTarihi().format(UiYardimci.TARIH)));
        colBitis.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getBitisTarihi().format(UiYardimci.TARIH)));
        colKalan.setCellValueFactory(c -> new SimpleStringProperty(kalanGunYazisi(c.getValue())));
        colKalan.setCellFactory(sutun -> new SureRozetHucresi());
        colTutar.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().getToplamTutar()));
        UiYardimci.paraSutunu(colTutar);

        // Teslim tarihi geçmiş satırları CSS olmadan arka plan rengiyle vurgular.
        tblAktifKiralamalar.focusedProperty().addListener((obs, eski, yeni) -> tblAktifKiralamalar.refresh());
        tblAktifKiralamalar.setRowFactory(tv -> new TableRow<>() {
            private void rengiGuncelle() {
                Kiralama k = getItem();
                if (isEmpty() || k == null) {
                    setBackground(Background.EMPTY);
                } else if (isSelected()) {
                    String secimHex = tv.isFocused() ? "#0B3B6B" : "#E2E8F0";
                    setBackground(new Background(new BackgroundFill(
                            Color.web(secimHex), CornerRadii.EMPTY, Insets.EMPTY)));
                } else if (k.getBitisTarihi().isBefore(LocalDate.now())) {
                    setBackground(new Background(new BackgroundFill(
                            Color.web("#FEF2F2"), CornerRadii.EMPTY, Insets.EMPTY)));
                } else {
                    String zebraHex = (getIndex() % 2 == 1) ? "#F8FAFC" : "#FFFFFF";
                    setBackground(new Background(new BackgroundFill(
                            Color.web(zebraHex), CornerRadii.EMPTY, Insets.EMPTY)));
                }
            }

            @Override
            protected void updateItem(Kiralama k, boolean bos) {
                super.updateItem(k, bos);
                rengiGuncelle();
            }

            @Override
            public void updateSelected(boolean selected) {
                super.updateSelected(selected);
                rengiGuncelle();
            }
        });

        yenile();
    }

    private void gorunumuUygula() {
        GorunumYardimci.sayfaArkaplani(pnlKok);
        GorunumYardimci.yazi(lblBaslik, "#0F172A", 24, FontWeight.BOLD);
        GorunumYardimci.yazi(lblAltBaslik, "#64748B", 13, FontWeight.NORMAL);
        GorunumYardimci.ikincilButon(btnYenile);

        for (VBox kart : new VBox[]{kartToplam, kartBosta, kartKirada, kartCiro}) {
            GorunumYardimci.kartStili(kart, 12);
        }
        for (Label baslik : new Label[]{lblToplamBaslik, lblBostaBaslik, lblKiradaBaslik, lblCiroBaslik}) {
            GorunumYardimci.yazi(baslik, "#64748B", 12.5, FontWeight.SEMI_BOLD);
        }
        for (Label deger : new Label[]{lblToplamArac, lblBostaArac, lblKiradaArac, lblToplamCiro}) {
            GorunumYardimci.yazi(deger, "#0F172A", 26, FontWeight.BOLD);
        }
        for (Label alt : new Label[]{lblToplamAracAlt, lblBostaAracAlt, lblKiradaAracAlt, lblToplamCiroAlt}) {
            GorunumYardimci.yazi(alt, "#64748B", 12, FontWeight.NORMAL);
        }

        GorunumYardimci.kutu(noktaGri, "#94A3B8", null, 999, 0);
        GorunumYardimci.kutu(noktaYesil, "#22C55E", null, 999, 0);
        GorunumYardimci.kutu(noktaSari, "#F59E0B", null, 999, 0);
        GorunumYardimci.kutu(noktaMavi, "#3B82F6", null, 999, 0);

        GorunumYardimci.yazi(lblBolumBaslik, "#0F172A", 16, FontWeight.BOLD);
        GorunumYardimci.yazi(lblAktifSayisi, "#64748B", 12.5, FontWeight.NORMAL);
        GorunumYardimci.yazi(lblBosBaslik, "#334155", 13.5, FontWeight.BOLD);
        GorunumYardimci.yazi(lblBosAlt, "#64748B", 12.5, FontWeight.NORMAL);
    }

    @FXML
    private void yenile() {
        try {
            int toplam = aracDAO.sayiGetir(null);
            int bosta = aracDAO.sayiGetir(AracDurumu.BOSTA);
            int kirada = aracDAO.sayiGetir(AracDurumu.KIRADA);
            int bakimda = aracDAO.sayiGetir(AracDurumu.BAKIMDA);
            double ciro = kiralamaDAO.toplamCiro();
            List<Kiralama> aktifler = kiralamaDAO.aktifKiralamalar();

            LocalDate bugun = LocalDate.now();
            long gecikenSayisi = aktifler.stream()
                    .filter(k -> k.getBitisTarihi().isBefore(bugun))
                    .count();

            lblToplamArac.setText(String.valueOf(toplam));
            lblToplamAracAlt.setText(bakimda > 0 ? bakimda + " araç bakımda" : "Bakımda araç yok");

            lblBostaArac.setText(String.valueOf(bosta));
            if (toplam > 0) {
                int oran = (int) Math.round((bosta * 100.0) / toplam);
                lblBostaAracAlt.setText("Filonun %" + oran + "'i müsait");
            } else {
                lblBostaAracAlt.setText("Kiralanmaya hazır");
            }

            lblKiradaArac.setText(String.valueOf(kirada));
            lblKiradaAracAlt.setText(gecikenSayisi > 0
                    ? gecikenSayisi + " kiralama gecikmiş"
                    : "Geciken teslim yok");

            lblToplamCiro.setText(String.format(TR_LOCALE, "₺%,.2f", ciro));
            lblToplamCiroAlt.setText("Toplam kira geliri");

            if (aktifler.isEmpty()) {
                lblAktifSayisi.setText("");
            } else if (gecikenSayisi > 0) {
                lblAktifSayisi.setText(aktifler.size() + " kayıt · " + gecikenSayisi + " gecikmiş");
            } else {
                lblAktifSayisi.setText(aktifler.size() + " aktif kayıt");
            }

            tblAktifKiralamalar.setItems(FXCollections.observableArrayList(aktifler));
        } catch (SQLException e) {
            UiYardimci.hata("Veriler okunamadı: " + UiYardimci.veritabaniHatasi(e));
        }
    }

    private String kalanGunYazisi(Kiralama k) {
        long fark = ChronoUnit.DAYS.between(LocalDate.now(), k.getBitisTarihi());
        if (fark < 0) {
            return (-fark) + " gün gecikti";
        }
        return fark == 0 ? "Bugün teslim" : fark + " gün kaldı";
    }

    /** "Süre" sütununda kalan/geciken günü CSS olmadan renkli rozet olarak çizer. */
    private static class SureRozetHucresi extends TableCell<Kiralama, String> {
        private final Label rozet = new Label();

        private SureRozetHucresi() {
            setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        }

        @Override
        protected void updateItem(String metin, boolean bos) {
            super.updateItem(metin, bos);
            int indeks = getIndex();
            if (bos || metin == null || indeks < 0 || indeks >= getTableView().getItems().size()) {
                setText(null);
                setGraphic(null);
                return;
            }

            Kiralama k = getTableView().getItems().get(indeks);
            long fark = ChronoUnit.DAYS.between(LocalDate.now(), k.getBitisTarihi());

            if (fark < 0) {
                GorunumYardimci.kutu(rozet, "#FEE2E2", null, 999, 0, new Insets(3, 10, 3, 10));
                GorunumYardimci.yazi(rozet, "#991B1B", 11.5, FontWeight.SEMI_BOLD);
            } else if (fark <= 2) {
                GorunumYardimci.kutu(rozet, "#FEF3C7", null, 999, 0, new Insets(3, 10, 3, 10));
                GorunumYardimci.yazi(rozet, "#92400E", 11.5, FontWeight.SEMI_BOLD);
            } else {
                GorunumYardimci.kutu(rozet, "#DCFCE7", null, 999, 0, new Insets(3, 10, 3, 10));
                GorunumYardimci.yazi(rozet, "#166534", 11.5, FontWeight.SEMI_BOLD);
            }

            rozet.setText(metin);
            setGraphic(rozet);
        }
    }
}