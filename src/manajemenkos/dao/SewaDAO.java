package manajemenkos.dao;

import java.sql.SQLException;
import java.util.List;
import manajemenkos.model.Sewa;

public interface SewaDAO {
    List<Sewa> findAllAktif() throws SQLException;
    void checkIn(Sewa sewa) throws SQLException;
    void checkOut(int idSewa, int idKamar) throws SQLException;
}
