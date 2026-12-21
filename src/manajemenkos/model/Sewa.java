package manajemenkos.model;

import java.sql.Date;

public class Sewa {
    private int idSewa;
    private int idKamar;
    private String nomorKamar;
    private int idPenghuni;
    private String namaPenghuni;
    private Date tanggalMulai;
    private Date tanggalSelesai;
    private String status;

    public Sewa() {
    }

    public Sewa(int idSewa, int idKamar, int idPenghuni, Date tanggalMulai, Date tanggalSelesai, String status) {
        this.idSewa = idSewa;
        this.idKamar = idKamar;
        this.idPenghuni = idPenghuni;
        this.tanggalMulai = tanggalMulai;
        this.tanggalSelesai = tanggalSelesai;
        this.status = status;
    }

    public int getIdSewa() { return idSewa; }
    public void setIdSewa(int idSewa) { this.idSewa = idSewa; }

    public int getIdKamar() { return idKamar; }
    public void setIdKamar(int idKamar) { this.idKamar = idKamar; }

    public String getNomorKamar() { return nomorKamar; }
    public void setNomorKamar(String nomorKamar) { this.nomorKamar = nomorKamar; }

    public int getIdPenghuni() { return idPenghuni; }
    public void setIdPenghuni(int idPenghuni) { this.idPenghuni = idPenghuni; }

    public String getNamaPenghuni() { return namaPenghuni; }
    public void setNamaPenghuni(String namaPenghuni) { this.namaPenghuni = namaPenghuni; }

    public Date getTanggalMulai() { return tanggalMulai; }
    public void setTanggalMulai(Date tanggalMulai) { this.tanggalMulai = tanggalMulai; }

    public Date getTanggalSelesai() { return tanggalSelesai; }
    public void setTanggalSelesai(Date tanggalSelesai) { this.tanggalSelesai = tanggalSelesai; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
