package manajemenkos.dao;

import java.sql.SQLException;
import manajemenkos.model.Pengguna;

public interface PenggunaDAO {
    Pengguna login(String username, String plainPassword) throws SQLException;
}
