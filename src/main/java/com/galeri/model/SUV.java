package com.galeri.model;

/**
 * SUV araç. Fiyat kuralı: günlük ücret × gün × 1,25 (lüks çarpanı) + 150 TL sabit sigorta.
 */
public class SUV extends Arac {

    private static final double LUKS_CARPANI = 1.25;
    private static final double SABIT_SIGORTA = 150.0;

    public SUV(int id, String marka, String model, String plaka, double gunlukUcret, AracDurumu durum) {
        super(id, marka, model, plaka, gunlukUcret, durum);
    }

    @Override
    public double fiyatHesapla(int gunSayisi) {
        gunKontrol(gunSayisi);
        return yuvarla(getGunlukUcret() * gunSayisi * LUKS_CARPANI + SABIT_SIGORTA);
    }

    @Override
    public String getTip() {
        return TIP_SUV;
    }

    @Override
    public String getFiyatKurali() {
        return "SUV: günlük ücret × gün × 1,25 + 150 TL sabit sigorta.";
    }
}
