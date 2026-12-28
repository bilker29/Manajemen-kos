package manajemenkos.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import manajemenkos.dao.KeluhanDAO;
import manajemenkos.model.Keluhan;
import manajemenkos.util.DBConnection;

public class KeluhanDAOImpl implements KeluhanDAO {

  private static final String BASE_SELECT =
    "SELECT k.id_keluhan, k.id_kamar, k.id_pelapor, k.deskripsi, k.tanggal_lapor, k.status, " +
    "km.nomor_kamar, p.nama_lengkap AS nama_pelapor " +
    "FROM keluhan k " +
    "LEFT JOIN kamar km ON k.id_kamar = km.id_kamar " +
    "LEFT JOIN pengguna p ON k.id_pelapor = p.id_pengguna ";

  @Override
  public boolean insert(Keluhan keluhan) {
    String sql =
      "INSERT INTO keluhan (id_kamar, id_pelapor, deskripsi, tanggal_lapor, status) " +
      "VALUES (?, ?, ?, ?, ?)";
    try (
      Connection conn = DBConnection.getConnection();
      PreparedStatement ps = conn.prepareStatement(
        sql,
        Statement.RETURN_GENERATED_KEYS
      )
    ) {
      ps.setInt(1, keluhan.getIdKamar());
      ps.setInt(2, keluhan.getIdPelapor());
      ps.setString(3, keluhan.getDeskripsi());
      ps.setDate(4, keluhan.getTanggalLapor());
      ps.setString(5, keluhan.getStatus());

      int affected = ps.executeUpdate();
      if (affected > 0) {
        try (ResultSet rs = ps.getGeneratedKeys()) {
          if (rs.next()) {
            keluhan.setIdKeluhan(rs.getInt(1));
          }
        }
        return true;
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }
    return false;
  }

  @Override
  public boolean update(Keluhan keluhan) {
    String sql =
      "UPDATE keluhan SET id_kamar = ?, id_pelapor = ?, deskripsi = ?, " +
      "tanggal_lapor = ?, status = ? WHERE id_keluhan = ?";
    try (
      Connection conn = DBConnection.getConnection();
      PreparedStatement ps = conn.prepareStatement(sql)
    ) {
      ps.setInt(1, keluhan.getIdKamar());
      ps.setInt(2, keluhan.getIdPelapor());
      ps.setString(3, keluhan.getDeskripsi());
      ps.setDate(4, keluhan.getTanggalLapor());
      ps.setString(5, keluhan.getStatus());
      ps.setInt(6, keluhan.getIdKeluhan());

      return ps.executeUpdate() > 0;
    } catch (SQLException e) {
      e.printStackTrace();
    }
    return false;
  }

  @Override
  public boolean updateStatus(int idKeluhan, String status) {
    String sql = "UPDATE keluhan SET status = ? WHERE id_keluhan = ?";
    try (
      Connection conn = DBConnection.getConnection();
      PreparedStatement ps = conn.prepareStatement(sql)
    ) {
      ps.setString(1, status);
      ps.setInt(2, idKeluhan);

      return ps.executeUpdate() > 0;
    } catch (SQLException e) {
      e.printStackTrace();
    }
    return false;
  }

  @Override
  public boolean delete(int idKeluhan) {
    String sql = "DELETE FROM keluhan WHERE id_keluhan = ?";
    try (
      Connection conn = DBConnection.getConnection();
      PreparedStatement ps = conn.prepareStatement(sql)
    ) {
      ps.setInt(1, idKeluhan);
      return ps.executeUpdate() > 0;
    } catch (SQLException e) {
      e.printStackTrace();
    }
    return false;
  }

  @Override
  public Keluhan findById(int idKeluhan) {
    String sql = BASE_SELECT + "WHERE k.id_keluhan = ?";
    try (
      Connection conn = DBConnection.getConnection();
      PreparedStatement ps = conn.prepareStatement(sql)
    ) {
      ps.setInt(1, idKeluhan);
      try (ResultSet rs = ps.executeQuery()) {
        if (rs.next()) {
          return mapRow(rs);
        }
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }
    return null;
  }

  @Override
  public List<Keluhan> findAll() {
    List<Keluhan> list = new ArrayList<>();
    String sql =
      BASE_SELECT + "ORDER BY k.tanggal_lapor DESC, k.id_keluhan DESC";
    try (
      Connection conn = DBConnection.getConnection();
      PreparedStatement ps = conn.prepareStatement(sql);
      ResultSet rs = ps.executeQuery()
    ) {
      while (rs.next()) {
        list.add(mapRow(rs));
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }
    return list;
  }

  @Override
  public List<Keluhan> findByStatus(String status) {
    List<Keluhan> list = new ArrayList<>();
    String sql =
      BASE_SELECT +
      "WHERE k.status = ? ORDER BY k.tanggal_lapor DESC, k.id_keluhan DESC";
    try (
      Connection conn = DBConnection.getConnection();
      PreparedStatement ps = conn.prepareStatement(sql)
    ) {
      ps.setString(1, status);
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
          list.add(mapRow(rs));
        }
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }
    return list;
  }

  private Keluhan mapRow(ResultSet rs) throws SQLException {
    Keluhan keluhan = new Keluhan();
    keluhan.setIdKeluhan(rs.getInt("id_keluhan"));
    keluhan.setIdKamar(rs.getInt("id_kamar"));
    keluhan.setIdPelapor(rs.getInt("id_pelapor"));
    keluhan.setDeskripsi(rs.getString("deskripsi"));
    keluhan.setTanggalLapor(rs.getDate("tanggal_lapor"));
    keluhan.setStatus(rs.getString("status"));
    keluhan.setNomorKamar(rs.getString("nomor_kamar"));
    keluhan.setNamaPelapor(rs.getString("nama_pelapor"));
    return keluhan;
  }
}
