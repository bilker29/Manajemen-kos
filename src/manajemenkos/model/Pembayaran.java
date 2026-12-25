package manajemenkos.model;

import java.sql.Date;

/**
 * Model entitas tabel pembayaran.
 * Seluruh kolom nominal uang menggunakan tipe long (selaras dengan BIGINT di MySQL)
 * dan tanggal menggunakan java.sql.Date (seragam dengan Sewa.java dan Tagihan.java).
 */
public class Pembayaran {
    private int idPembayaran;
    private int idTagihan;
    private Date tanggalBayar;
    private long jumlahBayar;
    private long denda;
    private String keterangan;

    // Field tampilan opsional hasil JOIN (mengikuti pola Sewa.java dan Tagihan.java)
    private String nomorKamar;
    private String namaPenghuni;
    private int bulanTagihan;
    private int tahunTagihan;

    public Pembayaran() {
    }

    public Pembayaran(int idTagihan, Date tanggalBayar, long jumlahBayar, long denda, String keterangan) {
        this(0, idTagihan, tanggalBayar, jumlahBayar, denda, keterangan);
    }

    public Pembayaran(int idPembayaran, int idTagihan, Date tanggalBayar,
                      long jumlahBayar, long denda, String keterangan) {
        setIdPembayaran(idPembayaran);
        setIdTagihan(idTagihan);
        setTanggalBayar(tanggalBayar);
        setJumlahBayar(jumlahBayar);
        setDenda(denda);
        setKeterangan(keterangan);
    }

    public int getIdPembayaran() { return idPembayaran; }
    public void setIdPembayaran(int idPembayaran) {
        if (idPembayaran < 0) {
            throw new IllegalArgumentException("ID pembayaran tidak boleh negatif.");
        }
        this.idPembayaran = idPembayaran;
    }

    public int getIdTagihan() { return idTagihan; }
    public void setIdTagihan(int idTagihan) {
        if (idTagihan <= 0) {
            throw new IllegalArgumentException("ID tagihan harus lebih dari 0.");
        }
        this.idTagihan = idTagihan;
    }

    public Date getTanggalBayar() { return tanggalBayar; }
    public void setTanggalBayar(Date tanggalBayar) {
        if (tanggalBayar == null) {
            throw new IllegalArgumentException("Tanggal bayar tidak boleh null.");
        }
        this.tanggalBayar = tanggalBayar;
    }

    public long getJumlahBayar() { return jumlahBayar; }
    public void setJumlahBayar(long jumlahBayar) {
        if (jumlahBayar <= 0) {
            throw new IllegalArgumentException("Nominal pembayaran harus lebih dari Rp 0.");
        }
        this.jumlahBayar = jumlahBayar;
    }

    public long getDenda() { return denda; }
    public void setDenda(long denda) {
        if (denda < 0) {
            throw new IllegalArgumentException("Denda tidak boleh negatif.");
        }
        this.denda = denda;
    }

    public String getKeterangan() { return keterangan; }
    public void setKeterangan(String keterangan) {
        if (keterangan == null) {
            this.keterangan = null;
        } else {
            String trimmed = keterangan.trim();
            this.keterangan = trimmed.isEmpty() ? null : trimmed;
        }
    }

    public String getNomorKamar() { return nomorKamar; }
    public void setNomorKamar(String nomorKamar) { this.nomorKamar = nomorKamar; }

    public String getNamaPenghuni() { return namaPenghuni; }
    public void setNamaPenghuni(String namaPenghuni) { this.namaPenghuni = namaPenghuni; }

    public int getBulanTagihan() { return bulanTagihan; }
    public void setBulanTagihan(int bulanTagihan) { this.bulanTagihan = bulanTagihan; }

    public int getTahunTagihan() { return tahunTagihan; }
    public void setTahunTagihan(int tahunTagihan) { this.tahunTagihan = tahunTagihan; }
}
