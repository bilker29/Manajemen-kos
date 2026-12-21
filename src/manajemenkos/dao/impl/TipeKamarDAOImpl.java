package manajemenkos.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import manajemenkos.dao.TipeKamarDAO;
import manajemenkos.model.TipeKamar;
import manajemenkos.util.DBConnection;

public class TipeKamarDAOImpl implements TipeKamarDAO {

    @Override
    public List<TipeKamar> findAll() throws SQLException {
        List<TipeKamar> list = new ArrayList<>();
        String sql = "SELECT id_tipe, nama_tipe, harga_bulanan, fasilitas FROM tipe_kamar ORDER BY nama_tipe";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new TipeKamar(
                    rs.getInt("id_tipe"),
                    rs.getString("nama_tipe"),
                    rs.getLong("harga_bulanan"),
                    rs.getString("fasilitas")
                ));
            }
        }
        return list;
    }

    @Override
    public void insert(TipeKamar tipe) throws SQLException {
        String sql = "INSERT INTO tipe_kamar (nama_tipe, harga_bulanan, fasilitas) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tipe.getNamaTipe());
            ps.setLong(2, tipe.getHargaBulanan());
            ps.setString(3, tipe.getFasilitas());
            ps.executeUpdate();
        }
    }

    @Override
    public void update(TipeKamar tipe) throws SQLException {
        String sql = "UPDATE tipe_kamar SET nama_tipe = ?, harga_bulanan = ?, fasilitas = ? WHERE id_tipe = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tipe.getNamaTipe());
            ps.setLong(2, tipe.getHargaBulanan());
            ps.setString(3, tipe.getFasilitas());
            ps.setInt(4, tipe.getIdTipe());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(int idTipe) throws SQLException {
        String sql = "DELETE FROM tipe_kamar WHERE id_tipe = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTipe);
            ps.executeUpdate();
        }
    }
}
