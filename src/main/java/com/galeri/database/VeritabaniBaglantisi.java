package com.galeri.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * SINGLETON deseni: bu sınıftan programın her yerinde TEK bir nesne vardır.
 * Constructor private olduğu için "new VeritabaniBaglantisi()" yazılamaz;
 * herkes getInstance() ile aynı nesneyi alır. Böylece tek bir veritabanı bağlantısı paylaşılır.
 */
public class VeritabaniBaglantisi {

    // galeri.db dosyası, uygulamanın çalıştığı klasörde otomatik oluşur.
    private static final String URL = "jdbc:sqlite:galeri.db";

    private static VeritabaniBaglantisi ornek;
    private Connection baglanti;

    private VeritabaniBaglantisi() {
    }

    public static synchronized VeritabaniBaglantisi getInstance() {
        if (ornek == null) {
            ornek = new VeritabaniBaglantisi();
        }
        return ornek;
    }

    /** Bağlantı yoksa veya kapanmışsa yenisini açar. */
    public synchronized Connection getBaglanti() throws SQLException {
        if (baglanti == null || baglanti.isClosed()) {
            baglanti = DriverManager.getConnection(URL);
            try (Statement st = baglanti.createStatement()) {
                // SQLite'ta yabancı anahtar (FOREIGN KEY) kontrolü varsayılan olarak kapalıdır, açıyoruz.
                st.execute("PRAGMA foreign_keys = ON");
            }
        }
        return baglanti;
    }

    /**
     * Son eklenen satırın otomatik üretilen id numarasını verir.
     * (getGeneratedKeys() bazı SQLite sürücü sürümlerinde desteklenmediği için bu yol seçildi.)
     */
    public int sonEklenenId() throws SQLException {
        try (Statement st = getBaglanti().createStatement();
             ResultSet rs = st.executeQuery("SELECT last_insert_rowid()")) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    /** Uygulama açılırken çağrılır. Tablolar zaten varsa hiçbir şey yapmaz (IF NOT EXISTS). */
    public void tablolariOlustur() throws SQLException {
        try (Statement st = getBaglanti().createStatement()) {
            st.execute("""
                    CREATE TABLE IF NOT EXISTS araclar (
                        id            INTEGER PRIMARY KEY AUTOINCREMENT,
                        tip           TEXT    NOT NULL CHECK (tip IN ('Binek', 'SUV', 'Ticari')),
                        marka         TEXT    NOT NULL,
                        model         TEXT    NOT NULL,
                        plaka         TEXT    NOT NULL UNIQUE,
                        gunluk_ucret  REAL    NOT NULL CHECK (gunluk_ucret > 0),
                        durum         TEXT    NOT NULL DEFAULT 'BOSTA'
                                      CHECK (durum IN ('BOSTA', 'KIRADA', 'BAKIMDA')),
                        yakit_turu    TEXT    NOT NULL DEFAULT 'Benzin',
                        hiz           INTEGER NOT NULL DEFAULT 0 CHECK (hiz >= 0 AND hiz <= 600),
                        koltuk_sayisi INTEGER NOT NULL DEFAULT 0 CHECK (koltuk_sayisi >= 0 AND koltuk_sayisi <= 60),
                        kapi_sayisi   INTEGER NOT NULL DEFAULT 0 CHECK (kapi_sayisi >= 0 AND kapi_sayisi <= 10),
                        model_yili    INTEGER NOT NULL DEFAULT 0
                                      CHECK (model_yili = 0 OR (model_yili >= 1950 AND model_yili <= 2030)),
                        renk          TEXT    NOT NULL DEFAULT '',
                        kilometre     INTEGER NOT NULL DEFAULT 0 CHECK (kilometre >= 0),
                        motor_hacmi   TEXT    NOT NULL DEFAULT '',
                        beygir_gucu   INTEGER NOT NULL DEFAULT 0 CHECK (beygir_gucu >= 0),
                        gorsel_url    TEXT    NOT NULL DEFAULT ''
                    )""");

            // Eski bir galeri.db dosyası varsa mevcut verileri silmeden eksik sütunları ekle
            eksikAracSutunlariniEkle(st);

            st.execute("""
                    CREATE TABLE IF NOT EXISTS musteriler (
                        id          INTEGER PRIMARY KEY AUTOINCREMENT,
                        ad          TEXT NOT NULL,
                        soyad       TEXT NOT NULL,
                        telefon     TEXT NOT NULL,
                        ehliyet_no  TEXT NOT NULL UNIQUE
                    )""");

            st.execute("""
                    CREATE TABLE IF NOT EXISTS kiralamalar (
                        id                INTEGER PRIMARY KEY AUTOINCREMENT,
                        arac_id           INTEGER NOT NULL REFERENCES araclar(id),
                        musteri_id        INTEGER NOT NULL REFERENCES musteriler(id),
                        baslangic_tarihi  TEXT    NOT NULL,   -- yyyy-MM-dd
                        bitis_tarihi      TEXT    NOT NULL,   -- yyyy-MM-dd
                        toplam_tutar      REAL    NOT NULL CHECK (toplam_tutar >= 0),
                        aktif             INTEGER NOT NULL DEFAULT 1,  -- 1: araç müşteride, 0: iade edildi
                        iade_tarihi       TEXT
                    )""");
        }
    }

    /** Mevcut veritabanında yeni araç sütunları eksikse ALTER TABLE ile otomatik ekler. */
    private void eksikAracSutunlariniEkle(Statement st) throws SQLException {
        Set<String> mevcutSutunlar = new HashSet<>();
        try (ResultSet rs = st.executeQuery("PRAGMA table_info(araclar)")) {
            while (rs.next()) {
                mevcutSutunlar.add(rs.getString("name"));
            }
        }

        Map<String, String> yeniSutunlar = new LinkedHashMap<>();
        yeniSutunlar.put("yakit_turu", "TEXT NOT NULL DEFAULT 'Benzin'");
        yeniSutunlar.put("hiz", "INTEGER NOT NULL DEFAULT 0");
        yeniSutunlar.put("koltuk_sayisi", "INTEGER NOT NULL DEFAULT 0");
        yeniSutunlar.put("kapi_sayisi", "INTEGER NOT NULL DEFAULT 0");
        yeniSutunlar.put("model_yili", "INTEGER NOT NULL DEFAULT 0");
        yeniSutunlar.put("renk", "TEXT NOT NULL DEFAULT ''");
        yeniSutunlar.put("kilometre", "INTEGER NOT NULL DEFAULT 0");
        yeniSutunlar.put("motor_hacmi", "TEXT NOT NULL DEFAULT ''");
        yeniSutunlar.put("beygir_gucu", "INTEGER NOT NULL DEFAULT 0");
        yeniSutunlar.put("gorsel_url", "TEXT NOT NULL DEFAULT ''");

        for (Map.Entry<String, String> sutun : yeniSutunlar.entrySet()) {
            if (!mevcutSutunlar.contains(sutun.getKey())) {
                st.execute("ALTER TABLE araclar ADD COLUMN " + sutun.getKey() + " " + sutun.getValue());
            }
        }
    }

    public synchronized void kapat() {
        try {
            if (baglanti != null && !baglanti.isClosed()) {
                baglanti.close();
            }
        } catch (SQLException ignored) {
            // uygulama kapanırken oluşan hata önemli değil
        }
    }
}