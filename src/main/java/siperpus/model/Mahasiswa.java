package siperpus.model;

/** Mahasiswa: batas pinjam 3 koleksi, lama pinjam 7 hari. */
public class Mahasiswa extends Anggota {
    public static final int BATAS_PINJAM = 3;
    public static final int LAMA_PINJAM = 7;

    private String nim;
    private String prodi;

    public Mahasiswa() {
        super();
    }

    public Mahasiswa(int id, String nama, String noHp, String nim, String prodi) {
        super(id, nama, noHp);          // memanggil constructor superclass
        setNim(nim);
        setProdi(prodi);
    }

    // overloading constructor: tanpa id (data baru, belum disimpan)
    public Mahasiswa(String nama, String noHp, String nim, String prodi) {
        this(0, nama, noHp, nim, prodi);
    }

    public String getNim() { return nim; }
    public void setNim(String nim) {
        if (nim == null || nim.isBlank()) {
            throw new IllegalArgumentException("NIM tidak boleh kosong");
        }
        this.nim = nim.trim();
    }

    public String getProdi() { return prodi; }
    public void setProdi(String prodi) {
        if (prodi == null || prodi.isBlank()) {
            throw new IllegalArgumentException("Program studi tidak boleh kosong");
        }
        this.prodi = prodi.trim();
    }

    @Override public int getBatasPinjam() { return BATAS_PINJAM; }
    @Override public int getLamaPinjam() { return LAMA_PINJAM; }
    @Override public String getJenis() { return "MAHASISWA"; }
    @Override public String getNomorInduk() { return nim; }
    @Override public void setNomorInduk(String nomorInduk) { setNim(nomorInduk); }
    @Override public String getProdiUnit() { return prodi; }
    @Override public void setProdiUnit(String prodiUnit) { setProdi(prodiUnit); }
}
