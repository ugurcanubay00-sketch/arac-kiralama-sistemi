package com.galeri.controller;

import com.galeri.model.AracDurumu;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Control;
import javafx.scene.control.Label;
import javafx.scene.control.Labeled;
import javafx.scene.control.ToggleButton;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;
import java.util.Set;

/** CSS kullanmadan saf JavaFX bileşen özellikleriyle görünüm ayarlarını tek merkezde yönetir. */
public final class GorunumYardimci {

    private GorunumYardimci() {
    }

    public static void sayfaArkaplani(Region bolge) {
        kutu(bolge, "#F4F6F8", null, 0, 0);
    }

    public static void kartStili(Region bolge, double radius) {
        kutu(bolge, "#FFFFFF", "#E2E8F0", radius, 1);
        bolge.setEffect(new DropShadow(12, 0, 2, Color.rgb(15, 23, 42, 0.05)));
    }

    public static void kutu(Region bolge, String bgHex, String borderHex, double radius, double borderKalinlik) {
        if (bgHex == null || bgHex.isBlank()) {
            bolge.setBackground(Background.EMPTY);
        } else {
            bolge.setBackground(new Background(new BackgroundFill(
                    Color.web(bgHex), new CornerRadii(radius), Insets.EMPTY)));
        }

        if (borderHex == null || borderHex.isBlank() || borderKalinlik <= 0) {
            bolge.setBorder(Border.EMPTY);
        } else {
            bolge.setBorder(new Border(new BorderStroke(
                    Color.web(borderHex),
                    BorderStrokeStyle.SOLID,
                    new CornerRadii(radius),
                    new BorderWidths(borderKalinlik))));
        }
    }

    public static void kutu(Region bolge, String bgHex, String borderHex, double radius,
                            double borderKalinlik, Insets padding) {
        kutu(bolge, bgHex, borderHex, radius, borderKalinlik);
        bolge.setPadding(padding);
    }

    public static void yazi(Labeled etiket, String hex, double boyut, FontWeight agirlik) {
        etiket.setTextFill(Color.web(hex));
        etiket.setFont(Font.font(null, agirlik, boyut));
    }

    public static void svgCizgi(SVGPath ikon, String strokeHex, double kalinlik) {
        ikon.setFill(Color.TRANSPARENT);
        ikon.setStroke(Color.web(strokeHex));
        ikon.setStrokeWidth(kalinlik);
        ikon.setStrokeLineCap(StrokeLineCap.ROUND);
        ikon.setStrokeLineJoin(StrokeLineJoin.ROUND);
    }

    public static void girdiStili(Control kontrol) {
        Runnable yenile = () -> {
            String kenar = kontrol.isFocused() ? "#0B3B6B" : "#CBD5E1";
            kutu(kontrol, "#FFFFFF", kenar, 8, 1.2);
        };
        kontrol.focusedProperty().addListener((obs, eski, yeni) -> yenile.run());
        yenile.run();
    }

    public static void birincilButon(Button btn) {
        butonStili(btn, "#0B3B6B", "#082D52", "#FFFFFF", null, 8,
                new Insets(8, 16, 8, 16), 13, FontWeight.SEMI_BOLD);
    }

    public static void ikincilButon(Button btn) {
        butonStili(btn, "#FFFFFF", "#F1F5F9", "#1E293B", "#CBD5E1", 8,
                new Insets(8, 14, 8, 14), 13, FontWeight.MEDIUM);
    }

    public static void tehlikeButon(Button btn) {
        butonStili(btn, "#FEE2E2", "#FECACA", "#991B1B", "#FCA5A5", 8,
                new Insets(8, 14, 8, 14), 13, FontWeight.MEDIUM);
    }

    public static void kiralaButon(Button btn) {
        butonStili(btn, "#0F172A", "#1E293B", "#FFFFFF", null, 8,
                new Insets(8, 16, 8, 16), 13, FontWeight.SEMI_BOLD);
    }

    public static void linkButon(Button btn, String yaziHex, String hoverBgHex) {
        butonStili(btn, null, hoverBgHex, yaziHex, null, 6,
                new Insets(5, 9, 5, 9), 12.5, FontWeight.MEDIUM);
    }

    public static void butonStili(Button btn, String bgHex, String hoverBgHex, String yaziHex,
                                  String borderHex, double radius, Insets padding,
                                  double boyut, FontWeight agirlik) {
        Runnable yenile = () -> {
            if (btn.isDisabled()) {
                kutu(btn, "#E2E8F0", borderHex == null ? null : "#CBD5E1", radius, borderHex == null ? 0 : 1, padding);
                yazi(btn, "#64748B", boyut, agirlik);
                btn.setOpacity(1.0);
                btn.setCursor(Cursor.DEFAULT);
            } else {
                String aktifBg = btn.isHover() ? hoverBgHex : bgHex;
                kutu(btn, aktifBg, borderHex, radius, borderHex == null ? 0 : 1, padding);
                yazi(btn, yaziHex, boyut, agirlik);
                btn.setOpacity(1.0);
                btn.setCursor(Cursor.HAND);
            }
        };
        btn.hoverProperty().addListener((obs, eski, yeni) -> yenile.run());
        btn.disabledProperty().addListener((obs, eski, yeni) -> yenile.run());
        yenile.run();
    }

