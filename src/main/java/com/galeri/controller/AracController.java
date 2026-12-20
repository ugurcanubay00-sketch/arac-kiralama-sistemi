package com.galeri.controller;

import com.galeri.database.AracDAO;
import com.galeri.model.Arac;
import com.galeri.model.AracDurumu;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.value.ChangeListener;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContentDisplay;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.StringJoiner;
import java.util.function.Consumer;

/** Kart (showroom) ve tablo görünümlü araç yönetim ekranı. */
public class AracController {

    private static final Locale TR_LOCALE = Locale.forLanguageTag("tr-TR");
    private static final int MAX_ONBELLEK = 80;

    // İnce çizgi SVG ikon yolları (16x16 kutu)
    private static final String IKON_KOLTUK =
            "M8 5.2 A2.3 2.3 0 1 0 3.4 5.2 A2.3 2.3 0 1 0 8 5.2 "
                    + "M1.6 13 C1.6 10.6 3.5 9.3 5.7 9.3 C7.9 9.3 9.8 10.6 9.8 13 "
                    + "M10.2 3.8 A1.7 1.7 0 0 1 10.2 7 M11 9.5 C12.5 9.8 13.6 11 13.6 13";
    private static final String IKON_KAPI =
            "M4.5 2.5 H11 V13 H3 V6.5 Z M3 7 H11 M8.2 9 H9.4";
    private static final String IKON_MOTOR =
            "M8.8 1.8 L3.5 8.6 H7.6 L6.8 13.6 L12.2 6.8 H8.1 Z";
    private static final String IKON_HIZ =
            "M2.2 10.6 A5.8 5.8 0 1 1 13.8 10.6 M8 9.8 L11 6.2";
    private static final String IKON_KM =
            "M5.2 2.2 L2.2 13.2 M10.8 2.2 L13.8 13.2 M8 3.2 V5.2 M8 7 V9 M8 10.8 V12.8";
    private static final String IKON_ARAC_YOK =
            "M4.5 16 H2 V11.5 L4.8 10.5 L7.5 6 H17 L20.2 10.5 L24 11.8 V16 H21.5 "
                    + "M9.8 16 H16.2 "
                    + "M9.8 16 A2.7 2.7 0 1 0 4.4 16 A2.7 2.7 0 1 0 9.8 16 "
                    + "M21.5 16 A2.7 2.7 0 1 0 16.1 16 A2.7 2.7 0 1 0 21.5 16";

    @FXML private Label lblOzet;
    @FXML private ToggleGroup grpTip;
    @FXML private ToggleButton btnTipTumu;
    @FXML private ToggleButton btnTipBinek;
    @FXML private ToggleButton btnTipSuv;
    @FXML private ToggleButton btnTipTicari;

    @FXML private TextField txtPlakaFiltre;
    @FXML private ComboBox<AracDurumu> cmbDurumFiltre;

    @FXML private ToggleGroup grpGorunum;
    @FXML private ToggleButton btnGorunumKart;
    @FXML private ToggleButton btnGorunumTablo;

    @FXML private ListView<Arac> lstAraclar;
    @FXML private VBox pnlTablo;
    @FXML private TableView<Arac> tblAraclar;
    @FXML private TableColumn<Arac, String> colGorsel;
    @FXML private TableColumn<Arac, String> colTip;
    @FXML private TableColumn<Arac, String> colMarka;
    @FXML private TableColumn<Arac, String> colModel;
    @FXML private TableColumn<Arac, String> colYil;
    @FXML private TableColumn<Arac, String> colPlaka;
    @FXML private TableColumn<Arac, String> colYakit;
    @FXML private TableColumn<Arac, Number> colUcret;
    @FXML private TableColumn<Arac, String> colDurum;

    @FXML private Button btnTabloKirala;
    @FXML private Button btnTabloDuzenle;
    @FXML private Button btnTabloSil;

    private final AracDAO aracDAO = new AracDAO();
    private Consumer<Arac> kiralaYonlendirici;

