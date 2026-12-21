package manajemenkos.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import manajemenkos.dao.PenggunaDAO;
import manajemenkos.model.Pengguna;
import manajemenkos.util.DBConnection;
import manajemenkos.util.PasswordUtil;

public class PenggunaDAOImpl implements PenggunaDAO {

    @Override
    public Pengguna login(String username, String plainPassword) throws SQLException {
        String sql = "SELECT id_pengguna, username, password_hash, nama_lengkap, peran, aktif "
                   + "FROM pengguna WHERE username = ? AND aktif = 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password_hash");
                    if (PasswordUtil.verify(plainPassword, storedHash)) {
                        return new Pengguna(
                            rs.getInt("id_pengguna"),
                            rs.getString("username"),
                            storedHash,
                            rs.getString("nama_lengkap"),
                            rs.getString("peran"),
                            rs.getBoolean("aktif")
                        );
                    }
                }
            }
        }
        return null;
    }
}
