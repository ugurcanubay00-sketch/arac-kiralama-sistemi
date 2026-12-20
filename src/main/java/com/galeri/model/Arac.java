package com.galeri.model;

import java.util.List;
import java.util.Locale;

/**
 * Tüm araçların ortak üst sınıfı.

 * ABSTRACT (soyut) sınıf: "new Arac()" yazılamaz. Sadece BinekArac, SUV ve TicariArac gibi
 * alt sınıflardan nesne üretilir. Ortak alanlar burada, sınıfa özel fiyat kuralı alt sınıflardadır.
 */
public abstract class Arac {

    public static final String TIP_BINEK = "Binek";
    public static final String TIP_SUV = "SUV";
    public static final String TIP_TICARI = "Ticari";
    public static final List<String> TIPLER = List.of(TIP_BINEK, TIP_SUV, TIP_TICARI);
    public static final List<String> YAKIT_TURLERI = List.of("Benzin", "Dizel", "Hibrit", "Elektrik", "LPG", "Benzin-LPG");

    // KAPSÜLLEME: alanlar private. Dışarıdan sadece getter/setter ile ulaşılır,
    // setter içinde de yanlış değerler engellenir.
    private int id;
    private String marka;
    private String model;
    private String plaka;
    private double gunlukUcret;
    private AracDurumu durum;

    // Yeni teknik özellikler ve görsel bağlantısı (tüm alt sınıflar otomatik miras alır)
    private String yakitTuru = "Benzin";
    private int hiz;           // Maksimum hız (km/s)
    private int koltukSayisi;
    private int kapiSayisi;
    private int modelYili;
    private String renk = "";
    private int kilometre;
    private String motorHacmi = ""; // Örn: "1.5", "2.0" veya "Elektrik"
    private int beygirGucu;         // HP
    private String gorselUrl = "";  // İnternet görsel linki (http/https)

    protected Arac(int id, String marka, String model, String plaka, double gunlukUcret, AracDurumu durum) {
        this.id = id;
        setMarka(marka);
        setModel(model);
        setPlaka(plaka);
        setGunlukUcret(gunlukUcret);
        setDurum(durum);
    }

    /**
     * Fabrika metodu: tip yazısına göre doğru alt sınıfı üretir.
     * Mevcut çağrılar bozulmasın diye korundu.
     */
    public static Arac olustur(String tip, int id, String marka, String model,
                               String plaka, double gunlukUcret, AracDurumu durum) {
        if (tip == null) {
            throw new IllegalArgumentException("Araç tipi seçilmelidir.");
        }
        return switch (tip) {
            case TIP_BINEK -> new BinekArac(id, marka, model, plaka, gunlukUcret, durum);
            case TIP_SUV -> new SUV(id, marka, model, plaka, gunlukUcret, durum);
            case TIP_TICARI -> new TicariArac(id, marka, model, plaka, gunlukUcret, durum);
            default -> throw new IllegalArgumentException("Bilinmeyen araç tipi: " + tip);
        };
    }

    /**
     * Tüm teknik özellikler ve görsel URL ile araç nesnesi üreten aşırı yüklenmiş (overloaded) fabrika metodu.
     */
    public static Arac olustur(String tip, int id, String marka, String model,
                               String plaka, double gunlukUcret, AracDurumu durum,
                               String yakitTuru, int hiz, int koltukSayisi, int kapiSayisi,
                               int modelYili, String renk, int kilometre,
                               String motorHacmi, int beygirGucu, String gorselUrl) {
        Arac arac = olustur(tip, id, marka, model, plaka, gunlukUcret, durum);
        arac.detaylariAyarla(yakitTuru, hiz, koltukSayisi, kapiSayisi,
                modelYili, renk, kilometre, motorHacmi, beygirGucu, gorselUrl);
        return arac;
    }

    /** Teknik özellikler ve görsel bilgisini tek seferde ayarlamak için yardımcı metot. */
    public final void detaylariAyarla(String yakitTuru, int hiz, int koltukSayisi, int kapiSayisi,
                                      int modelYili, String renk, int kilometre,
                                      String motorHacmi, int beygirGucu, String gorselUrl) {
        setYakitTuru(yakitTuru);
        setHiz(hiz);
        setKoltukSayisi(koltukSayisi);
        setKapiSayisi(kapiSayisi);
        setModelYili(modelYili);
        setRenk(renk);
        setKilometre(kilometre);
        setMotorHacmi(motorHacmi);
        setBeygirGucu(beygirGucu);
        setGorselUrl(gorselUrl);
    }

    // ---------- Soyut metotlar: her alt sınıf KENDİ kuralıyla doldurmak zorunda ----------

    /** Verilen gün sayısı için toplam kira bedelini hesaplar (alt sınıflar farklı hesaplar). */
    public abstract double fiyatHesapla(int gunSayisi);

    /** "Binek", "SUV" veya "Ticari" döndürür (tabloda ve veritabanında kullanılır). */
    public abstract String getTip();

    /** Kiralama ekranında müşteriye gösterilen kısa fiyat kuralı açıklaması. */
    public abstract String getFiyatKurali();

