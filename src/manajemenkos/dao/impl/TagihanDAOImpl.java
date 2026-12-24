package manajemenkos.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import manajemenkos.dao.TagihanDAO;
import manajemenkos.model.DetailTagihan;
import manajemenkos.model.Tagihan;
import manajemenkos.util.DBConnection;

public class TagihanDAOImpl implements TagihanDAO {

    private static final String BASE_SELECT =
        "SELECT t.id_tagihan, t.id_sewa, k.nomor_kamar, p.nama_lengkap, "
        + "t.bulan, t.tahun, t.tanggal_jatuh_tempo, t.total_tagihan, t.status "
        + "FROM tagihan t "
        + "JOIN sewa s ON t.id_sewa = s.id_sewa "
        + "JOIN kamar k ON s.id_kamar = k.id_kamar "
        + "JOIN penghuni p ON s.id_penghuni = p.id_penghuni ";

    private Tagihan mapRow(ResultSet rs) throws SQLException {
        Tagihan t = new Tagihan(
            rs.getInt("id_tagihan"),
            rs.getInt("id_sewa"),
            rs.getInt("bulan"),
            rs.getInt("tahun"),
            rs.getDate("tanggal_jatuh_tempo"),
            rs.getLong("total_tagihan"),
            rs.getString("status")
        );
        t.setNomorKamar(rs.getString("nomor_kamar"));
        t.setNamaPenghuni(rs.getString("nama_lengkap"));
        return t;
    }

    @Override
    public List<Tagihan> findAll() throws SQLException {
        List<Tagihan> list = new ArrayList<>();
        String sql = BASE_SELECT + "ORDER BY t.tahun DESC, t.bulan DESC, t.id_tagihan DESC";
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
    public List<Tagihan> findByPeriode(int bulan, int tahun) throws SQLException {
        List<Tagihan> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE t.bulan = ? AND t.tahun = ? ORDER BY k.nomor_kamar ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bulan);
            ps.setInt(2, tahun);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    @Override
    public List<Tagihan> findBelumLunas() throws SQLException {
        List<Tagihan> list = new ArrayList<>();
        String sql = BASE_SELECT
            + "WHERE t.status IN ('BELUM_LUNAS', 'CICIL') "
            + "ORDER BY t.tanggal_jatuh_tempo ASC, t.id_tagihan ASC";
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
    public Tagihan findById(int idTagihan) throws SQLException {
        String sql = BASE_SELECT + "WHERE t.id_tagihan = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTagihan);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    @Override
    public boolean existsBySewaPeriode(int idSewa, int bulan, int tahun) throws SQLException {
        String sql = "SELECT 1 FROM tagihan WHERE id_sewa = ? AND bulan = ? AND tahun = ? LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idSewa);
            ps.setInt(2, bulan);
            ps.setInt(3, tahun);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    @Override
    public long findHargaBulananBySewa(int idSewa) throws SQLException {
        String sql = "SELECT tk.harga_bulanan "
            + "FROM sewa s "
            + "JOIN kamar k ON s.id_kamar = k.id_kamar "
            + "JOIN tipe_kamar tk ON k.id_tipe = tk.id_tipe "
            + "WHERE s.id_sewa = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idSewa);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Data harga kamar untuk sewa #" + idSewa + " tidak ditemukan.");
                }
                return rs.getLong("harga_bulanan");
            }
        }
    }

