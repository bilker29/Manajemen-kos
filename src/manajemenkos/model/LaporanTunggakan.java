package manajemenkos.model;

import java.sql.Date;

public class LaporanTunggakan {

  private final String nomorKamar;
  private final String namaPenghuni;
  private final int bulan;
  private final int tahun;
  private final Date tanggalJatuhTempo;
  private final long totalTagihan;
  private final String status;

  public LaporanTunggakan(
    String nomorKamar,
    String namaPenghuni,
    int bulan,
    int tahun,
    Date tanggalJatuhTempo,
    long totalTagihan,
    String status
  ) {
    this.nomorKamar = nomorKamar;
    this.namaPenghuni = namaPenghuni;
    this.bulan = bulan;
    this.tahun = tahun;
    this.tanggalJatuhTempo = tanggalJatuhTempo;
    this.totalTagihan = totalTagihan;
    this.status = status;
  }

  public String getNomorKamar() {
    return nomorKamar;
  }

  public String getNamaPenghuni() {
    return namaPenghuni;
  }

  public int getBulan() {
    return bulan;
  }

  public int getTahun() {
    return tahun;
  }

  public Date getTanggalJatuhTempo() {
    return tanggalJatuhTempo;
  }

  public long getTotalTagihan() {
    return totalTagihan;
  }

  public String getStatus() {
    return status;
  }
}
