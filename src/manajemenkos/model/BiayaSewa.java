package manajemenkos.model;

/**
 * Representasi komponen biaya sewa kamar bulanan.
 * Turunan dari abstract class Biaya (jenis_biaya = 'SEWA').
 */
public class BiayaSewa extends Biaya {
    private int jumlahBulan;

    public BiayaSewa(String deskripsi, long hargaBulanan) {
        this(deskripsi, hargaBulanan, 1);
    }

    public BiayaSewa(String deskripsi, long hargaBulanan, int jumlahBulan) {
        super(deskripsi, hargaBulanan);
        setJumlahBulan(jumlahBulan);
    }

    public int getJumlahBulan() {
        return jumlahBulan;
    }

    public void setJumlahBulan(int jumlahBulan) {
        if (jumlahBulan <= 0) {
            throw new IllegalArgumentException("Jumlah bulan sewa minimal 1.");
        }
        this.jumlahBulan = jumlahBulan;
    }

    @Override
    public long hitungNominal() {
        return getNominalDasar() * jumlahBulan;
    }

    @Override
    public String getJenisBiaya() {
        return "SEWA";
    }
}
