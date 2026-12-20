package com.galeri.database;

import com.galeri.model.Kiralama;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * "kiralamalar" tablosu için DAO.
 * Kiralama ve iade işlemleri birden fazla tabloyu değiştirdiği için TRANSACTION (işlem bütünlüğü) kullanır:
 * ya hepsi birden yapılır (commit) ya da hata olursa hiçbiri yapılmaz (rollback).
 */
public class KiralamaDAO {

    // Kiralama + araç + müşteri bilgisini tek sorguda getiren ortak SELECT (JOIN = tabloları birleştirme).
    private static final String SECIM = """
            SELECT k.*, a.marka, a.model, a.plaka, m.ad, m.soyad
            FROM kiralamalar k
            JOIN araclar a ON a.id = k.arac_id
            JOIN musteriler m ON m.id = k.musteri_id
            """;

    private Connection baglanti() throws SQLException {
        return VeritabaniBaglantisi.getInstance().getBaglanti();
    }

    /** Kiralamayı kaydeder VE aracın durumunu otomatik KIRADA yapar (tek işlem içinde). */
    public void kirala(Kiralama k) throws SQLException {
        Connection c = baglanti();
        boolean eskiOtomatikKayit = c.getAutoCommit();
        c.setAutoCommit(false); // işlem başlasın
        try {
            // 1) Araç gerçekten boşta mı? Boştaysa aynı komutla KIRADA yap.
            //    (Etkilenen satır 1 değilse araç boşta değildir.)
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE araclar SET durum = 'KIRADA' WHERE id = ? AND durum = 'BOSTA'")) {
                ps.setInt(1, k.getAracId());
                if (ps.executeUpdate() != 1) {
                    throw new SQLException("Bu araç şu anda boşta değil, kiralanamaz.");
                }
            }

            // 2) Kiralama kaydını ekle
            String sql = "INSERT INTO kiralamalar (arac_id, musteri_id, baslangic_tarihi, bitis_tarihi, toplam_tutar, aktif) "
                    + "VALUES (?, ?, ?, ?, ?, 1)";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, k.getAracId());
                ps.setInt(2, k.getMusteriId());
                ps.setString(3, k.getBaslangicTarihi().toString()); // yyyy-MM-dd
                ps.setString(4, k.getBitisTarihi().toString());
                ps.setDouble(5, k.getToplamTutar());
                ps.executeUpdate();
            }
            k.setId(VeritabaniBaglantisi.getInstance().sonEklenenId());
            c.commit();
        } catch (SQLException e) {
            c.rollback(); // hata varsa yapılan her şeyi geri al
            throw e;
        } finally {
            c.setAutoCommit(eskiOtomatikKayit);
        }
    }

    /** Aracı iade alır: kiralamayı kapatır VE aracın durumunu BOSTA yapar (tek işlem içinde). */
    public void iadeAl(int kiralamaId) throws SQLException {
        Connection c = baglanti();
        boolean eskiOtomatikKayit = c.getAutoCommit();
        c.setAutoCommit(false);
        try {
            int aracId;
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT arac_id FROM kiralamalar WHERE id = ? AND aktif = 1")) {
                ps.setInt(1, kiralamaId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Bu kiralama zaten iade edilmiş veya bulunamadı.");
                    }
                    aracId = rs.getInt("arac_id");
                }
            }

            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE kiralamalar SET aktif = 0, iade_tarihi = ? WHERE id = ?")) {
                ps.setString(1, LocalDate.now().toString());
                ps.setInt(2, kiralamaId);
                ps.executeUpdate();
            }

            try (PreparedStatement ps = c.prepareStatement("UPDATE araclar SET durum = 'BOSTA' WHERE id = ?")) {
                ps.setInt(1, aracId);
                ps.executeUpdate();
            }
            c.commit();
        } catch (SQLException e) {
            c.rollback();
            throw e;
        } finally {
            c.setAutoCommit(eskiOtomatikKayit);
        }
    }

    /** Araç henüz müşteride olan (iade edilmemiş) kiralamalar; bitiş tarihi en yakın olan üstte. */
    public List<Kiralama> aktifKiralamalar() throws SQLException {
        List<Kiralama> liste = new ArrayList<>();
        try (Statement st = baglanti().createStatement();
             ResultSet rs = st.executeQuery(SECIM + " WHERE k.aktif = 1 ORDER BY k.bitis_tarihi")) {
            while (rs.next()) {
                liste.add(satirdanKiralama(rs));
            }
        }
        return liste;
    }

    /** Toplam ciro: yapılan tüm kiralamaların (aktif + iade edilmiş) tutarlarının toplamı. */
    public double toplamCiro() throws SQLException {
        try (Statement st = baglanti().createStatement();
             ResultSet rs = st.executeQuery("SELECT COALESCE(SUM(toplam_tutar), 0) FROM kiralamalar")) {
            return rs.next() ? rs.getDouble(1) : 0.0;
        }
    }

    private Kiralama satirdanKiralama(ResultSet rs) throws SQLException {
        Kiralama k = new Kiralama();
        k.setId(rs.getInt("id"));
        k.setAracId(rs.getInt("arac_id"));
        k.setMusteriId(rs.getInt("musteri_id"));
        k.setTarihler(LocalDate.parse(rs.getString("baslangic_tarihi")),
                LocalDate.parse(rs.getString("bitis_tarihi")));
        k.setToplamTutar(rs.getDouble("toplam_tutar"));
        k.setAktif(rs.getInt("aktif") == 1);
        String iade = rs.getString("iade_tarihi");
        if (iade != null) {
            k.setIadeTarihi(LocalDate.parse(iade));
        }
        k.setAracBilgisi(rs.getString("plaka") + " - " + rs.getString("marka") + " " + rs.getString("model"));
        k.setMusteriAdSoyad(rs.getString("ad") + " " + rs.getString("soyad"));
        return k;
    }
}
