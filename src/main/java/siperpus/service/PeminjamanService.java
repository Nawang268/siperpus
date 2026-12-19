package siperpus.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import siperpus.dao.KoleksiDao;
import siperpus.dao.PeminjamanDao;
import siperpus.model.Anggota;
import siperpus.model.DetailPeminjaman;
import siperpus.model.Peminjaman;
import siperpus.model.Petugas;
import siperpus.util.Koneksi;

/**
 * Aturan bisnis peminjaman dan pengembalian (D4).
 * Setiap operasi berjalan dalam satu transaksi JDBC: commit bila semua berhasil, rollback bila gagal.
 */
public class PeminjamanService {
    private final PeminjamanDao peminjamanDao = new PeminjamanDao();
    private final KoleksiDao koleksiDao = new KoleksiDao();

    /** Pekerjaan yang dijalankan di dalam transaksi. */
    @FunctionalInterface
    private interface Kerja<T> {
        T jalankan(Connection c) throws SQLException;
    }

    /** Membuka transaksi, menjalankan kerja, lalu commit/rollback. Dipakai ulang oleh pinjam dan kembalikan. */
    private <T> T dalamTransaksi(Kerja<T> kerja) throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
            c.setAutoCommit(false);
            try {
                T hasil = kerja.jalankan(c);
                c.commit();
                return hasil;
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }

    /**
     * Membuat peminjaman baru.
     * Ditolak (IllegalArgumentException) bila total unit melebihi batas pinjam anggota
     * (termasuk unit yang masih dipinjam) atau stok koleksi tidak cukup.
     */
    public Peminjaman pinjam(Anggota anggota, Petugas petugas, LocalDate tanggal,
                             List<DetailPeminjaman> items) throws SQLException {
        if (anggota == null) throw new IllegalArgumentException("Anggota harus dipilih");
        if (petugas == null) throw new IllegalArgumentException("Petugas belum login");
        if (tanggal == null) throw new IllegalArgumentException("Tanggal peminjaman harus diisi");
        if (items == null || items.isEmpty()) throw new IllegalArgumentException("Pilih minimal satu koleksi");

        return dalamTransaksi(c -> {
            int unitBaru = 0;
            for (DetailPeminjaman d : items) {
                unitBaru += d.getJumlah();
            }
            int unitAktif = peminjamanDao.jumlahUnitAktif(c, anggota.getId());
            if (unitAktif + unitBaru > anggota.getBatasPinjam()) {
                throw new IllegalArgumentException("Melebihi batas pinjam " + anggota.getJenis().toLowerCase()
                        + ": maksimal " + anggota.getBatasPinjam() + " koleksi (sedang dipinjam " + unitAktif
                        + ", diminta " + unitBaru + ").");
            }

            Peminjaman p = new Peminjaman(buatNomor(c, tanggal), tanggal, anggota, petugas);
            peminjamanDao.insertHeader(c, p);
            for (DetailPeminjaman d : items) {
                p.tambahDetail(d);
                peminjamanDao.insertDetail(c, p.getNo(), d);
                if (!koleksiDao.kurangiStok(c, d.getKoleksi().getKode(), d.getJumlah())) {
                    throw new IllegalArgumentException("Stok koleksi \"" + d.getKoleksi().getJudul() + "\" tidak cukup");
                }
            }
            return p;
        });
    }

    /** Mengembalikan semua koleksi pada satu transaksi, menghitung denda, dan menambah stok. */
    public Peminjaman kembalikan(String no, LocalDate tanggalKembali) throws SQLException {
        if (no == null || no.isBlank()) throw new IllegalArgumentException("Pilih transaksi yang akan dikembalikan");
        if (tanggalKembali == null) throw new IllegalArgumentException("Tanggal kembali harus diisi");

        return dalamTransaksi(c -> {
            Peminjaman p = peminjamanDao.cariByNo(c, no);
            if (p == null) throw new IllegalArgumentException("Transaksi " + no + " tidak ditemukan");
            if (p.getStatus() == Peminjaman.Status.KEMBALI) {
                throw new IllegalArgumentException("Transaksi " + no + " sudah dikembalikan");
            }
            if (tanggalKembali.isBefore(p.getTanggal())) {
                throw new IllegalArgumentException("Tanggal kembali tidak boleh sebelum tanggal pinjam");
            }
            for (DetailPeminjaman d : p.getDetails()) {
                if (!d.sudahKembali()) {
                    d.kembalikan(tanggalKembali, p.getJatuhTempo());   // denda polimorfis
                    peminjamanDao.updateDetailKembali(c, d);
                    koleksiDao.tambahStok(c, d.getKoleksi().getKode(), d.getJumlah());
                }
            }
            p.setStatus(Peminjaman.Status.KEMBALI);
            peminjamanDao.updateStatus(c, no, Peminjaman.Status.KEMBALI);
            return p;
        });
    }

    /** Format nomor: PJyyyyMMdd-001, urut per hari. */
    private String buatNomor(Connection c, LocalDate tanggal) throws SQLException {
        String awalan = "PJ" + tanggal.format(DateTimeFormatter.BASIC_ISO_DATE);
        int urut = peminjamanDao.hitungDenganAwalan(c, awalan) + 1;
        return String.format("%s-%03d", awalan, urut);
    }
}
