package com.galeri.model;

/**
 * Binek (otomobil) araç. KALITIM: Arac sınıfının tüm alan ve metotlarını miras alır.
 * Fiyat kuralı: normal günlük ücret; 7 gün ve üzeri kiralamalarda %10 indirim.
 */
public class BinekArac extends Arac {

    private static final int UZUN_KIRALAMA_GUNU = 7;
    private static final double UZUN_KIRALAMA_CARPANI = 0.90; // %10 indirim

    public BinekArac(int id, String marka, String model, String plaka, double gunlukUcret, AracDurumu durum) {
        super(id, marka, model, plaka, gunlukUcret, durum);
    }

    /** POLYMORPHISM: aynı metot adı, her alt sınıfta farklı hesap. */
    @Override
    public double fiyatHesapla(int gunSayisi) {
        gunKontrol(gunSayisi);
        double tutar = getGunlukUcret() * gunSayisi;
        if (gunSayisi >= UZUN_KIRALAMA_GUNU) {
            tutar *= UZUN_KIRALAMA_CARPANI;
        }
        return yuvarla(tutar);
    }

    @Override
    public String getTip() {
        return TIP_BINEK;
    }

    @Override
    public String getFiyatKurali() {
        return "Binek: günlük ücret × gün. 7 gün ve üzeri kiralamada %10 indirim.";
    }
}
