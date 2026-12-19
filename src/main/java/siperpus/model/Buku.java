package siperpus.model;

/** Buku: denda Rp1.000 per eksemplar per hari. */
public class Buku extends Koleksi {
    public static final int DENDA_PER_HARI = 1000;

    private String pengarang;

    public Buku() {
        super();
    }

    public Buku(String kode, String judul, int stok, String pengarang) {
        super(kode, judul, stok);
        setPengarang(pengarang);
    }

    public String getPengarang() { return pengarang; }
    public void setPengarang(String pengarang) {
        if (pengarang == null || pengarang.isBlank()) {
            throw new IllegalArgumentException("Pengarang tidak boleh kosong");
        }
        this.pengarang = pengarang.trim();
    }

    @Override
    public int hitungDenda(int hariTerlambat, int jumlah) {
        return hariTerlambat <= 0 ? 0 : hariTerlambat * jumlah * DENDA_PER_HARI;
    }

    @Override public String getJenis() { return "BUKU"; }
    @Override public String getPenulis() { return pengarang; }
    @Override public void setPenulis(String penulis) { setPengarang(penulis); }
}
