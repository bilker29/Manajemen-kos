package manajemenkos.model;

import java.sql.Date;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Model entitas tabel tagihan yang mengimplementasikan kontrak Dendaable.
 * Seluruh nominal uang menggunakan tipe long (selaras dengan BIGINT di MySQL).
 */
public class Tagihan implements Dendaable {
    private int idTagihan;
    private int idSewa;
    private String nomorKamar;
    private String namaPenghuni;
    private int bulan;
    private int tahun;
    private Date tanggalJatuhTempo;
    private long totalTagihan;
    private String status;
    private final List<Biaya> daftarBiaya = new ArrayList<>();

    public Tagihan() {
    }

    public Tagihan(int idTagihan, int idSewa, int bulan, int tahun,
                   Date tanggalJatuhTempo, long totalTagihan, String status) {
        this.idTagihan = idTagihan;
        this.idSewa = idSewa;
        this.bulan = bulan;
        this.tahun = tahun;
        this.tanggalJatuhTempo = tanggalJatuhTempo;
        this.totalTagihan = totalTagihan;
        this.status = status;
    }

    public int getIdTagihan() { return idTagihan; }
    public void setIdTagihan(int idTagihan) { this.idTagihan = idTagihan; }

    public int getIdSewa() { return idSewa; }
    public void setIdSewa(int idSewa) { this.idSewa = idSewa; }

    public String getNomorKamar() { return nomorKamar; }
    public void setNomorKamar(String nomorKamar) { this.nomorKamar = nomorKamar; }

    public String getNamaPenghuni() { return namaPenghuni; }
    public void setNamaPenghuni(String namaPenghuni) { this.namaPenghuni = namaPenghuni; }

    public int getBulan() { return bulan; }
    public void setBulan(int bulan) { this.bulan = bulan; }

    public int getTahun() { return tahun; }
    public void setTahun(int tahun) { this.tahun = tahun; }

    public Date getTanggalJatuhTempo() { return tanggalJatuhTempo; }
    public void setTanggalJatuhTempo(Date tanggalJatuhTempo) { this.tanggalJatuhTempo = tanggalJatuhTempo; }

    public long getTotalTagihan() { return totalTagihan; }
    public void setTotalTagihan(long totalTagihan) { this.totalTagihan = totalTagihan; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public List<Biaya> getDaftarBiaya() {
        return Collections.unmodifiableList(daftarBiaya);
    }

    public void tambahBiaya(Biaya biaya) {
        if (biaya == null) {
            throw new IllegalArgumentException("Objek biaya tidak boleh null.");
        }
        daftarBiaya.add(biaya);
        this.totalTagihan = hitungTotalDariBiaya();
    }

    public void clearDaftarBiaya() {
        daftarBiaya.clear();
        this.totalTagihan = 0L;
    }

    /**
     * Menghitung total tagihan secara polimorfik dari seluruh komponen Biaya.
     */
    public long hitungTotalDariBiaya() {
        long total = 0L;
        for (Biaya biaya : daftarBiaya) {
            total += biaya.hitungNominal();
        }
        return total;
    }

    @Override
    public long hitungHariTerlambat(LocalDate tanggalBayar) {
        if (tanggalJatuhTempo == null || tanggalBayar == null) {
            return 0L;
        }
        LocalDate jatuhTempo = tanggalJatuhTempo.toLocalDate();
        if (!tanggalBayar.isAfter(jatuhTempo)) {
            return 0L;
        }
        return ChronoUnit.DAYS.between(jatuhTempo, tanggalBayar);
    }

    @Override
    public boolean isTerlambat(LocalDate tanggalBayar) {
        return hitungHariTerlambat(tanggalBayar) > 0;
    }

    @Override
    public long hitungDenda(LocalDate tanggalBayar) {
        return hitungHariTerlambat(tanggalBayar) * TARIF_DENDA_PER_HARI;
    }

    @Override
    public String toString() {
        String infoKamar = (nomorKamar != null ? nomorKamar : "Sewa#" + idSewa);
        String infoPenghuni = (namaPenghuni != null ? " - " + namaPenghuni : "");
        return "#" + idTagihan + " | " + infoKamar + infoPenghuni
            + " (" + String.format("%02d", bulan) + "/" + tahun + ") - " + status;
    }
}
