package manajemenkos.model;

public class Penghuni {
    private int idPenghuni;
    private String nik;
    private String namaLengkap;
    private String noHp;
    private String alamatAsal;
    private boolean aktif;

    public Penghuni() {
    }

    public Penghuni(int idPenghuni, String nik, String namaLengkap, String noHp, String alamatAsal, boolean aktif) {
        this.idPenghuni = idPenghuni;
        this.nik = nik;
        this.namaLengkap = namaLengkap;
        this.noHp = noHp;
        this.alamatAsal = alamatAsal;
        this.aktif = aktif;
    }

    public int getIdPenghuni() { return idPenghuni; }
    public void setIdPenghuni(int idPenghuni) { this.idPenghuni = idPenghuni; }

    public String getNik() { return nik; }
    public void setNik(String nik) { this.nik = nik; }

    public String getNamaLengkap() { return namaLengkap; }
    public void setNamaLengkap(String namaLengkap) { this.namaLengkap = namaLengkap; }

    public String getNoHp() { return noHp; }
    public void setNoHp(String noHp) { this.noHp = noHp; }

    public String getAlamatAsal() { return alamatAsal; }
    public void setAlamatAsal(String alamatAsal) { this.alamatAsal = alamatAsal; }

    public boolean isAktif() { return aktif; }
    public void setAktif(boolean aktif) { this.aktif = aktif; }

    @Override
    public String toString() {
        return namaLengkap + " (" + nik + ")";
    }
}
