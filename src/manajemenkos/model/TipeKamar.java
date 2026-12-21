package manajemenkos.model;

public class TipeKamar {
    private int idTipe;
    private String namaTipe;
    private long hargaBulanan;
    private String fasilitas;

    public TipeKamar() {
    }

    public TipeKamar(int idTipe, String namaTipe, long hargaBulanan, String fasilitas) {
        this.idTipe = idTipe;
        this.namaTipe = namaTipe;
        this.hargaBulanan = hargaBulanan;
        this.fasilitas = fasilitas;
    }

    public int getIdTipe() { return idTipe; }
    public void setIdTipe(int idTipe) { this.idTipe = idTipe; }

    public String getNamaTipe() { return namaTipe; }
    public void setNamaTipe(String namaTipe) { this.namaTipe = namaTipe; }

    public long getHargaBulanan() { return hargaBulanan; }
    public void setHargaBulanan(long hargaBulanan) { this.hargaBulanan = hargaBulanan; }

    public String getFasilitas() { return fasilitas; }
    public void setFasilitas(String fasilitas) { this.fasilitas = fasilitas; }

    @Override
    public String toString() {
        return namaTipe + " (Rp" + hargaBulanan + ")";
    }
}
