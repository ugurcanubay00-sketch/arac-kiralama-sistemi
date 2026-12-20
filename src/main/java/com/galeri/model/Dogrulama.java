package com.galeri.model;

/** Model sınıflarının setter metotlarında kullandığı küçük kontrol aracı. */
final class Dogrulama {

    private Dogrulama() {
    }

    /** Boş yazıyı kabul etmez; baştaki/sondaki boşlukları temizleyip döndürür. */
    static String bosOlamaz(String deger, String alanAdi) {
        if (deger == null || deger.isBlank()) {
            throw new IllegalArgumentException(alanAdi + " boş olamaz.");
        }
        return deger.trim();
    }
}
