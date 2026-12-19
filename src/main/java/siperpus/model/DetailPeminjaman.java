package siperpus.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** Satu baris koleksi pada peminjaman. Dimiliki Peminjaman (composition). */
public class DetailPeminjaman {
    private int id;
    private Koleksi koleksi;              // bertipe superclass: upcasting
    private int jumlah;
    private LocalDate tglKembali;   // null = belum dikembalikan
    private int denda;

    public DetailPeminjaman() {
    }

    public DetailPeminjaman(Koleksi koleksi, int jumlah) {
        this(0, koleksi, jumlah, null, 0);
    }

    public DetailPeminjaman(int id, Koleksi koleksi, int jumlah, LocalDate tglKembali, int denda) {
        this.id = id;
        setKoleksi(koleksi);
        setJumlah(jumlah);
        this.tglKembali = tglKembali;
        this.denda = denda;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Koleksi getKoleksi() { return koleksi; }
    public void setKoleksi(Koleksi koleksi) {
        if (koleksi == null) throw new IllegalArgumentException("Koleksi harus dipilih");
        this.koleksi = koleksi;
    }

    public int getJumlah() { return jumlah; }
    public void setJumlah(int jumlah) {
        if (jumlah <= 0) throw new IllegalArgumentException("Jumlah harus lebih dari 0");
        this.jumlah = jumlah;
    }

    public LocalDate getTglKembali() { return tglKembali; }
    public int getDenda() { return denda; }
    public boolean sudahKembali() { return tglKembali != null; }

    /**
     * Mencatat pengembalian dan menghitung denda secara polimorfis:
     * koleksi.hitungDenda() memanggil versi subclass (dynamic binding), tanpa instanceof / if jenis.
     */
    public int kembalikan(LocalDate tanggalKembali, LocalDate jatuhTempo) {
        int hariTerlambat = (int) Math.max(0, ChronoUnit.DAYS.between(jatuhTempo, tanggalKembali));
        this.denda = koleksi.hitungDenda(hariTerlambat, jumlah);
        this.tglKembali = tanggalKembali;
        return denda;
    }
}
