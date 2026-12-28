package manajemenkos.dao;

import java.util.List;
import manajemenkos.model.Keluhan;

public interface KeluhanDAO {
  boolean insert(Keluhan keluhan);
  boolean update(Keluhan keluhan);
  boolean updateStatus(int idKeluhan, String status);
  boolean delete(int idKeluhan);
  Keluhan findById(int idKeluhan);
  List<Keluhan> findAll();
  List<Keluhan> findByStatus(String status);
}
