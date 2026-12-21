package manajemenkos.dao.impl;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import manajemenkos.dao.SewaDAO;
import manajemenkos.model.Sewa;
import manajemenkos.util.DBConnection;

public class SewaDAOImpl implements SewaDAO {

    @Override
    public List<Sewa> findAllAktif() throws SQLException {
        List<Sewa> list = new ArrayList<>();
        String sql = "SELECT s.id_sewa, s.id_kamar, k.nomor_kamar, s.id_penghuni, p.nama_lengkap, "
                   + "s.tanggal_mulai, s.tanggal_selesai, s.status "
                   + "FROM sewa s "
                   + "JOIN kamar k ON s.id_kamar = k.id_kamar "
                   + "JOIN penghuni p ON s.id_penghuni = p.id_penghuni "
                   + "WHERE s.status = 'AKTIF' ORDER BY s.tanggal_mulai DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Sewa s = new Sewa(
                    rs.getInt("id_sewa"),
                    rs.getInt("id_kamar"),
                    rs.getInt("id_penghuni"),
                    rs.getDate("tanggal_mulai"),
                    rs.getDate("tanggal_selesai"),
                    rs.getString("status")
                );
                s.setNomorKamar(rs.getString("nomor_kamar"));
                s.setNamaPenghuni(rs.getString("nama_lengkap"));
                list.add(s);
            }
        }
        return list;
    }

    @Override
    public void checkIn(Sewa sewa) throws SQLException {
        String cekSql = "SELECT status FROM kamar WHERE id_kamar = ? FOR UPDATE";
        String insertSql = "INSERT INTO sewa (id_kamar, id_penghuni, tanggal_mulai, status) VALUES (?, ?, ?, 'AKTIF')";
        String updateKamarSql = "UPDATE kamar SET status = 'TERISI' WHERE id_kamar = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement psCek = conn.prepareStatement(cekSql)) {
                    psCek.setInt(1, sewa.getIdKamar());
                    try (ResultSet rs = psCek.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Kamar tidak ditemukan.");
                        }
                        String statusKamar = rs.getString("status");
                        if (!"KOSONG".equalsIgnoreCase(statusKamar)) {
                            throw new SQLException("Kamar tidak tersedia (status: " + statusKamar + ").");
                        }
                    }
                }

                try (PreparedStatement psInsert = conn.prepareStatement(insertSql)) {
                    psInsert.setInt(1, sewa.getIdKamar());
                    psInsert.setInt(2, sewa.getIdPenghuni());
                    psInsert.setDate(3, sewa.getTanggalMulai());
                    psInsert.executeUpdate();
                }

                try (PreparedStatement psUpdate = conn.prepareStatement(updateKamarSql)) {
                    psUpdate.setInt(1, sewa.getIdKamar());
                    psUpdate.executeUpdate();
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
    public void checkOut(int idSewa, int idKamar) throws SQLException {
        String updateSewaSql = "UPDATE sewa SET status = 'SELESAI', tanggal_selesai = ? WHERE id_sewa = ?";
        String updateKamarSql = "UPDATE kamar SET status = 'KOSONG' WHERE id_kamar = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement psSewa = conn.prepareStatement(updateSewaSql)) {
                    psSewa.setDate(1, Date.valueOf(LocalDate.now()));
                    psSewa.setInt(2, idSewa);
                    psSewa.executeUpdate();
                }
                try (PreparedStatement psKamar = conn.prepareStatement(updateKamarSql)) {
                    psKamar.setInt(1, idKamar);
                    psKamar.executeUpdate();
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
