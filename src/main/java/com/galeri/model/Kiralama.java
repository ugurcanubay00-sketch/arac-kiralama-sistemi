package com.galeri.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Bir müşterinin bir aracı belirli tarihler arasında kiralama kaydı. */
public class Kiralama {

    private int id;
    private int aracId;
    private int musteriId;
    private LocalDate baslangicTarihi;
    private LocalDate bitisTarihi;
    private LocalDate iadeTarihi;   // araç geri alınınca dolar
    private double toplamTutar;
    private boolean aktif = true;   // true: araç hâlâ müşteride

    // Tabloda göstermek için: sorguda JOIN ile gelir, veritabanında ayrıca saklanmaz.
    private String aracBilgisi;
    private String musteriAdSoyad;

    public Kiralama() {
    }

    public Kiralama(int aracId, int musteriId, LocalDate baslangic, LocalDate bitis, double toplamTutar) {
        setAracId(aracId);
        setMusteriId(musteriId);
        setTarihler(baslangic, bitis);
        setToplamTutar(toplamTutar);
    }

    /** İki tarihi birlikte kontrol eder: bitiş, başlangıçtan en az 1 gün sonra olmalı. */
    public void setTarihler(LocalDate baslangic, LocalDate bitis) {
        if (baslangic == null || bitis == null) {
            throw new IllegalArgumentException("Başlangıç ve bitiş tarihi seçilmelidir.");
        }
        if (!bitis.isAfter(baslangic)) {
            throw new IllegalArgumentException("Bitiş tarihi, başlangıç tarihinden sonra olmalıdır.");
        }
        this.baslangicTarihi = baslangic;
        this.bitisTarihi = bitis;
    }

    public int getGunSayisi() {
        return (int) ChronoUnit.DAYS.between(baslangicTarihi, bitisTarihi);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getAracId() {
        return aracId;
    }

    public void setAracId(int aracId) {
        if (aracId <= 0) {
            throw new IllegalArgumentException("Araç seçilmelidir.");
        }
        this.aracId = aracId;
    }

    public int getMusteriId() {
        return musteriId;
    }

    public void setMusteriId(int musteriId) {
        if (musteriId <= 0) {
            throw new IllegalArgumentException("Müşteri seçilmelidir.");
        }
        this.musteriId = musteriId;
    }

    public LocalDate getBaslangicTarihi() {
        return baslangicTarihi;
    }

    public LocalDate getBitisTarihi() {
        return bitisTarihi;
    }

    public LocalDate getIadeTarihi() {
        return iadeTarihi;
    }

    public void setIadeTarihi(LocalDate iadeTarihi) {
        this.iadeTarihi = iadeTarihi;
    }

    public double getToplamTutar() {
        return toplamTutar;
    }

    public void setToplamTutar(double toplamTutar) {
        if (toplamTutar < 0) {
            throw new IllegalArgumentException("Toplam tutar negatif olamaz.");
        }
        this.toplamTutar = toplamTutar;
    }

    public boolean isAktif() {
        return aktif;
    }

    public void setAktif(boolean aktif) {
        this.aktif = aktif;
    }

    public String getAracBilgisi() {
        return aracBilgisi;
    }

    public void setAracBilgisi(String aracBilgisi) {
        this.aracBilgisi = aracBilgisi;
    }

    public String getMusteriAdSoyad() {
        return musteriAdSoyad;
    }

    public void setMusteriAdSoyad(String musteriAdSoyad) {
        this.musteriAdSoyad = musteriAdSoyad;
    }
}
