package manajemenkos.dao;

import java.sql.SQLException;
import java.util.List;
import manajemenkos.model.DetailTagihan;

public interface DetailTagihanDAO {
    List<DetailTagihan> findByTagihan(int idTagihan) throws SQLException;
    void insert(DetailTagihan detail) throws SQLException;
    void delete(int idDetail, int idTagihan) throws SQLException;
}
