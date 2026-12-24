package manajemenkos.model;

import java.time.LocalDate;

/**
 * Interface kontrak untuk entitas yang dapat dikenakan denda keterlambatan pembayaran.
 */
public interface Dendaable {
    long TARIF_DENDA_PER_HARI = 10_000L;

    /**
     * Menghitung jumlah hari keterlambatan dibandingkan tanggal jatuh tempo.
     */
    long hitungHariTerlambat(LocalDate tanggalBayar);

    /**
     * Mengecek apakah pembayaran melewati tanggal jatuh tempo.
     */
    boolean isTerlambat(LocalDate tanggalBayar);

    /**
     * Menghitung total denda keterlambatan (dalam rupiah, BIGINT/long).
     */
    long hitungDenda(LocalDate tanggalBayar);
}
