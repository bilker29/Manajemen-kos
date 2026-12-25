package manajemenkos.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import manajemenkos.dao.LaporanDAO;
import manajemenkos.model.LaporanPendapatanTipe;
import manajemenkos.model.LaporanTunggakan;
import manajemenkos.util.DBConnection;

public class LaporanDAOImpl implements LaporanDAO {

  @Override
  public List<LaporanTunggakan> getTunggakanPerBulan(int bulan, int tahun)
    throws SQLException {
    List<LaporanTunggakan> list = new ArrayList<>();
    String sql =
      "SELECT k.nomor_kamar, p.nama_lengkap, t.bulan, t.tahun, " +
      "t.tanggal_jatuh_tempo, t.total_tagihan, t.status " +
      "FROM tagihan t " +
      "JOIN sewa s ON t.id_sewa = s.id_sewa " +
      "JOIN kamar k ON s.id_kamar = k.id_kamar " +
      "JOIN penghuni p ON s.id_penghuni = p.id_penghuni " +
      "WHERE t.bulan = ? AND t.tahun = ? " +
      "AND t.status IN ('BELUM_LUNAS', 'CICIL') " +
      "ORDER BY t.tanggal_jatuh_tempo ASC, k.nomor_kamar ASC";

    try (
      Connection conn = DBConnection.getConnection();
      PreparedStatement ps = conn.prepareStatement(sql)
    ) {
      ps.setInt(1, bulan);
      ps.setInt(2, tahun);
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
          list.add(
            new LaporanTunggakan(
              rs.getString("nomor_kamar"),
              rs.getString("nama_lengkap"),
              rs.getInt("bulan"),
              rs.getInt("tahun"),
              rs.getDate("tanggal_jatuh_tempo"),
              rs.getLong("total_tagihan"),
              rs.getString("status")
            )
          );
        }
      }
    }
    return list;
  }

  @Override
  public List<LaporanPendapatanTipe> getPendapatanPerTipeKamar(
    int bulan,
    int tahun
  ) throws SQLException {
    List<LaporanPendapatanTipe> list = new ArrayList<>();
    String sql =
      "SELECT tk.nama_tipe, " +
      "COUNT(t.id_tagihan) AS jumlah_tagihan, " +
      "COALESCE(SUM(t.total_tagihan), 0) AS total_pendapatan " +
      "FROM tipe_kamar tk " +
      "LEFT JOIN kamar k ON tk.id_tipe = k.id_tipe " +
      "LEFT JOIN sewa s ON k.id_kamar = s.id_kamar " +
      "LEFT JOIN tagihan t ON s.id_sewa = t.id_sewa " +
      "AND t.bulan = ? AND t.tahun = ? AND t.status = 'LUNAS' " +
      "GROUP BY tk.id_tipe, tk.nama_tipe " +
      "ORDER BY tk.nama_tipe ASC";

    try (
      Connection conn = DBConnection.getConnection();
      PreparedStatement ps = conn.prepareStatement(sql)
    ) {
      ps.setInt(1, bulan);
      ps.setInt(2, tahun);
      try (ResultSet rs = ps.executeQuery()) {
        while (rs.next()) {
          list.add(
            new LaporanPendapatanTipe(
              rs.getString("nama_tipe"),
              rs.getInt("jumlah_tagihan"),
              rs.getLong("total_pendapatan")
            )
          );
        }
      }
    }
    return list;
  }
}
