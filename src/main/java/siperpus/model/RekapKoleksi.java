package siperpus.model;

/** Baris laporan L2 (mode "Per Koleksi"): rekap satu judul koleksi pada satu periode. */
public record RekapKoleksi(String kode, String judul, String jenis,
                           int jumlahPeminjam, int totalUnit, int masihDipinjam, int totalDenda) {
}
