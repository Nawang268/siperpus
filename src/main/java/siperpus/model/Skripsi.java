package siperpus.model;

/** Skripsi: koleksi khusus, denda Rp3.000 per eksemplar per hari. */
public class Skripsi extends Koleksi {
    public static final int DENDA_PER_HARI = 3000;

    private String penulis;

    public Skripsi() {
        super();
    }

    public Skripsi(String kode, String judul, int stok, String penulis) {
        super(kode, judul, stok);
        setNamaPenulis(penulis);
    }

    public String getNamaPenulis() { return penulis; }
    public void setNamaPenulis(String penulis) {
        if (penulis == null || penulis.isBlank()) {
            throw new IllegalArgumentException("Penulis tidak boleh kosong");
        }
        this.penulis = penulis.trim();
    }

    @Override
    public int hitungDenda(int hariTerlambat, int jumlah) {
        return hariTerlambat <= 0 ? 0 : hariTerlambat * jumlah * DENDA_PER_HARI;
    }

    @Override public String getJenis() { return "SKRIPSI"; }
    @Override public String getPenulis() { return penulis; }
    @Override public void setPenulis(String penulis) { setNamaPenulis(penulis); }
}
