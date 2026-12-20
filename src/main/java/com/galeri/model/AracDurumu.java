package com.galeri.model;

/**
 * Bir aracın içinde bulunabileceği durumlar.
 * ENUM: "sabit seçenekler listesi" demektir. Durum olarak sadece bu üç değer yazılabilir,
 * böylece "Bosta", "boşta", "BOŞTA" gibi yazım hataları olmaz.
 */
public enum AracDurumu {
    BOSTA("Boşta"),
    KIRADA("Kirada"),
    BAKIMDA("Bakımda");

    private final String etiket; // ekranda görünen Türkçe yazı

    AracDurumu(String etiket) {
        this.etiket = etiket;
    }

    /** ComboBox ve tabloda "Boşta" gibi görünmesi için. Veritabanına name() yazılır ("BOSTA"). */
    @Override
    public String toString() {
        return etiket;
    }
}
