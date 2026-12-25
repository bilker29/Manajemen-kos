package manajemenkos.dao;

import java.sql.SQLException;
import java.util.List;
import manajemenkos.model.LaporanPendapatanTipe;
import manajemenkos.model.LaporanTunggakan;

public interface LaporanDAO {
  List<LaporanTunggakan> getTunggakanPerBulan(int bulan, int tahun)
    throws SQLException;

  List<LaporanPendapatanTipe> getPendapatanPerTipeKamar(int bulan, int tahun)
    throws SQLException;
}
