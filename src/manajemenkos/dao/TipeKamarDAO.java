package manajemenkos.dao;

import java.sql.SQLException;
import java.util.List;
import manajemenkos.model.TipeKamar;

public interface TipeKamarDAO {
    List<TipeKamar> findAll() throws SQLException;
    void insert(TipeKamar tipe) throws SQLException;
    void update(TipeKamar tipe) throws SQLException;
    void delete(int idTipe) throws SQLException;
}
