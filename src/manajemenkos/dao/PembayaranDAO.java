package manajemenkos.dao;

import java.sql.SQLException;
import java.util.List;
import manajemenkos.model.Pembayaran;

public interface PembayaranDAO {
    List<Pembayaran> findAll() throws SQLException;
    List<Pembayaran> findByTagihan(int idTagihan) throws SQLException;
    long getTotalDibayarByTagihan(int idTagihan) throws SQLException;
    long getTotalDendaDibayarByTagihan(int idTagihan) throws SQLException;
    void simpanPembayaranDanUpdateStatus(Pembayaran p, String statusBaru) throws SQLException;
}
