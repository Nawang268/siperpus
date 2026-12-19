package siperpus.model;

/** Baris laporan L2: rekap peminjaman per anggota pada satu periode. */
public record RekapAnggota(int idAnggota, String nama, String jenis,
                           int jumlahPinjam, int totalUnit, int totalDenda) {
}
