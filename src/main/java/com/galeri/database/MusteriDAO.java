package com.galeri.database;

import com.galeri.model.Musteri;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** "musteriler" tablosu için DAO. */
public class MusteriDAO {

    private Connection baglanti() throws SQLException {
        return VeritabaniBaglantisi.getInstance().getBaglanti();
    }

    public void ekle(Musteri m) throws SQLException {
        String sql = "INSERT INTO musteriler (ad, soyad, telefon, ehliyet_no) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = baglanti().prepareStatement(sql)) {
            ps.setString(1, m.getAd());
            ps.setString(2, m.getSoyad());
            ps.setString(3, m.getTelefon());
            ps.setString(4, m.getEhliyetNo());
            ps.executeUpdate();
        }
        m.setId(VeritabaniBaglantisi.getInstance().sonEklenenId());
    }

    public void guncelle(Musteri m) throws SQLException {
        String sql = "UPDATE musteriler SET ad = ?, soyad = ?, telefon = ?, ehliyet_no = ? WHERE id = ?";
        try (PreparedStatement ps = baglanti().prepareStatement(sql)) {
            ps.setString(1, m.getAd());
            ps.setString(2, m.getSoyad());
            ps.setString(3, m.getTelefon());
            ps.setString(4, m.getEhliyetNo());
            ps.setInt(5, m.getId());
            ps.executeUpdate();
        }
    }

    public void sil(int id) throws SQLException {
        try (PreparedStatement ps = baglanti().prepareStatement("DELETE FROM musteriler WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<Musteri> tumunuGetir() throws SQLException {
        List<Musteri> liste = new ArrayList<>();
        String sql = "SELECT * FROM musteriler ORDER BY ad, soyad";
        try (Statement st = baglanti().createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                liste.add(new Musteri(
                        rs.getInt("id"),
                        rs.getString("ad"),
                        rs.getString("soyad"),
                        rs.getString("telefon"),
                        rs.getString("ehliyet_no")));
            }
        }
        return liste;
    }
}
