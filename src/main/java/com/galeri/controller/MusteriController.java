package com.galeri.controller;

import com.galeri.database.MusteriDAO;
import com.galeri.model.Musteri;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.util.Locale;

/** Müşteri kaydı, düzenleme, silme ve listeleme ekranı. */
public class MusteriController {

    private static final Locale TR = Locale.forLanguageTag("tr-TR");

    @FXML private TextField txtAd;
    @FXML private TextField txtSoyad;
    @FXML private TextField txtTelefon;
    @FXML private TextField txtEhliyetNo;
    @FXML private TextField txtAra;

    @FXML private TableView<Musteri> tblMusteriler;
    @FXML private TableColumn<Musteri, Number> colId;
    @FXML private TableColumn<Musteri, String> colAd;
    @FXML private TableColumn<Musteri, String> colSoyad;
    @FXML private TableColumn<Musteri, String> colTelefon;
    @FXML private TableColumn<Musteri, String> colEhliyetNo;

    private final MusteriDAO musteriDAO = new MusteriDAO();
    private final ObservableList<Musteri> tumMusteriler = FXCollections.observableArrayList();
    private final FilteredList<Musteri> gorunenMusteriler = new FilteredList<>(tumMusteriler, m -> true);

    @FXML
    private void initialize() {
        colId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getId()));
        colAd.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getAd()));
        colSoyad.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSoyad()));
        colTelefon.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTelefon()));
        colEhliyetNo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEhliyetNo()));
        tblMusteriler.setItems(gorunenMusteriler);

        tblMusteriler.getSelectionModel().selectedItemProperty().addListener((gozlem, eski, yeni) -> {
            if (yeni != null) {
                txtAd.setText(yeni.getAd());
                txtSoyad.setText(yeni.getSoyad());
                txtTelefon.setText(yeni.getTelefon());
                txtEhliyetNo.setText(yeni.getEhliyetNo());
            }
        });

        // Arama kutusuna yazdıkça liste anında süzülür (Türkçe büyük/küçük harf uyumlu).
        txtAra.textProperty().addListener((gozlem, eski, yeni) -> {
            String aranan = yeni == null ? "" : yeni.trim().toLowerCase(TR);
            gorunenMusteriler.setPredicate(m -> aranan.isEmpty() || aramayaUyuyor(m, aranan));
        });

        listele();
    }

    @FXML
    private void ekle() {
        try {
            Musteri yeni = new Musteri(0, txtAd.getText(), txtSoyad.getText(),
                    txtTelefon.getText(), txtEhliyetNo.getText());
            musteriDAO.ekle(yeni);
            formuTemizle();
            listele();
        } catch (IllegalArgumentException e) {
            UiYardimci.uyari(e.getMessage());
        } catch (SQLException e) {
            UiYardimci.hata(UiYardimci.veritabaniHatasi(e));
        }
    }

    @FXML
    private void guncelle() {
        Musteri secili = tblMusteriler.getSelectionModel().getSelectedItem();
        if (secili == null) {
            UiYardimci.uyari("Önce tablodan düzenlenecek müşteriyi seçin.");
            return;
        }
        try {
            Musteri duzenlenen = new Musteri(secili.getId(), txtAd.getText(), txtSoyad.getText(),
                    txtTelefon.getText(), txtEhliyetNo.getText());
            musteriDAO.guncelle(duzenlenen);
            formuTemizle();
            listele();
        } catch (IllegalArgumentException e) {
            UiYardimci.uyari(e.getMessage());
        } catch (SQLException e) {
            UiYardimci.hata(UiYardimci.veritabaniHatasi(e));
        }
    }

    @FXML
    private void sil() {
        Musteri secili = tblMusteriler.getSelectionModel().getSelectedItem();
        if (secili == null) {
            UiYardimci.uyari("Önce tablodan silinecek müşteriyi seçin.");
            return;
        }
        if (!UiYardimci.onay(secili.getAdSoyad() + " silinsin mi?")) {
            return;
        }
        try {
            musteriDAO.sil(secili.getId());
            formuTemizle();
            listele();
        } catch (SQLException e) {
            UiYardimci.hata(UiYardimci.veritabaniHatasi(e));
        }
    }

    @FXML
    private void formuTemizle() {
        txtAd.clear();
        txtSoyad.clear();
        txtTelefon.clear();
        txtEhliyetNo.clear();
        tblMusteriler.getSelectionModel().clearSelection();
    }

    private void listele() {
        try {
            tumMusteriler.setAll(musteriDAO.tumunuGetir());
        } catch (SQLException e) {
            UiYardimci.hata("Müşteriler okunamadı: " + UiYardimci.veritabaniHatasi(e));
        }
    }

    private boolean aramayaUyuyor(Musteri m, String aranan) {
        return m.getAdSoyad().toLowerCase(TR).contains(aranan)
                || m.getTelefon().contains(aranan)
                || m.getEhliyetNo().toLowerCase(TR).contains(aranan);
    }
}
