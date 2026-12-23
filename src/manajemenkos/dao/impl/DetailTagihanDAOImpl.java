package manajemenkos.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import manajemenkos.dao.DetailTagihanDAO;
import manajemenkos.model.DetailTagihan;
import manajemenkos.util.DBConnection;

public class DetailTagihanDAOImpl implements DetailTagihanDAO {

    @Override
    public List<DetailTagihan> findByTagihan(int idTagihan) throws SQLException {
        List<DetailTagihan> list = new ArrayList<>();
        String sql = "SELECT id_detail, id_tagihan, jenis_biaya, deskripsi, nominal "
            + "FROM detail_tagihan WHERE id_tagihan = ? ORDER BY id_detail ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTagihan);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new DetailTagihan(
                        rs.getInt("id_detail"),
                        rs.getInt("id_tagihan"),
                        rs.getString("jenis_biaya"),
                        rs.getString("deskripsi"),
                        rs.getLong("nominal")
                    ));
                }
            }
        }
        return list;
    }

    @Override
    public void insert(DetailTagihan detail) throws SQLException {
        if (detail.getNominal() <= 0) {
            throw new SQLException("Nominal biaya tambahan harus lebih dari 0.");
        }
        String insertSql = "INSERT INTO detail_tagihan (id_tagihan, jenis_biaya, deskripsi, nominal) "
            + "VALUES (?, ?, ?, ?)";
        String recalcSql = "UPDATE tagihan "
            + "SET total_tagihan = COALESCE((SELECT SUM(nominal) FROM detail_tagihan WHERE id_tagihan = ?), 0) "
            + "WHERE id_tagihan = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement psInsert = conn.prepareStatement(insertSql)) {
                    psInsert.setInt(1, detail.getIdTagihan());
                    psInsert.setString(2, detail.getJenisBiaya());
                    psInsert.setString(3, detail.getDeskripsi());
                    psInsert.setLong(4, detail.getNominal());
                    psInsert.executeUpdate();
                }
                try (PreparedStatement psRecalc = conn.prepareStatement(recalcSql)) {
                    psRecalc.setInt(1, detail.getIdTagihan());
                    psRecalc.setInt(2, detail.getIdTagihan());
                    psRecalc.executeUpdate();
                }
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    @Override
    public void delete(int idDetail, int idTagihan) throws SQLException {
        String deleteSql = "DELETE FROM detail_tagihan WHERE id_detail = ? AND id_tagihan = ?";
        String recalcSql = "UPDATE tagihan "
            + "SET total_tagihan = COALESCE((SELECT SUM(nominal) FROM detail_tagihan WHERE id_tagihan = ?), 0) "
            + "WHERE id_tagihan = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement psDel = conn.prepareStatement(deleteSql)) {
                    psDel.setInt(1, idDetail);
                    psDel.setInt(2, idTagihan);
                    psDel.executeUpdate();
                }
                try (PreparedStatement psRecalc = conn.prepareStatement(recalcSql)) {
                    psRecalc.setInt(1, idTagihan);
                    psRecalc.setInt(2, idTagihan);
                    psRecalc.executeUpdate();
                }
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }
}