    // Aynı URL'yi tekrar indirmemek için sınırlı LRU görsel önbelleği
    private final Map<String, Image> gorselOnbellek = new LinkedHashMap<>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Image> enEski) {
            return size() > MAX_ONBELLEK;
        }
    };

    @FXML
    private void initialize() {
        // Filtre haplarında veya görünüm anahtarında aktif seçimin boş kalmasını engelle
        grpTip.selectedToggleProperty().addListener((obs, eski, yeni) -> {
            if (yeni == null && eski != null) {
                eski.setSelected(true);
            }
        });
        grpGorunum.selectedToggleProperty().addListener((obs, eski, yeni) -> {
            if (yeni == null && eski != null) {
                eski.setSelected(true);
            }
        });

        // Durum filtresine "Tüm durumlar" (null) seçeneğini ekle
        ObservableList<AracDurumu> durumSecenekleri = FXCollections.observableArrayList();
        durumSecenekleri.add(null);
        durumSecenekleri.addAll(AracDurumu.values());
        cmbDurumFiltre.setItems(durumSecenekleri);
        cmbDurumFiltre.setCellFactory(lv -> durumFiltreHucresi());
        cmbDurumFiltre.setButtonCell(durumFiltreHucresi());
        cmbDurumFiltre.setValue(null);

        // Showroom kart listesi kurulumu
        lstAraclar.setCellFactory(lv -> new AracKartiHucresi());

        // Tablo sütunları kurulumu
        colGorsel.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getGorselUrl()));
        colGorsel.setCellFactory(s -> new TabloGorselHucresi());
        colTip.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTip()));
        colMarka.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMarka()));
        colModel.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getModel()));
        colYil.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getModelYili() > 0 ? String.valueOf(c.getValue().getModelYili()) : "-"));
        colPlaka.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPlaka()));
        colYakit.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getYakitTuru()));
        colUcret.setCellValueFactory(c -> new SimpleDoubleProperty(c.getValue().getGunlukUcret()));
        UiYardimci.paraSutunu(colUcret);
        colDurum.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDurum().toString()));
        colDurum.setCellFactory(s -> new DurumRozetHucresi());

        tblAraclar.getSelectionModel().selectedItemProperty().addListener((obs, eski, yeni) -> tabloButonlariniGuncelle());
        tblAraclar.setRowFactory(tv -> {
            TableRow<Arac> satir = new TableRow<>();
            satir.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !satir.isEmpty()) {
                    formPenceresiAc(satir.getItem());
                }
            });
            return satir;
        });

        gorunumDegistir();
        filtrele();
    }

    /** AnaPencereController tarafından bağlanır; karttaki "Kirala" butonu bu yönlendiriciyi çağırır. */
    public void setKiralaYonlendirici(Consumer<Arac> kiralaYonlendirici) {
        this.kiralaYonlendirici = kiralaYonlendirici;
    }

    // ---------------------------- Üst Çubuk & Filtreleme ----------------------------

    @FXML
    private void yeniAracAc() {
        formPenceresiAc(null);
    }

    @FXML
    private void tipFiltresiDegisti() {
        filtrele();
    }

    @FXML
    private void gorunumDegistir() {
        boolean kartAktif = btnGorunumKart.isSelected();
        lstAraclar.setVisible(kartAktif);
        lstAraclar.setManaged(kartAktif);
        pnlTablo.setVisible(!kartAktif);
        pnlTablo.setManaged(!kartAktif);
        tabloButonlariniGuncelle();
    }

    @FXML
    private void filtrele() {
        try {
            List<Arac> tumListe = aracDAO.tumunuGetir();
            String seciliTip = seciliTipMetni();
            AracDurumu seciliDurum = cmbDurumFiltre.getValue();
            String arama = txtPlakaFiltre.getText() == null
                    ? ""
                    : txtPlakaFiltre.getText().trim().toLowerCase(TR_LOCALE);

            List<Arac> suzulmus = new ArrayList<>();
            long bostaSayi = 0;
            long kiradaSayi = 0;
            long bakimdaSayi = 0;

            for (Arac a : tumListe) {
                switch (a.getDurum()) {
                    case BOSTA -> bostaSayi++;
                    case KIRADA -> kiradaSayi++;
                    case BAKIMDA -> bakimdaSayi++;
                }

                if (seciliTip != null && !seciliTip.equals(a.getTip())) {
                    continue;
                }
                if (seciliDurum != null && seciliDurum != a.getDurum()) {
                    continue;
                }
                if (!arama.isEmpty()) {
                    boolean uydu = a.getPlaka().toLowerCase(TR_LOCALE).contains(arama)
                            || a.getMarka().toLowerCase(TR_LOCALE).contains(arama)
                            || a.getModel().toLowerCase(TR_LOCALE).contains(arama);
                    if (!uydu) {
                        continue;
                    }
                }
                suzulmus.add(a);
            }

            ObservableList<Arac> veri = FXCollections.observableArrayList(suzulmus);
            lstAraclar.setItems(veri);
            tblAraclar.setItems(veri);
            tabloButonlariniGuncelle();

            if (suzulmus.size() == tumListe.size()) {
                lblOzet.setText(tumListe.size() + " araç · " + bostaSayi + " müsait, "
                        + kiradaSayi + " kirada, " + bakimdaSayi + " bakımda");
            } else {
                lblOzet.setText(suzulmus.size() + " / " + tumListe.size() + " araç gösteriliyor");
            }
        } catch (SQLException e) {
            UiYardimci.hata("Araçlar okunamadı: " + UiYardimci.veritabaniHatasi(e));
        }
    }

    @FXML
    private void filtreyiTemizle() {
        btnTipTumu.setSelected(true);
        txtPlakaFiltre.clear();
        cmbDurumFiltre.setValue(null);
        filtrele();
    }

    // ---------------------------- Tablo Alt Aksiyonları ----------------------------

    @FXML
    private void tablodanKirala() {
        Arac secili = tblAraclar.getSelectionModel().getSelectedItem();
        if (secili != null) {
            kiralamayaGonder(secili);
        }
    }

    @FXML
    private void tablodanDuzenle() {
        Arac secili = tblAraclar.getSelectionModel().getSelectedItem();
        if (secili != null) {
            formPenceresiAc(secili);
        }
    }

    @FXML
    private void tablodanSil() {
        Arac secili = tblAraclar.getSelectionModel().getSelectedItem();
        if (secili != null) {
            aracSil(secili);
        }
    }

    private void tabloButonlariniGuncelle() {
        Arac secili = tblAraclar.getSelectionModel().getSelectedItem();
        boolean seciliVar = secili != null;
        btnTabloDuzenle.setDisable(!seciliVar);
        btnTabloSil.setDisable(!seciliVar || secili.getDurum() == AracDurumu.KIRADA);
        btnTabloKirala.setDisable(!seciliVar || secili.getDurum() != AracDurumu.BOSTA);
    }

    // ---------------------------- Ortak İşlemler ----------------------------

    private void kiralamayaGonder(Arac arac) {
        if (arac.getDurum() != AracDurumu.BOSTA) {
            UiYardimci.uyari("Yalnızca boştaki araçlar kiralanabilir.");
            return;
        }
        if (kiralaYonlendirici != null) {
            kiralaYonlendirici.accept(arac);
        }
    }

    private void aracSil(Arac arac) {
        if (arac.getDurum() == AracDurumu.KIRADA) {
            UiYardimci.uyari("Kiradaki araç silinemez. Önce Kiralama ekranından iade alın.");
            return;
        }
        if (!UiYardimci.onay(arac.getPlaka() + " (" + arac.getMarka() + " " + arac.getModel() + ") silinsin mi?")) {
            return;
        }
        try {
            aracDAO.sil(arac.getId());
            filtrele();
        } catch (SQLException e) {
            UiYardimci.hata(UiYardimci.veritabaniHatasi(e));
        }
    }

    private void formPenceresiAc(Arac duzenlenecek) {
        try {
            URL kaynak = getClass().getResource("/view/arac-form.fxml");
            if (kaynak == null) {
                UiYardimci.hata("Form dosyası bulunamadı: /view/arac-form.fxml");
                return;
            }
            FXMLLoader loader = new FXMLLoader(kaynak);
            Parent kok = loader.load();
            AracFormController formController = loader.getController();

            Stage pencere = new Stage();
            pencere.initModality(Modality.APPLICATION_MODAL);
            if (lstAraclar.getScene() != null && lstAraclar.getScene().getWindow() != null) {
                pencere.initOwner(lstAraclar.getScene().getWindow());
            }
            pencere.setTitle(duzenlenecek == null ? "Yeni Araç Ekle" : "Araç Detayı ve Düzenleme");
            pencere.setResizable(false);
            pencere.setScene(new Scene(kok));

            formController.setStage(pencere);
            formController.setArac(duzenlenecek);
            pencere.showAndWait();

            if (formController.isKaydedildi()) {
                String url = formController.getKaydedilenUrl();
                if (url != null && !url.isBlank()) {
                    gorselOnbellek.remove(url);
                }
                filtrele();
            }
        } catch (IOException e) {
            UiYardimci.hata("Araç formu açılamadı: " + e.getMessage());
        }
    }

    // ---------------------------- Yardımcılar ----------------------------

    private String seciliTipMetni() {
        if (btnTipBinek.isSelected()) return Arac.TIP_BINEK;
        if (btnTipSuv.isSelected()) return Arac.TIP_SUV;
        if (btnTipTicari.isSelected()) return Arac.TIP_TICARI;
        return null;
    }

    private ListCell<AracDurumu> durumFiltreHucresi() {
        return new ListCell<>() {
            @Override
            protected void updateItem(AracDurumu durum, boolean bos) {
                super.updateItem(durum, bos);
                if (bos) {
                    setText(null);
                } else {
                    setText(durum == null ? "Tüm durumlar" : durum.toString());
                }
            }
        };
    }

    private String fiyatMetni(double ucret) {
        if (Math.abs(ucret - Math.rint(ucret)) < 0.005) {
            return String.format(TR_LOCALE, "₺%,.0f", ucret);
        }
        return String.format(TR_LOCALE, "₺%,.2f", ucret);
    }

    private String durumRozetSinifi(AracDurumu durum) {
        return switch (durum) {
            case BOSTA -> "rozet-bosta";
            case KIRADA -> "rozet-kirada";
            case BAKIMDA -> "rozet-bakimda";
        };
    }

    private Image gorselGetir(String url) {
        String temiz = url.trim();
        Image onbellekte = gorselOnbellek.get(temiz);
        if (onbellekte != null) {
            return onbellekte;
        }
        try {
            Image yeni = new Image(temiz, 600, 400, true, true, true);
            gorselOnbellek.put(temiz, yeni);
            return yeni;
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private StackPane ikonKutusu(String svgYolu) {
        SVGPath ikon = new SVGPath();
        ikon.setContent(svgYolu);
        ikon.getStyleClass().add("ozellik-ikon");
        StackPane kutu = new StackPane(ikon);
        kutu.setMinSize(16, 16);
        kutu.setPrefSize(16, 16);
        kutu.setMaxSize(16, 16);
        return kutu;
    }

    // ---------------------------- Özel Kart Hücresi (Showroom) ----------------------------

    private class AracKartiHucresi extends ListCell<Arac> {
        private final HBox kart = new HBox(18);
        private final StackPane gorselKutu = new StackPane();
        private final ImageView imgArac = new ImageView();
        private final VBox yerTutucu = new VBox(4);

        private final Label lblBaslik = new Label();
        private final Label lblAlt = new Label();
        private final Label rozetTip = new Label();
        private final Label rozetYakit = new Label();
        private final Label rozetDurum = new Label();

        private final Label lblKoltuk = new Label();
        private final Label lblKapi = new Label();
        private final Label lblMotor = new Label();
        private final Label lblHiz = new Label();
        private final Label lblKm = new Label();

        private final Label lblFiyat = new Label();
        private final Button btnKirala = new Button("Kirala");

        private Arac mevcutArac;
        private Image izlenenResim;

        private final ChangeListener<Boolean> hataDinleyici = (obs, eski, hatali) -> {
            if (Boolean.TRUE.equals(hatali)) {
                imgArac.setImage(null);
                yerTutucu.setVisible(true);
            }
        };
        private final ChangeListener<Number> ilerlemeDinleyici = (obs, eski, ilerleme) -> {
            if (ilerleme.doubleValue() >= 1.0 && izlenenResim != null && !izlenenResim.isError()) {
                yerTutucu.setVisible(false);
            }
        };

        private AracKartiHucresi() {
            kart.getStyleClass().add("arac-karti");
            kart.setAlignment(Pos.CENTER_LEFT);
            kart.maxWidthProperty().bind(Bindings.createDoubleBinding(
                    () -> Math.max(400, lstAraclar.getWidth() - 18),
                    lstAraclar.widthProperty()));
            kart.prefWidthProperty().bind(kart.maxWidthProperty());

            // 1. Sol: Yuvarlatılmış araç görseli kutusu
            gorselKutu.getStyleClass().add("arac-gorsel-kutu");
            gorselKutu.setMinSize(192, 118);
            gorselKutu.setPrefSize(192, 118);
            gorselKutu.setMaxSize(192, 118);

            StackPane resimAlani = new StackPane();
            resimAlani.setMinSize(186, 112);
            resimAlani.setPrefSize(186, 112);
            resimAlani.setMaxSize(186, 112);
            Rectangle klip = new Rectangle(186, 112);
            klip.setArcWidth(16);
            klip.setArcHeight(16);
            resimAlani.setClip(klip);

            imgArac.setFitWidth(182);
            imgArac.setFitHeight(108);
            imgArac.setPreserveRatio(true);
            imgArac.setSmooth(true);
            resimAlani.getChildren().add(imgArac);

            SVGPath yokIkon = new SVGPath();
            yokIkon.setContent(IKON_ARAC_YOK);
            yokIkon.setStyle("-fx-fill: transparent; -fx-stroke: #94A3B8; -fx-stroke-width: 1.5; -fx-stroke-line-cap: round; -fx-stroke-line-join: round;");
            Label yokYazi = new Label("Görsel yok");
            yokYazi.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 11px;");
            yerTutucu.setAlignment(Pos.CENTER);
            yerTutucu.getChildren().addAll(yokIkon, yokYazi);

            gorselKutu.getChildren().addAll(resimAlani, yerTutucu);

            // 2. Orta-Sol: Marka Model, plaka/yıl/renk, rozetler
            lblBaslik.getStyleClass().add("arac-karti-baslik");
            lblAlt.getStyleClass().add("arac-karti-alt");
            rozetTip.getStyleClass().add("rozet");
            rozetYakit.getStyleClass().add("rozet");
            rozetDurum.getStyleClass().add("rozet");

            FlowPane rozetler = new FlowPane(6, 6, rozetTip, rozetYakit, rozetDurum);
            rozetler.setAlignment(Pos.CENTER_LEFT);

            VBox ortaBilgi = new VBox(5, lblBaslik, lblAlt, rozetler);
            ortaBilgi.setAlignment(Pos.CENTER_LEFT);
            ortaBilgi.setMinWidth(165);
            VBox.setMargin(rozetler, new javafx.geometry.Insets(6, 0, 0, 0));
            HBox.setHgrow(ortaBilgi, Priority.ALWAYS);

            // 3. Orta-Sağ: İkonlu teknik özellik listesi
            VBox ozellikler = new VBox(5,
                    ozellikSatiri(IKON_KOLTUK, lblKoltuk),
                    ozellikSatiri(IKON_KAPI, lblKapi),
                    ozellikSatiri(IKON_MOTOR, lblMotor),
                    ozellikSatiri(IKON_HIZ, lblHiz),
                    ozellikSatiri(IKON_KM, lblKm));
            ozellikler.setAlignment(Pos.CENTER_LEFT);
            ozellikler.setMinWidth(155);
            ozellikler.setPrefWidth(175);

            // 4. Sağ: Ücret ve aksiyon butonları
            lblFiyat.getStyleClass().add("arac-fiyat-deger");
            Label lblBirim = new Label("/ gün");
            lblBirim.getStyleClass().add("arac-fiyat-birim");
            HBox fiyatKutusu = new HBox(4, lblFiyat, lblBirim);
            fiyatKutusu.setAlignment(Pos.BASELINE_RIGHT);

            btnKirala.getStyleClass().add("btn-kirala");
            btnKirala.setMaxWidth(Double.MAX_VALUE);
            btnKirala.setOnAction(e -> {
                if (mevcutArac != null) {
                    kiralamayaGonder(mevcutArac);
                }
            });

            Button btnDuzenle = new Button("Düzenle");
            btnDuzenle.getStyleClass().add("btn-link");
            btnDuzenle.setOnAction(e -> {
                if (mevcutArac != null) {
                    formPenceresiAc(mevcutArac);
                }
            });

            Button btnSil = new Button("Sil");
            btnSil.getStyleClass().add("btn-link-danger");
            btnSil.setOnAction(e -> {
                if (mevcutArac != null) {
                    aracSil(mevcutArac);
                }
            });

            HBox altButonlar = new HBox(4, btnDuzenle, btnSil);
            altButonlar.setAlignment(Pos.CENTER_RIGHT);

            VBox sagAksiyon = new VBox(8, fiyatKutusu, btnKirala, altButonlar);
            sagAksiyon.setAlignment(Pos.CENTER_RIGHT);
            sagAksiyon.setMinWidth(148);
            sagAksiyon.setPrefWidth(160);

            kart.getChildren().addAll(gorselKutu, ortaBilgi, ozellikler, sagAksiyon);

            // Kart üzerine çift tıklanınca detay & düzenleme penceresi açılır
            kart.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && mevcutArac != null) {
                    formPenceresiAc(mevcutArac);
                }
            });

            setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        }

        private HBox ozellikSatiri(String ikonYolu, Label etiket) {
            etiket.getStyleClass().add("ozellik-yazi");
            HBox satir = new HBox(8, ikonKutusu(ikonYolu), etiket);
            satir.setAlignment(Pos.CENTER_LEFT);
            return satir;
        }

        private void dinleyicileriTemizle() {
            if (izlenenResim != null) {
                izlenenResim.errorProperty().removeListener(hataDinleyici);
                izlenenResim.progressProperty().removeListener(ilerlemeDinleyici);
                izlenenResim = null;
            }
        }

        @Override
        protected void updateItem(Arac a, boolean bos) {
            super.updateItem(a, bos);
            dinleyicileriTemizle();
            mevcutArac = a;

            if (bos || a == null) {
                imgArac.setImage(null);
                setGraphic(null);
                return;
            }

            lblBaslik.setText(a.getMarka() + " " + a.getModel());
            StringJoiner altBirlestir = new StringJoiner(" · ");
            altBirlestir.add(a.getPlaka());
            if (a.getModelYili() > 0) altBirlestir.add(String.valueOf(a.getModelYili()));
            if (!a.getRenk().isBlank()) altBirlestir.add(a.getRenk());
            lblAlt.setText(altBirlestir.toString());

            rozetTip.setText(a.getTip());
            rozetYakit.setText(a.getYakitTuru());
            rozetDurum.setText(a.getDurum().toString());
            rozetDurum.getStyleClass().removeAll("rozet-bosta", "rozet-kirada", "rozet-bakimda");
            rozetDurum.getStyleClass().add(durumRozetSinifi(a.getDurum()));

            lblKoltuk.setText(a.getKoltukSayisi() > 0 ? a.getKoltukSayisi() + " Kişilik" : "Koltuk: -");
            lblKapi.setText(a.getKapiSayisi() > 0 ? a.getKapiSayisi() + " Kapı" : "Kapı: -");

            String motorMetin;
            if (!a.getMotorHacmi().isBlank() && a.getBeygirGucu() > 0) {
                motorMetin = a.getMotorHacmi() + " · " + a.getBeygirGucu() + " HP";
            } else if (!a.getMotorHacmi().isBlank()) {
                motorMetin = a.getMotorHacmi();
            } else if (a.getBeygirGucu() > 0) {
                motorMetin = a.getBeygirGucu() + " HP";
            } else {
                motorMetin = "Motor: -";
            }
            lblMotor.setText(motorMetin);
            lblHiz.setText(a.getHiz() > 0 ? a.getHiz() + " km/s" : "Hız: -");
            lblKm.setText(String.format(TR_LOCALE, "%,d km", a.getKilometre()));

            lblFiyat.setText(fiyatMetni(a.getGunlukUcret()));
            if (a.getDurum() == AracDurumu.BOSTA) {
                btnKirala.setText("Kirala");
                btnKirala.setDisable(false);
            } else {
                btnKirala.setText(a.getDurum().toString());
                btnKirala.setDisable(true);
            }

            // Görsel yükleme
            String url = a.getGorselUrl();
            if (url == null || url.isBlank()) {
                imgArac.setImage(null);
                yerTutucu.setVisible(true);
            } else {
                Image gorsel = gorselGetir(url);
                if (gorsel == null || gorsel.isError()) {
                    imgArac.setImage(null);
                    yerTutucu.setVisible(true);
                } else {
                    izlenenResim = gorsel;
                    imgArac.setImage(gorsel);
                    yerTutucu.setVisible(gorsel.getProgress() < 1.0);
                    gorsel.errorProperty().addListener(hataDinleyici);
                    gorsel.progressProperty().addListener(ilerlemeDinleyici);
                }
            }

            setGraphic(kart);
        }
    }

    // ---------------------------- Tablo Görünümü Hücreleri ----------------------------

    private class TabloGorselHucresi extends TableCell<Arac, String> {
        private final StackPane kutu = new StackPane();
        private final ImageView resimKutusu = new ImageView();
        private final Label yerTutucu = new Label("—");
        private Image izlenenResim;

        private final ChangeListener<Boolean> hataDinleyici = (obs, eski, hatali) -> {
            if (Boolean.TRUE.equals(hatali)) {
                resimKutusu.setImage(null);
                yerTutucu.setText("!");
                yerTutucu.setVisible(true);
            }
        };
        private final ChangeListener<Number> ilerlemeDinleyici = (obs, eski, ilerleme) -> {
            if (ilerleme.doubleValue() >= 1.0 && izlenenResim != null && !izlenenResim.isError()) {
                yerTutucu.setVisible(false);
            }
        };

        private TabloGorselHucresi() {
            resimKutusu.setFitWidth(62);
            resimKutusu.setFitHeight(36);
            resimKutusu.setPreserveRatio(true);
            resimKutusu.setSmooth(true);
            yerTutucu.setStyle("-fx-text-fill: #94A3B8; -fx-font-size: 12px;");
            kutu.setAlignment(Pos.CENTER);
            kutu.getChildren().addAll(resimKutusu, yerTutucu);
            setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
            setAlignment(Pos.CENTER);
        }

        private void dinleyicileriTemizle() {
            if (izlenenResim != null) {
                izlenenResim.errorProperty().removeListener(hataDinleyici);
                izlenenResim.progressProperty().removeListener(ilerlemeDinleyici);
                izlenenResim = null;
            }
        }

        @Override
        protected void updateItem(String url, boolean bos) {
            super.updateItem(url, bos);
            dinleyicileriTemizle();

            if (bos) {
                resimKutusu.setImage(null);
                setGraphic(null);
                return;
            }
            if (url == null || url.isBlank()) {
                resimKutusu.setImage(null);
                yerTutucu.setText("—");
                yerTutucu.setVisible(true);
                setGraphic(kutu);
                return;
            }
            Image gorsel = gorselGetir(url);
            if (gorsel == null || gorsel.isError()) {
                resimKutusu.setImage(null);
                yerTutucu.setText("!");
                yerTutucu.setVisible(true);
                setGraphic(kutu);
                return;
            }
            izlenenResim = gorsel;
            resimKutusu.setImage(gorsel);
            yerTutucu.setText("...");
            yerTutucu.setVisible(gorsel.getProgress() < 1.0);
            gorsel.errorProperty().addListener(hataDinleyici);
            gorsel.progressProperty().addListener(ilerlemeDinleyici);
            setGraphic(kutu);
        }
    }

    private class DurumRozetHucresi extends TableCell<Arac, String> {
        private final Label rozet = new Label();

        private DurumRozetHucresi() {
            rozet.getStyleClass().add("rozet");
            setContentDisplay(ContentDisplay.GRAPHIC_ONLY);
        }

        @Override
        protected void updateItem(String metin, boolean bos) {
            super.updateItem(metin, bos);
            int indeks = getIndex();
            if (bos || metin == null || indeks < 0 || indeks >= getTableView().getItems().size()) {
                setGraphic(null);
                return;
            }
            Arac arac = getTableView().getItems().get(indeks);
            rozet.getStyleClass().removeAll("rozet-bosta", "rozet-kirada", "rozet-bakimda");
            rozet.getStyleClass().add(durumRozetSinifi(arac.getDurum()));
            rozet.setText(metin);
            setGraphic(rozet);
        }
    }
}