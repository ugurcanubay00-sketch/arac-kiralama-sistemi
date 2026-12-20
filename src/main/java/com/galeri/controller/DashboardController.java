package com.galeri.controller;

import com.galeri.database.AracDAO;
import com.galeri.database.KiralamaDAO;
import com.galeri.model.AracDurumu;
import com.galeri.model.Kiralama;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;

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

        // Teslim tarihi geçmiş satırlara "gecikmis" stil sınıfı ekler.
        tblAktifKiralamalar.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Kiralama k, boolean bos) {
                super.updateItem(k, bos);
                getStyleClass().remove("gecikmis");
                if (!bos && k != null && k.getBitisTarihi().isBefore(LocalDate.now())) {
                    getStyleClass().add("gecikmis");
                }
            }
        });

        yenile();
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

    /** "Süre" sütununda kalan/geciken günü renkli rozet olarak çizer. */
    private static class SureRozetHucresi extends TableCell<Kiralama, String> {
        private final Label rozet = new Label();

        private SureRozetHucresi() {
            rozet.getStyleClass().add("rozet");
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

            rozet.getStyleClass().removeAll("rozet-bosta", "rozet-uyari", "rozet-gecikmis");
            if (fark < 0) {
                rozet.getStyleClass().add("rozet-gecikmis");
            } else if (fark <= 2) {
                rozet.getStyleClass().add("rozet-uyari");
            } else {
                rozet.getStyleClass().add("rozet-bosta");
            }

            rozet.setText(metin);
            setGraphic(rozet);
        }
    }
}