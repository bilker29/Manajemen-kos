package manajemenkos.model;

/**
 * Abstract superclass untuk seluruh komponen biaya tagihan bulanan kos.
 * Merepresentasikan konsep Abstraksi, Enkapsulasi, dan Polimorfisme OOP.
 */
public abstract class Biaya {
    private String deskripsi;
    private long nominalDasar;

    protected Biaya(String deskripsi, long nominalDasar) {
        setDeskripsi(deskripsi);
        setNominalDasar(nominalDasar);
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        if (deskripsi == null || deskripsi.trim().isEmpty()) {
            throw new IllegalArgumentException("Deskripsi biaya tidak boleh kosong.");
        }
        this.deskripsi = deskripsi.trim();
    }

    public long getNominalDasar() {
        return nominalDasar;
    }

    public void setNominalDasar(long nominalDasar) {
        if (nominalDasar <= 0) {
            throw new IllegalArgumentException("Nominal biaya harus lebih dari 0.");
        }
        this.nominalDasar = nominalDasar;
    }

    /**
     * Menghitung nominal akhir komponen biaya secara polimorfik.
     */
    public abstract long hitungNominal();

    /**
     * Mengembalikan jenis biaya sesuai ENUM di tabel detail_tagihan ('SEWA' atau 'TAMBAHAN').
     */
    public abstract String getJenisBiaya();

    public String getRingkasan() {
        return "[" + getJenisBiaya() + "] " + deskripsi + " - Rp" + hitungNominal();
    }

    @Override
    public String toString() {
        return getRingkasan();
    }
}
