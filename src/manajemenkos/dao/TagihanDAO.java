package manajemenkos.dao;

import java.sql.SQLException;
import java.util.List;
import manajemenkos.model.DetailTagihan;
import manajemenkos.model.Tagihan;

public interface TagihanDAO {
  List<Tagihan> findAll() throws SQLException;
  List<Tagihan> findByPeriode(int bulan, int tahun) throws SQLException;
  List<Tagihan> findBelumLunas() throws SQLException;
  List<Tagihan> findByStatus(String status) throws SQLException;
  Tagihan findById(int idTagihan) throws SQLException;
  boolean existsBySewaPeriode(int idSewa, int bulan, int tahun)
    throws SQLException;
  long findHargaBulananBySewa(int idSewa) throws SQLException;
  int createWithDetails(Tagihan tagihan, List<DetailTagihan> details)
    throws SQLException;
  void updateStatus(int idTagihan, String status) throws SQLException;
  void recalculateTotal(int idTagihan) throws SQLException;
  void delete(int idTagihan) throws SQLException;
}
