package manajemenkos.model;

/**
 * Model entitas tabel detail_tagihan.
 * Menyimpan rincian komponen biaya ('SEWA' atau 'TAMBAHAN') per tagihan.
 */
public class DetailTagihan {
    private int idDetail;
    private int idTagihan;
    private String jenisBiaya;
    private String deskripsi;
    private long nominal;

    public DetailTagihan() {
    }

    public DetailTagihan(int idDetail, int idTagihan, String jenisBiaya, String deskripsi, long nominal) {
        this.idDetail = idDetail;
        this.idTagihan = idTagihan;
        this.jenisBiaya = jenisBiaya;
        this.deskripsi = deskripsi;
        this.nominal = nominal;
    }

    /**
     * Mengonversi objek hierarki OOP Biaya (BiayaSewa / BiayaTambahan) ke entitas DetailTagihan.
     */
    public static DetailTagihan fromBiaya(int idTagihan, Biaya biaya) {
        if (biaya == null) {
            throw new IllegalArgumentException("Objek biaya tidak boleh null.");
        }
        return new DetailTagihan(0, idTagihan, biaya.getJenisBiaya(), biaya.getDeskripsi(), biaya.hitungNominal());
    }

    public int getIdDetail() { return idDetail; }
    public void setIdDetail(int idDetail) { this.idDetail = idDetail; }

    public int getIdTagihan() { return idTagihan; }
    public void setIdTagihan(int idTagihan) { this.idTagihan = idTagihan; }

    public String getJenisBiaya() { return jenisBiaya; }
    public void setJenisBiaya(String jenisBiaya) { this.jenisBiaya = jenisBiaya; }

    public String getDeskripsi() { return deskripsi; }
    public void setDeskripsi(String deskripsi) { this.deskripsi = deskripsi; }

    public long getNominal() { return nominal; }
    public void setNominal(long nominal) { this.nominal = nominal; }
}
