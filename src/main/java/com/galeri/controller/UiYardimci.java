package com.galeri.controller;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.util.StringConverter;

import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Controller'ların ortak kullandığı küçük yardımcılar: uyarı pencereleri, para ve tarih biçimi. */
public final class UiYardimci {

    private static final Locale TR = Locale.forLanguageTag("tr-TR");
    private static final NumberFormat PARA = NumberFormat.getCurrencyInstance(TR);
    public static final DateTimeFormatter TARIH = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private UiYardimci() {
    }

    public static String para(double tutar) {
        return PARA.format(tutar); // örn. ₺1.250,50
    }

    /** Kuruşsuz kısa biçim (₺14.280): dar kartlara sığsın diye. */
    public static String paraKisa(double tutar) {
        NumberFormat kisa = NumberFormat.getCurrencyInstance(TR);
        kisa.setMaximumFractionDigits(0);
        return kisa.format(tutar);
    }

    /** DatePicker'ın tarihi her bilgisayarda gün.ay.yıl (19.12.2026) göstermesini sağlar. */
    public static StringConverter<LocalDate> tarihDonusturucu() {
        return new StringConverter<LocalDate>() {
            @Override
            public String toString(LocalDate tarih) {
                return tarih == null ? "" : tarih.format(TARIH);
            }

            @Override
            public LocalDate fromString(String yazi) {
                return yazi == null || yazi.isBlank() ? null : LocalDate.parse(yazi.trim(), TARIH);
            }
        };
    }

    public static void bilgi(String mesaj) {
        goster(Alert.AlertType.INFORMATION, "Bilgi", mesaj);
    }

    public static void uyari(String mesaj) {
        goster(Alert.AlertType.WARNING, "Uyarı", mesaj);
    }

    public static void hata(String mesaj) {
        goster(Alert.AlertType.ERROR, "Hata", mesaj);
    }

    /** Evet/Hayır sorar; "Evet" seçilirse true döner. */
    public static boolean onay(String mesaj) {
        ButtonType evet = new ButtonType("Evet", ButtonBar.ButtonData.YES);
        ButtonType hayir = new ButtonType("Hayır", ButtonBar.ButtonData.NO);
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, mesaj, evet, hayir);
        alert.setTitle("Onay");
        alert.setHeaderText(null);
        return alert.showAndWait().filter(b -> b == evet).isPresent();
    }

    /** SQLite'ın İngilizce hata metnini anlaşılır Türkçe mesaja çevirir. */
    public static String veritabaniHatasi(SQLException e) {
        String mesaj = e.getMessage() == null ? "" : e.getMessage();
        if (mesaj.contains("UNIQUE")) {
            return "Bu kayıt zaten var: aynı plaka veya ehliyet numarası daha önce kaydedilmiş.";
        }
        if (mesaj.contains("FOREIGN KEY")) {
            return "Bu kayıt kiralama geçmişinde kullanıldığı için silinemez.";
        }
        return mesaj.isEmpty() ? "Bilinmeyen veritabanı hatası." : mesaj;
    }

    /** Sayı içeren sütunu para biçimiyle (₺1.250,00) gösterir. */
    public static <T> void paraSutunu(TableColumn<T, Number> sutun) {
        sutun.setCellFactory(k -> new TableCell<T, Number>() {
            @Override
            protected void updateItem(Number deger, boolean bos) {
                super.updateItem(deger, bos);
                setText(bos || deger == null ? null : para(deger.doubleValue()));
            }
        });
    }

    private static void goster(Alert.AlertType tur, String baslik, String mesaj) {
        Alert alert = new Alert(tur);
        alert.setTitle(baslik);
        alert.setHeaderText(null);
        alert.setContentText(mesaj);
        alert.showAndWait();
    }
}