    public static void filtreChipBagla(ToggleButton btn) {
        Runnable yenile = () -> {
            if (btn.isSelected()) {
                kutu(btn, "#0F172A", "#0F172A", 999, 1, new Insets(6, 14, 6, 14));
                yazi(btn, "#FFFFFF", 12.5, FontWeight.SEMI_BOLD);
            } else if (btn.isHover()) {
                kutu(btn, "#F1F5F9", "#94A3B8", 999, 1, new Insets(6, 14, 6, 14));
                yazi(btn, "#0F172A", 12.5, FontWeight.MEDIUM);
            } else {
                kutu(btn, "#FFFFFF", "#CBD5E1", 999, 1, new Insets(6, 14, 6, 14));
                yazi(btn, "#334155", 12.5, FontWeight.MEDIUM);
            }
            btn.setCursor(Cursor.HAND);
        };
        btn.selectedProperty().addListener((obs, eski, yeni) -> yenile.run());
        btn.hoverProperty().addListener((obs, eski, yeni) -> yenile.run());
        yenile.run();
    }

    public static void gorunumButonBagla(ToggleButton btn) {
        Runnable yenile = () -> {
            if (btn.isSelected()) {
                kutu(btn, "#FFFFFF", "#CBD5E1", 6, 1, new Insets(5, 12, 5, 12));
                yazi(btn, "#0F172A", 12, FontWeight.SEMI_BOLD);
            } else if (btn.isHover()) {
                kutu(btn, "#F1F5F9", null, 6, 0, new Insets(5, 12, 5, 12));
                yazi(btn, "#334155", 12, FontWeight.MEDIUM);
            } else {
                kutu(btn, null, null, 6, 0, new Insets(5, 12, 5, 12));
                yazi(btn, "#64748B", 12, FontWeight.MEDIUM);
            }
            btn.setCursor(Cursor.HAND);
        };
        btn.selectedProperty().addListener((obs, eski, yeni) -> yenile.run());
        btn.hoverProperty().addListener((obs, eski, yeni) -> yenile.run());
        yenile.run();
    }

    public static void notrRozet(Label rozet) {
        kutu(rozet, "#F1F5F9", null, 999, 0, new Insets(3, 10, 3, 10));
        yazi(rozet, "#334155", 11.5, FontWeight.SEMI_BOLD);
    }

    public static void durumRozetiUygula(Label rozet, AracDurumu durum) {
        switch (durum) {
            case BOSTA -> {
                kutu(rozet, "#DCFCE7", null, 999, 0, new Insets(3, 10, 3, 10));
                yazi(rozet, "#166534", 11.5, FontWeight.SEMI_BOLD);
            }
            case KIRADA -> {
                kutu(rozet, "#FEE2E2", null, 999, 0, new Insets(3, 10, 3, 10));
                yazi(rozet, "#991B1B", 11.5, FontWeight.SEMI_BOLD);
            }
            case BAKIMDA -> {
                kutu(rozet, "#FEF3C7", null, 999, 0, new Insets(3, 10, 3, 10));
                yazi(rozet, "#92400E", 11.5, FontWeight.SEMI_BOLD);
            }
        }
    }

    private static void menuIkonRengi(Button btn, String renkHex) {
        if (btn.getGraphic() instanceof StackPane kutu) {
            for (Node cocuk : kutu.getChildren()) {
                if (cocuk instanceof SVGPath ikon) {
                    svgCizgi(ikon, renkHex, 1.5);
                }
            }
        }
    }

    /** Sol menü düğmelerine hizalama, ikon rengi, hover ve aktif vurgusunu CSS olmadan bağlar. */
    public static void menuButonlariniHazirla(List<Button> butonlar) {
        for (Button btn : butonlar) {
            btn.setAlignment(Pos.CENTER_LEFT);
            btn.setGraphicTextGap(10);
            btn.getProperties().put("menuAktif", false);
            Runnable yenile = () -> {
                boolean aktif = Boolean.TRUE.equals(btn.getProperties().get("menuAktif"));
                if (aktif) {
                    kutu(btn, "#0B3B6B", null, 8, 0, new Insets(10, 14, 10, 14));
                    yazi(btn, "#FFFFFF", 13.5, FontWeight.SEMI_BOLD);
                    menuIkonRengi(btn, "#FFFFFF");
                } else if (btn.isHover()) {
                    kutu(btn, "#F1F5F9", null, 8, 0, new Insets(10, 14, 10, 14));
                    yazi(btn, "#0F172A", 13.5, FontWeight.MEDIUM);
                    menuIkonRengi(btn, "#0F172A");
                } else {
                    kutu(btn, null, null, 8, 0, new Insets(10, 14, 10, 14));
                    yazi(btn, "#334155", 13.5, FontWeight.MEDIUM);
                    menuIkonRengi(btn, "#64748B");
                }
                btn.setCursor(Cursor.HAND);
            };
            btn.getProperties().put("menuYenile", yenile);
            btn.hoverProperty().addListener((obs, eski, yeni) -> yenile.run());
            yenile.run();
        }
    }

    public static void menuAktifSec(List<Button> butonlar, Button aktifDugme) {
        for (Button btn : butonlar) {
            btn.getProperties().put("menuAktif", btn == aktifDugme);
            Object yenile = btn.getProperties().get("menuYenile");
            if (yenile instanceof Runnable calistir) {
                calistir.run();
            }
        }
    }

    /** Form kartları içindeki tüm alan etiketlerini tek seferde stiller (özel etiketleri hariç tutar). */
    public static void alanEtiketleriniStille(Parent kok, Set<Node> haric) {
        for (Node dugum : kok.getChildrenUnmodifiable()) {
            if (dugum instanceof Label etiket) {
                if (!haric.contains(etiket)) {
                    yazi(etiket, "#334155", 12, FontWeight.SEMI_BOLD);
                }
            } else if (dugum instanceof Control) {
                // TextField, ComboBox, Button gibi kontrollerin iç etiketlerine dokunma
            } else if (dugum instanceof Parent alt) {
                alanEtiketleriniStille(alt, haric);
            }
        }
    }
}