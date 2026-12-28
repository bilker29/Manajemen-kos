package manajemenkos.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import manajemenkos.dao.PembayaranDAO;
import manajemenkos.model.Pembayaran;
import manajemenkos.util.DBConnection;

public class PembayaranDAOImpl implements PembayaranDAO {

    private static final String BASE_SELECT =
        "SELECT pb.id_pembayaran, pb.id_tagihan, pb.tanggal_bayar, pb.jumlah_bayar, "
        + "pb.denda, pb.keterangan, t.bulan, t.tahun, k.nomor_kamar, p.nama_lengkap "
        + "FROM pembayaran pb "
        + "JOIN tagihan t ON pb.id_tagihan = t.id_tagihan "
        + "JOIN sewa s ON t.id_sewa = s.id_sewa "
        + "JOIN kamar k ON s.id_kamar = k.id_kamar "
        + "JOIN penghuni p ON s.id_penghuni = p.id_penghuni ";

    private Pembayaran mapRow(ResultSet rs) throws SQLException {
        Pembayaran pb = new Pembayaran(
            rs.getInt("id_pembayaran"),
            rs.getInt("id_tagihan"),
            rs.getDate("tanggal_bayar"),
            rs.getLong("jumlah_bayar"),
            rs.getLong("denda"),
            rs.getString("keterangan")
        );
        pb.setBulanTagihan(rs.getInt("bulan"));
        pb.setTahunTagihan(rs.getInt("tahun"));
        pb.setNomorKamar(rs.getString("nomor_kamar"));
        pb.setNamaPenghuni(rs.getString("nama_lengkap"));
        return pb;
    }

    @Override
    public List<Pembayaran> findAll() throws SQLException {
        List<Pembayaran> list = new ArrayList<>();
        String sql = BASE_SELECT + "ORDER BY pb.tanggal_bayar DESC, pb.id_pembayaran DESC";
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
    public List<Pembayaran> findByTagihan(int idTagihan) throws SQLException {
        List<Pembayaran> list = new ArrayList<>();
        String sql = BASE_SELECT
            + "WHERE pb.id_tagihan = ? "
            + "ORDER BY pb.tanggal_bayar ASC, pb.id_pembayaran ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTagihan);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    @Override
    public long getTotalDibayarByTagihan(int idTagihan) throws SQLException {
        String sql = "SELECT COALESCE(SUM(jumlah_bayar), 0) AS total FROM pembayaran WHERE id_tagihan = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTagihan);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong("total");
                }
            }
        }
        return 0L;
    }

    @Override
    public long getTotalDendaDibayarByTagihan(int idTagihan) throws SQLException {
        String sql = "SELECT COALESCE(SUM(denda), 0) AS total_denda FROM pembayaran WHERE id_tagihan = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTagihan);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getLong("total_denda");
                }
            }
        }
        return 0L;
    }

    @Override
    public void simpanPembayaranDanUpdateStatus(Pembayaran p, String statusBaru) throws SQLException {
        if (p == null) {
            throw new IllegalArgumentException("Objek pembayaran tidak boleh null.");
        }
        if (!"CICIL".equals(statusBaru) && !"LUNAS".equals(statusBaru)) {
            throw new IllegalArgumentException("Status baru tagihan harus 'CICIL' atau 'LUNAS'.");
        }

        String insertSql = "INSERT INTO pembayaran "
            + "(id_tagihan, tanggal_bayar, jumlah_bayar, denda, keterangan) "
            + "VALUES (?, ?, ?, ?, ?)";
        String updateStatusSql = "UPDATE tagihan SET status = ? WHERE id_tagihan = ?";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement psInsert = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                psInsert.setInt(1, p.getIdTagihan());
                psInsert.setDate(2, p.getTanggalBayar());
                psInsert.setLong(3, p.getJumlahBayar());
                psInsert.setLong(4, p.getDenda());
                if (p.getKeterangan() == null) {
                    psInsert.setNull(5, Types.VARCHAR);
                } else {
                    psInsert.setString(5, p.getKeterangan());
                }
                psInsert.executeUpdate();

                try (ResultSet keys = psInsert.getGeneratedKeys()) {
                    if (keys.next()) {
                        p.setIdPembayaran(keys.getInt(1));
                    }
                }
            }

            try (PreparedStatement psUpdate = conn.prepareStatement(updateStatusSql)) {
                psUpdate.setString(1, statusBaru);
                psUpdate.setInt(2, p.getIdTagihan());
                int affected = psUpdate.executeUpdate();
                if (affected == 0) {
                    throw new SQLException(
                        "Gagal memperbarui status tagihan #" + p.getIdTagihan()
                        + " (baris tagihan tidak ditemukan)."
                    );
                }
            }

            conn.commit();
        } catch (SQLException | RuntimeException ex) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    ex.addSuppressed(rollbackEx);
                }
            }
            throw ex;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException resetEx) {
                    // Koneksi akan segera ditutup
                }
                try {
                    conn.close();
                } catch (SQLException closeEx) {
                    // Abaikan error saat menutup koneksi
                }
            }
        }
    }
}
