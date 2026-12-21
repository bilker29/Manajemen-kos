package manajemenkos.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import manajemenkos.dao.PenghuniDAO;
import manajemenkos.model.Penghuni;
import manajemenkos.util.DBConnection;

public class PenghuniDAOImpl implements PenghuniDAO {

    @Override
    public List<Penghuni> findAll() throws SQLException {
        List<Penghuni> list = new ArrayList<>();
        String sql = "SELECT id_penghuni, nik, nama_lengkap, no_hp, alamat_asal, aktif FROM penghuni ORDER BY nama_lengkap";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    @Override
    public List<Penghuni> findAktif() throws SQLException {
        List<Penghuni> list = new ArrayList<>();
        String sql = "SELECT id_penghuni, nik, nama_lengkap, no_hp, alamat_asal, aktif FROM penghuni WHERE aktif = 1 ORDER BY nama_lengkap";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    @Override
    public void insert(Penghuni penghuni) throws SQLException {
        String sql = "INSERT INTO penghuni (nik, nama_lengkap, no_hp, alamat_asal, aktif) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, penghuni.getNik());
            ps.setString(2, penghuni.getNamaLengkap());
            ps.setString(3, penghuni.getNoHp());
            ps.setString(4, penghuni.getAlamatAsal());
            ps.setBoolean(5, penghuni.isAktif());
            ps.executeUpdate();
        }
    }

    @Override
    public void update(Penghuni penghuni) throws SQLException {
        String sql = "UPDATE penghuni SET nik = ?, nama_lengkap = ?, no_hp = ?, alamat_asal = ?, aktif = ? WHERE id_penghuni = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, penghuni.getNik());
            ps.setString(2, penghuni.getNamaLengkap());
            ps.setString(3, penghuni.getNoHp());
            ps.setString(4, penghuni.getAlamatAsal());
            ps.setBoolean(5, penghuni.isAktif());
            ps.setInt(6, penghuni.getIdPenghuni());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(int idPenghuni) throws SQLException {
        String sql = "DELETE FROM penghuni WHERE id_penghuni = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPenghuni);
            ps.executeUpdate();
        }
    }

    private Penghuni mapRow(ResultSet rs) throws SQLException {
        return new Penghuni(
            rs.getInt("id_penghuni"),
            rs.getString("nik"),
            rs.getString("nama_lengkap"),
            rs.getString("no_hp"),
            rs.getString("alamat_asal"),
            rs.getBoolean("aktif")
        );
    }
}
