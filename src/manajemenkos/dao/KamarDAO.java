package manajemenkos.dao;

import java.sql.SQLException;
import java.util.List;
import manajemenkos.model.Kamar;

public interface KamarDAO {
    List<Kamar> findAll() throws SQLException;
    List<Kamar> findByStatus(String status) throws SQLException;
    void insert(Kamar kamar) throws SQLException;
    void update(Kamar kamar) throws SQLException;
    void updateStatus(int idKamar, String status) throws SQLException;
    void delete(int idKamar) throws SQLException;
}
