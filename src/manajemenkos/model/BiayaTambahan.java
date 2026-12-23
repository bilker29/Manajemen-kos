package manajemenkos.model;

/**
 * Representasi komponen biaya tambahan bulanan (listrik, laundry, air, parkir, dll).
 * Turunan dari abstract class Biaya (jenis_biaya = 'TAMBAHAN').
 */
public class BiayaTambahan extends Biaya {
    private String kategori;
    private int jumlah;

    public BiayaTambahan(String deskripsi, long nominal) {
        this("Umum", deskripsi, nominal, 1);
    }

    public BiayaTambahan(String kategori, String deskripsi, long nominalSatuan, int jumlah) {
        super(deskripsi, nominalSatuan);
        setKategori(kategori);
        setJumlah(jumlah);
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = (kategori == null || kategori.trim().isEmpty()) ? "Umum" : kategori.trim();
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah item biaya tambahan minimal 1.");
        }
        this.jumlah = jumlah;
    }

    @Override
    public long hitungNominal() {
        return getNominalDasar() * jumlah;
    }

    @Override
    public String getJenisBiaya() {
        return "TAMBAHAN";
    }
}
