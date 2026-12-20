package com.galeri.database;

import com.galeri.model.Arac;
import com.galeri.model.AracDurumu;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * DAO (Data Access Object) deseni: "araclar" tablosuyla ilgili TÜM SQL işleri sadece burada yazılır.
 * Controller sınıfları SQL bilmez, sadece bu sınıfın metotlarını çağırır.
 */
public class AracDAO {

    private Connection baglanti() throws SQLException {
        return VeritabaniBaglantisi.getInstance().getBaglanti();
    }

    public void ekle(Arac arac) throws SQLException {
        String sql = """
                INSERT INTO araclar (
                    tip, marka, model, plaka, gunluk_ucret, durum,
                    yakit_turu, hiz, koltuk_sayisi, kapi_sayisi,
                    model_yili, renk, kilometre, motor_hacmi, beygir_gucu, gorsel_url
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = baglanti().prepareStatement(sql)) {
            parametreleriDoldur(ps, arac);
            ps.executeUpdate();
        }
        arac.setId(VeritabaniBaglantisi.getInstance().sonEklenenId());
    }

    public void guncelle(Arac arac) throws SQLException {
        String sql = """
                UPDATE araclar SET
                    tip = ?, marka = ?, model = ?, plaka = ?, gunluk_ucret = ?, durum = ?,
                    yakit_turu = ?, hiz = ?, koltuk_sayisi = ?, kapi_sayisi = ?,
                    model_yili = ?, renk = ?, kilometre = ?, motor_hacmi = ?, beygir_gucu = ?, gorsel_url = ?
                WHERE id = ?
                """;
        try (PreparedStatement ps = baglanti().prepareStatement(sql)) {
            parametreleriDoldur(ps, arac);
            ps.setInt(17, arac.getId());
            ps.executeUpdate();
        }
    }

    /** ekle() ve guncelle() sorgularındaki ilk 16 ortak parametreyi tek yerden doldurur. */
    private void parametreleriDoldur(PreparedStatement ps, Arac arac) throws SQLException {
        ps.setString(1, arac.getTip());
        ps.setString(2, arac.getMarka());
        ps.setString(3, arac.getModel());
        ps.setString(4, arac.getPlaka());
        ps.setDouble(5, arac.getGunlukUcret());
        ps.setString(6, arac.getDurum().name());
        ps.setString(7, arac.getYakitTuru());
        ps.setInt(8, arac.getHiz());
        ps.setInt(9, arac.getKoltukSayisi());
        ps.setInt(10, arac.getKapiSayisi());
        ps.setInt(11, arac.getModelYili());
        ps.setString(12, arac.getRenk());
        ps.setInt(13, arac.getKilometre());
        ps.setString(14, arac.getMotorHacmi());
        ps.setInt(15, arac.getBeygirGucu());
        ps.setString(16, arac.getGorselUrl());
    }

    public void sil(int id) throws SQLException {
        try (PreparedStatement ps = baglanti().prepareStatement("DELETE FROM araclar WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<Arac> tumunuGetir() throws SQLException {
        return filtrele(null, null);
    }

    public List<Arac> bostakiler() throws SQLException {
        return filtrele(null, AracDurumu.BOSTA);
    }

    /**
     * Plakaya ve/veya duruma göre filtreler. Boş bırakılan (null) filtre uygulanmaz.
     * Plaka için "içinde geçiyorsa" araması yapılır (34 yazınca 34 ile başlayanlar gelir).
     */
    public List<Arac> filtrele(String plaka, AracDurumu durum) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT * FROM araclar WHERE 1 = 1");
        boolean plakaVar = plaka != null && !plaka.isBlank();
        if (plakaVar) {
            sql.append(" AND plaka LIKE ?");
        }
        if (durum != null) {
            sql.append(" AND durum = ?");
        }
        sql.append(" ORDER BY id DESC");

        List<Arac> liste = new ArrayList<>();
        try (PreparedStatement ps = baglanti().prepareStatement(sql.toString())) {
            int sira = 1;
            if (plakaVar) {
                ps.setString(sira++, "%" + plaka.trim().toUpperCase(Locale.ROOT) + "%");
            }
            if (durum != null) {
                ps.setString(sira, durum.name());
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(satirdanArac(rs));
                }
            }
        }
        return liste;
    }

    /** durum == null ise tüm araçların sayısını verir. */
    public int sayiGetir(AracDurumu durum) throws SQLException {
        String sql = durum == null
                ? "SELECT COUNT(*) FROM araclar"
                : "SELECT COUNT(*) FROM araclar WHERE durum = ?";
        try (PreparedStatement ps = baglanti().prepareStatement(sql)) {
            if (durum != null) {
                ps.setString(1, durum.name());
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /** Veritabanındaki bir satırı Arac nesnesine çevirir (doğru alt sınıfı fabrika seçer). */
    private Arac satirdanArac(ResultSet rs) throws SQLException {
        String yakitTuru = rs.getString("yakit_turu");
        if (yakitTuru == null || yakitTuru.isBlank()) {
            yakitTuru = "Benzin";
        }
        return Arac.olustur(
                rs.getString("tip"),
                rs.getInt("id"),
                rs.getString("marka"),
                rs.getString("model"),
                rs.getString("plaka"),
                rs.getDouble("gunluk_ucret"),
                AracDurumu.valueOf(rs.getString("durum")),
                yakitTuru,
                rs.getInt("hiz"),
                rs.getInt("koltuk_sayisi"),
                rs.getInt("kapi_sayisi"),
                rs.getInt("model_yili"),
                rs.getString("renk"),
                rs.getInt("kilometre"),
                rs.getString("motor_hacmi"),
                rs.getInt("beygir_gucu"),
                rs.getString("gorsel_url"));
    }
}