package manajemenkos.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import manajemenkos.dao.KamarDAO;
import manajemenkos.model.Kamar;
import manajemenkos.util.DBConnection;

public class KamarDAOImpl implements KamarDAO {

    @Override
    public List<Kamar> findAll() throws SQLException {
        List<Kamar> list = new ArrayList<>();
        String sql = "SELECT k.id_kamar, k.nomor_kamar, k.id_tipe, t.nama_tipe, k.lantai, k.status "
                   + "FROM kamar k JOIN tipe_kamar t ON k.id_tipe = t.id_tipe ORDER BY k.nomor_kamar";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Kamar k = new Kamar(
                    rs.getInt("id_kamar"),
                    rs.getString("nomor_kamar"),
                    rs.getInt("id_tipe"),
                    rs.getInt("lantai"),
                    rs.getString("status")
                );
                k.setNamaTipe(rs.getString("nama_tipe"));
                list.add(k);
            }
        }
        return list;
    }

    @Override
    public List<Kamar> findByStatus(String status) throws SQLException {
        List<Kamar> list = new ArrayList<>();
        String sql = "SELECT k.id_kamar, k.nomor_kamar, k.id_tipe, t.nama_tipe, k.lantai, k.status "
                   + "FROM kamar k JOIN tipe_kamar t ON k.id_tipe = t.id_tipe WHERE k.status = ? ORDER BY k.nomor_kamar";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Kamar k = new Kamar(
                        rs.getInt("id_kamar"),
                        rs.getString("nomor_kamar"),
                        rs.getInt("id_tipe"),
                        rs.getInt("lantai"),
                        rs.getString("status")
                    );
                    k.setNamaTipe(rs.getString("nama_tipe"));
                    list.add(k);
                }
            }
        }
        return list;
    }

    @Override
    public void insert(Kamar kamar) throws SQLException {
        String sql = "INSERT INTO kamar (nomor_kamar, id_tipe, lantai, status) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kamar.getNomorKamar());
            ps.setInt(2, kamar.getIdTipe());
            ps.setInt(3, kamar.getLantai());
            ps.setString(4, kamar.getStatus());
            ps.executeUpdate();
        }
    }

    @Override
    public void update(Kamar kamar) throws SQLException {
        String sql = "UPDATE kamar SET nomor_kamar = ?, id_tipe = ?, lantai = ?, status = ? WHERE id_kamar = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kamar.getNomorKamar());
            ps.setInt(2, kamar.getIdTipe());
            ps.setInt(3, kamar.getLantai());
            ps.setString(4, kamar.getStatus());
            ps.setInt(5, kamar.getIdKamar());
            ps.executeUpdate();
        }
    }

    @Override
    public void updateStatus(int idKamar, String status) throws SQLException {
        String sql = "UPDATE kamar SET status = ? WHERE id_kamar = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, idKamar);
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(int idKamar) throws SQLException {
        String sql = "DELETE FROM kamar WHERE id_kamar = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idKamar);
            ps.executeUpdate();
        }
    }
}
