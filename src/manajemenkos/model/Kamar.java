package manajemenkos.model;

public class Kamar {
    private int idKamar;
    private String nomorKamar;
    private int idTipe;
    private String namaTipe;
    private int lantai;
    private String status;

    public Kamar() {
    }

    public Kamar(int idKamar, String nomorKamar, int idTipe, int lantai, String status) {
        this.idKamar = idKamar;
        this.nomorKamar = nomorKamar;
        this.idTipe = idTipe;
        this.lantai = lantai;
        this.status = status;
    }

    public int getIdKamar() { return idKamar; }
    public void setIdKamar(int idKamar) { this.idKamar = idKamar; }

    public String getNomorKamar() { return nomorKamar; }
    public void setNomorKamar(String nomorKamar) { this.nomorKamar = nomorKamar; }

    public int getIdTipe() { return idTipe; }
    public void setIdTipe(int idTipe) { this.idTipe = idTipe; }

    public String getNamaTipe() { return namaTipe; }
    public void setNamaTipe(String namaTipe) { this.namaTipe = namaTipe; }

    public int getLantai() { return lantai; }
    public void setLantai(int lantai) { this.lantai = lantai; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return nomorKamar + " - " + status;
    }
}