    // ---------- Alt sınıfların ortak kullandığı yardımcılar ----------

    protected final void gunKontrol(int gunSayisi) {
        if (gunSayisi < 1) {
            throw new IllegalArgumentException("Gün sayısı en az 1 olmalıdır.");
        }
    }

    /** Parayı 2 basamağa yuvarlar (kuruş hassasiyeti). */
    protected static double yuvarla(double tutar) {
        return Math.round(tutar * 100.0) / 100.0;
    }

    // ---------- Temel Getter / Setter ----------

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getMarka() {
        return marka;
    }

    public final void setMarka(String marka) {
        this.marka = Dogrulama.bosOlamaz(marka, "Marka");
    }

    public String getModel() {
        return model;
    }

    public final void setModel(String model) {
        this.model = Dogrulama.bosOlamaz(model, "Model");
    }

    public String getPlaka() {
        return plaka;
    }

    public final void setPlaka(String plaka) {
        this.plaka = Dogrulama.bosOlamaz(plaka, "Plaka").toUpperCase(Locale.ROOT);
    }

    public double getGunlukUcret() {
        return gunlukUcret;
    }

    public final void setGunlukUcret(double gunlukUcret) {
        if (Double.isNaN(gunlukUcret) || Double.isInfinite(gunlukUcret) || gunlukUcret <= 0) {
            throw new IllegalArgumentException("Günlük ücret 0'dan büyük olmalıdır.");
        }
        this.gunlukUcret = gunlukUcret;
    }

    public AracDurumu getDurum() {
        return durum;
    }

    public final void setDurum(AracDurumu durum) {
        if (durum == null) {
            throw new IllegalArgumentException("Araç durumu seçilmelidir.");
        }
        this.durum = durum;
    }

    // ---------- Yeni Özellikler Getter / Setter ----------

    public String getYakitTuru() {
        return yakitTuru;
    }

    public final void setYakitTuru(String yakitTuru) {
        this.yakitTuru = Dogrulama.bosOlamaz(yakitTuru, "Yakıt türü");
    }

    public int getHiz() {
        return hiz;
    }

    public final void setHiz(int hiz) {
        if (hiz < 0 || hiz > 600) {
            throw new IllegalArgumentException("Maksimum hız 0 ile 600 km/s arasında olmalıdır.");
        }
        this.hiz = hiz;
    }

    public int getKoltukSayisi() {
        return koltukSayisi;
    }

    public final void setKoltukSayisi(int koltukSayisi) {
        if (koltukSayisi < 0 || koltukSayisi > 60) {
            throw new IllegalArgumentException("Koltuk sayısı 0 ile 60 arasında olmalıdır.");
        }
        this.koltukSayisi = koltukSayisi;
    }

    public int getKapiSayisi() {
        return kapiSayisi;
    }

    public final void setKapiSayisi(int kapiSayisi) {
        if (kapiSayisi < 0 || kapiSayisi > 10) {
            throw new IllegalArgumentException("Kapı sayısı 0 ile 10 arasında olmalıdır.");
        }
        this.kapiSayisi = kapiSayisi;
    }

    public int getModelYili() {
        return modelYili;
    }

    public final void setModelYili(int modelYili) {
        if (modelYili != 0 && (modelYili < 1950 || modelYili > 2030)) {
            throw new IllegalArgumentException("Model yılı 1950 ile 2030 arasında olmalıdır.");
        }
        this.modelYili = modelYili;
    }

    public String getRenk() {
        return renk;
    }

    public final void setRenk(String renk) {
        this.renk = (renk == null) ? "" : renk.trim();
    }

    public int getKilometre() {
        return kilometre;
    }

    public final void setKilometre(int kilometre) {
        if (kilometre < 0) {
            throw new IllegalArgumentException("Kilometre negatif olamaz.");
        }
        this.kilometre = kilometre;
    }

    public String getMotorHacmi() {
        return motorHacmi;
    }

    public final void setMotorHacmi(String motorHacmi) {
        this.motorHacmi = (motorHacmi == null) ? "" : motorHacmi.trim();
    }

    public int getBeygirGucu() {
        return beygirGucu;
    }

    public final void setBeygirGucu(int beygirGucu) {
        if (beygirGucu < 0) {
            throw new IllegalArgumentException("Beygir gücü negatif olamaz.");
        }
        this.beygirGucu = beygirGucu;
    }

    public String getGorselUrl() {
        return gorselUrl;
    }

    public final void setGorselUrl(String gorselUrl) {
        if (gorselUrl == null || gorselUrl.isBlank()) {
            this.gorselUrl = "";
            return;
        }
        String temiz = gorselUrl.trim();
        String kucuk = temiz.toLowerCase(Locale.ROOT);
        if (!kucuk.startsWith("http://") && !kucuk.startsWith("https://")) {
            throw new IllegalArgumentException("Görsel bağlantısı http:// veya https:// ile başlamalıdır.");
        }
        this.gorselUrl = temiz;
    }

    /** ComboBox'ta görünen yazı: "34 ABC 123 - Renault Clio (Binek)" */
    @Override
    public String toString() {
        return plaka + " - " + marka + " " + model + " (" + getTip() + ")";
    }
}