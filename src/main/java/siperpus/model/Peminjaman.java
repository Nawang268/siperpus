package siperpus.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Header transaksi peminjaman.
 * - Aggregation ke Anggota dan Petugas (objek tetap hidup tanpa Peminjaman).
 * - Composition dengan DetailPeminjaman (detail tidak berarti tanpa header).
 */
public class Peminjaman {
    public enum Status { DIPINJAM, KEMBALI }

    private String no;
    private LocalDate tanggal;
    private LocalDate jatuhTempo;
    private Anggota anggota;
    private Petugas petugas;
    private Status status = Status.DIPINJAM;
    private final List<DetailPeminjaman> details = new ArrayList<>();

    /** Transaksi baru: jatuh tempo dihitung dari lama pinjam anggota (polimorfis). */
    public Peminjaman(String no, LocalDate tanggal, Anggota anggota, Petugas petugas) {
        this(no, tanggal, tanggal.plusDays(anggota.getLamaPinjam()), anggota, petugas, Status.DIPINJAM);
    }

    /** Dipakai DAO saat memuat data dari database. */
    public Peminjaman(String no, LocalDate tanggal, LocalDate jatuhTempo,
                      Anggota anggota, Petugas petugas, Status status) {
        this.no = no;
        this.tanggal = tanggal;
        this.jatuhTempo = jatuhTempo;
        this.anggota = anggota;
        this.petugas = petugas;
        this.status = status;
    }

    public String getNo() { return no; }
    public LocalDate getTanggal() { return tanggal; }
    public LocalDate getJatuhTempo() { return jatuhTempo; }
    public Anggota getAnggota() { return anggota; }
    public Petugas getPetugas() { return petugas; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public List<DetailPeminjaman> getDetails() {
        return Collections.unmodifiableList(details);
    }

    public void tambahDetail(DetailPeminjaman detail) {
        details.add(detail);
    }

    /** Total unit koleksi pada transaksi ini. */
    public int getTotalUnit() {
        int total = 0;
        for (DetailPeminjaman d : details) {
            total += d.getJumlah();
        }
        return total;
    }

    /** Total denda seluruh detail. */
    public int getTotalDenda() {
        int total = 0;
        for (DetailPeminjaman d : details) {
            total += d.getDenda();
        }
        return total;
    }
}
