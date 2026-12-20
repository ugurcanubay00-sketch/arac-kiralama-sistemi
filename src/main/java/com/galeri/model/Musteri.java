package com.galeri.model;

/** Araç kiralayan müşteri. Alanlar private; kontrol setter metotlarında yapılır (kapsülleme). */
public class Musteri {

    private int id;
    private String ad;
    private String soyad;
    private String telefon;
    private String ehliyetNo;

    public Musteri(int id, String ad, String soyad, String telefon, String ehliyetNo) {
        this.id = id;
        setAd(ad);
        setSoyad(soyad);
        setTelefon(telefon);
        setEhliyetNo(ehliyetNo);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getAd() {
        return ad;
    }

    public final void setAd(String ad) {
        this.ad = Dogrulama.bosOlamaz(ad, "Ad");
    }

    public String getSoyad() {
        return soyad;
    }

    public final void setSoyad(String soyad) {
        this.soyad = Dogrulama.bosOlamaz(soyad, "Soyad");
    }

    public String getTelefon() {
        return telefon;
    }

    /** Boşluk, tire ve parantezleri atar; geriye 10-13 haneli numara kalmalı (örn. 05321234567). */
    public final void setTelefon(String telefon) {
        String temiz = Dogrulama.bosOlamaz(telefon, "Telefon").replaceAll("[\\s()\\-]", "");
        if (!temiz.matches("\\+?\\d{10,13}")) {
            throw new IllegalArgumentException("Telefon numarası geçersiz (örn. 0532 123 45 67).");
        }
        this.telefon = temiz;
    }

    public String getEhliyetNo() {
        return ehliyetNo;
    }

    public final void setEhliyetNo(String ehliyetNo) {
        this.ehliyetNo = Dogrulama.bosOlamaz(ehliyetNo, "Ehliyet numarası");
    }

    public String getAdSoyad() {
        return ad + " " + soyad;
    }

    /** ComboBox'ta görünen yazı. */
    @Override
    public String toString() {
        return getAdSoyad() + " (" + ehliyetNo + ")";
    }
}
