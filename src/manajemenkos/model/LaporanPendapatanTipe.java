package manajemenkos.model;

public class LaporanPendapatanTipe {

  private final String namaTipe;
  private final int jumlahTagihan;
  private final long totalPendapatan;

  public LaporanPendapatanTipe(
    String namaTipe,
    int jumlahTagihan,
    long totalPendapatan
  ) {
    this.namaTipe = namaTipe;
    this.jumlahTagihan = jumlahTagihan;
    this.totalPendapatan = totalPendapatan;
  }

  public String getNamaTipe() {
    return namaTipe;
  }

  public int getJumlahTagihan() {
    return jumlahTagihan;
  }

  public long getTotalPendapatan() {
    return totalPendapatan;
  }
}
