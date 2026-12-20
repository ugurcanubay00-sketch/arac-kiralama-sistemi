package com.galeri.model;

/**
 * Ticari araç (van, kamyonet...). Fiyat kuralı: günlük ücret × gün × 1,10 + her gün için 60 TL yük sigortası.
 */
public class TicariArac extends Arac {

    private static final double TICARI_CARPAN = 1.10;
    private static final double GUNLUK_YUK_SIGORTASI = 60.0;

    public TicariArac(int id, String marka, String model, String plaka, double gunlukUcret, AracDurumu durum) {
        super(id, marka, model, plaka, gunlukUcret, durum);
    }

    @Override
    public double fiyatHesapla(int gunSayisi) {
        gunKontrol(gunSayisi);
        return yuvarla(getGunlukUcret() * gunSayisi * TICARI_CARPAN + GUNLUK_YUK_SIGORTASI * gunSayisi);
    }

    @Override
    public String getTip() {
        return TIP_TICARI;
    }

    @Override
    public String getFiyatKurali() {
        return "Ticari: günlük ücret × gün × 1,10 + günlük 60 TL yük sigortası.";
    }
}
