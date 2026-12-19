package siperpus.model;

/** Superclass abstract untuk objek yang dipinjam di perpustakaan prodi (F3, F4 polymorphism). */
public abstract class Koleksi {
    private String kode;
    private String judul;
    private int stok;   // jumlah eksemplar tersedia

    protected Koleksi() {
    }

    protected Koleksi(String kode, String judul, int stok) {
        setKode(kode);
        setJudul(judul);
        setStok(stok);
    }

    public String getKode() { return kode; }
    public void setKode(String kode) {
        if (kode == null || kode.isBlank()) {
            throw new IllegalArgumentException("Kode koleksi tidak boleh kosong");
        }
        if (kode.trim().length() > 10) {
            throw new IllegalArgumentException("Kode koleksi maksimal 10 karakter");
        }
        this.kode = kode.trim().toUpperCase();
    }

    public String getJudul() { return judul; }
    public void setJudul(String judul) {
        if (judul == null || judul.isBlank()) {
            throw new IllegalArgumentException("Judul koleksi tidak boleh kosong");
        }
        this.judul = judul.trim();
    }

    public int getStok() { return stok; }
    public void setStok(int stok) {
        if (stok < 0) {
            throw new IllegalArgumentException("Stok tidak boleh negatif");
        }
        this.stok = stok;
    }

    /** Denda keterlambatan; tiap subclass punya tarif sendiri. */
    public abstract int hitungDenda(int hariTerlambat, int jumlah);

    /** Nilai kolom koleksi.jenis. */
    public abstract String getJenis();

    /** Pengarang (buku) atau penulis (skripsi); disimpan di kolom koleksi.pengarang. */
    public abstract String getPenulis();
    public abstract void setPenulis(String penulis);

    @Override
    public String toString() {
        return kode + " - " + judul + " (stok " + stok + ")";
    }
}
