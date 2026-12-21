package manajemenkos.dao;

import java.sql.SQLException;
import java.util.List;
import manajemenkos.model.Penghuni;

public interface PenghuniDAO {
    List<Penghuni> findAll() throws SQLException;
    List<Penghuni> findAktif() throws SQLException;
    void insert(Penghuni penghuni) throws SQLException;
    void update(Penghuni penghuni) throws SQLException;
    void delete(int idPenghuni) throws SQLException;
}