    @Override
    public int createWithDetails(Tagihan tagihan, List<DetailTagihan> details) throws SQLException {
        if (details == null || details.isEmpty()) {
            throw new SQLException("Tagihan minimal harus memiliki 1 rincian biaya.");
        }

        String cekDupSql = "SELECT 1 FROM tagihan WHERE id_sewa = ? AND bulan = ? AND tahun = ? LIMIT 1 FOR UPDATE";
        String insertTagihanSql = "INSERT INTO tagihan "
            + "(id_sewa, bulan, tahun, tanggal_jatuh_tempo, total_tagihan, status) "
            + "VALUES (?, ?, ?, ?, ?, 'BELUM_LUNAS')";
        String insertDetailSql = "INSERT INTO detail_tagihan "
            + "(id_tagihan, jenis_biaya, deskripsi, nominal) "
            + "VALUES (?, ?, ?, ?)";

        long total = 0L;
        for (DetailTagihan d : details) {
            if (d.getNominal() <= 0) {
                throw new SQLException("Nominal biaya harus lebih dari 0.");
            }
            total += d.getNominal();
        }

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement psCek = conn.prepareStatement(cekDupSql)) {
                    psCek.setInt(1, tagihan.getIdSewa());
                    psCek.setInt(2, tagihan.getBulan());
                    psCek.setInt(3, tagihan.getTahun());
                    try (ResultSet rs = psCek.executeQuery()) {
                        if (rs.next()) {
                            throw new SQLException(
                                "Tagihan untuk sewa #" + tagihan.getIdSewa()
                                + " periode " + String.format("%02d", tagihan.getBulan())
                                + "/" + tagihan.getTahun() + " sudah ada."
                            );
                        }
                    }
                }

                int generatedId;
                try (PreparedStatement psTagihan = conn.prepareStatement(
                        insertTagihanSql, Statement.RETURN_GENERATED_KEYS)) {
                    psTagihan.setInt(1, tagihan.getIdSewa());
                    psTagihan.setInt(2, tagihan.getBulan());
                    psTagihan.setInt(3, tagihan.getTahun());
                    psTagihan.setDate(4, tagihan.getTanggalJatuhTempo());
                    psTagihan.setLong(5, total);
                    psTagihan.executeUpdate();

                    try (ResultSet keys = psTagihan.getGeneratedKeys()) {
                        if (!keys.next()) {
                            throw new SQLException("Gagal mendapatkan ID tagihan baru.");
                        }
                        generatedId = keys.getInt(1);
                    }
                }

                try (PreparedStatement psDetail = conn.prepareStatement(insertDetailSql)) {
                    for (DetailTagihan d : details) {
                        psDetail.setInt(1, generatedId);
                        psDetail.setString(2, d.getJenisBiaya());
                        psDetail.setString(3, d.getDeskripsi());
                        psDetail.setLong(4, d.getNominal());
                        psDetail.addBatch();
                    }
                    psDetail.executeBatch();
                }

                conn.commit();
                tagihan.setIdTagihan(generatedId);
                tagihan.setTotalTagihan(total);
                tagihan.setStatus("BELUM_LUNAS");
                return generatedId;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    @Override
    public void updateStatus(int idTagihan, String status) throws SQLException {
        String sql = "UPDATE tagihan SET status = ? WHERE id_tagihan = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, idTagihan);
            ps.executeUpdate();
        }
    }

    @Override
    public void recalculateTotal(int idTagihan) throws SQLException {
        String sql = "UPDATE tagihan "
            + "SET total_tagihan = COALESCE((SELECT SUM(nominal) FROM detail_tagihan WHERE id_tagihan = ?), 0) "
            + "WHERE id_tagihan = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idTagihan);
            ps.setInt(2, idTagihan);
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(int idTagihan) throws SQLException {
        String cekBayarSql = "SELECT 1 FROM pembayaran WHERE id_tagihan = ? LIMIT 1";
        String delDetailSql = "DELETE FROM detail_tagihan WHERE id_tagihan = ?";
        String delTagihanSql = "DELETE FROM tagihan WHERE id_tagihan = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement psCek = conn.prepareStatement(cekBayarSql)) {
                    psCek.setInt(1, idTagihan);
                    try (ResultSet rs = psCek.executeQuery()) {
                        if (rs.next()) {
                            throw new SQLException("Tagihan tidak dapat dihapus karena sudah memiliki pembayaran.");
                        }
                    }
                }
                try (PreparedStatement psDetail = conn.prepareStatement(delDetailSql)) {
                    psDetail.setInt(1, idTagihan);
                    psDetail.executeUpdate();
                }
                try (PreparedStatement psTagihan = conn.prepareStatement(delTagihanSql)) {
                    psTagihan.setInt(1, idTagihan);
                    psTagihan.executeUpdate();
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
