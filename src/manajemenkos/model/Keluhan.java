package manajemenkos.model;

import java.sql.Date;

/**
 * Model entitas tabel keluhan untuk mencatat kerusakan kamar dan tindak lanjut perbaikan.
 */
public class Keluhan {

  private int idKeluhan;
  private int idKamar;
  private int idPelapor; // mengacu ke pengguna (Pengelola/Admin) atau penghuni sesuai skema
  private String deskripsi;
  private Date tanggalLapor;
  private String status; // Contoh: "Baru", "Diproses", "Selesai"

  // Field tampilan opsional hasil JOIN
  private String nomorKamar;
  private String namaPelapor;

  public Keluhan() {}

  public Keluhan(
    int idKamar,
    int idPelapor,
    String deskripsi,
    Date tanggalLapor,
    String status
  ) {
    this(0, idKamar, idPelapor, deskripsi, tanggalLapor, status);
  }

  public Keluhan(
    int idKeluhan,
    int idKamar,
    int idPelapor,
    String deskripsi,
    Date tanggalLapor,
    String status
  ) {
    setIdKeluhan(idKeluhan);
    setIdKamar(idKamar);
    setIdPelapor(idPelapor);
    setDeskripsi(deskripsi);
    setTanggalLapor(tanggalLapor);
    setStatus(status);
  }

  public int getIdKeluhan() {
    return idKeluhan;
  }

  public void setIdKeluhan(int idKeluhan) {
    if (idKeluhan < 0) {
      throw new IllegalArgumentException("ID keluhan tidak boleh negatif.");
    }
    this.idKeluhan = idKeluhan;
  }

  public int getIdKamar() {
    return idKamar;
  }

  public void setIdKamar(int idKamar) {
    if (idKamar <= 0) {
      throw new IllegalArgumentException("ID kamar harus lebih dari 0.");
    }
    this.idKamar = idKamar;
  }

  public int getIdPelapor() {
    return idPelapor;
  }

  public void setIdPelapor(int idPelapor) {
    if (idPelapor < 0) {
      throw new IllegalArgumentException("ID pelapor tidak boleh negatif.");
    }
    this.idPelapor = idPelapor;
  }

  public String getDeskripsi() {
    return deskripsi;
  }

  public void setDeskripsi(String deskripsi) {
    if (deskripsi == null || deskripsi.trim().isEmpty()) {
      throw new IllegalArgumentException(
        "Deskripsi keluhan tidak boleh kosong."
      );
    }
    this.deskripsi = deskripsi.trim();
  }

  public Date getTanggalLapor() {
    return tanggalLapor;
  }

  public void setTanggalLapor(Date tanggalLapor) {
    if (tanggalLapor == null) {
      throw new IllegalArgumentException("Tanggal lapor tidak boleh null.");
    }
    this.tanggalLapor = tanggalLapor;
  }

  public String getStatus() {
    return status;
  }

  public void setStatus(String status) {
    if (status == null || status.trim().isEmpty()) {
      throw new IllegalArgumentException("Status keluhan tidak boleh kosong.");
    }
    this.status = status.trim();
  }

  public String getNomorKamar() {
    return nomorKamar;
  }

  public void setNomorKamar(String nomorKamar) {
    this.nomorKamar = nomorKamar;
  }

  public String getNamaPelapor() {
    return namaPelapor;
  }

  public void setNamaPelapor(String namaPelapor) {
    this.namaPelapor = namaPelapor;
  }
}
