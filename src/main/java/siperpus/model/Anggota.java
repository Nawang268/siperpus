package siperpus.model;

/**
 * Superclass abstract untuk aktor peminjam (F2 encapsulation, F3 inheritance).
 * Aturan batas dan lama pinjam ditentukan subclass lewat overriding (F4).
 */
public abstract class Anggota {
    private int id;
    private String nama;
    private String noHp;

    protected Anggota() {
    }

    protected Anggota(int id, String nama, String noHp) {
        this.id = id;
        setNama(nama);
        setNoHp(noHp);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNama() { return nama; }
    public void setNama(String nama) {
        if (nama == null || nama.isBlank()) {
            throw new IllegalArgumentException("Nama tidak boleh kosong");
        }
        this.nama = nama.trim();
    }

    public String getNoHp() { return noHp; }
    public void setNoHp(String noHp) {
        if (noHp == null || !noHp.trim().matches("\\d{8,15}")) {
            throw new IllegalArgumentException("No HP harus berupa angka 8-15 digit");
        }
        this.noHp = noHp.trim();
    }

    // ---- aturan bisnis: wajib di-override subclass ----
    public abstract int getBatasPinjam();   // jumlah maksimum unit koleksi
    public abstract int getLamaPinjam();    // lama pinjam dalam hari
    public abstract String getJenis();      // nilai kolom anggota.jenis

    // ---- data identitas yang berbeda tiap subclass (NIM/NIDN dan prodi/unit) ----
    public abstract String getNomorInduk();
    public abstract void setNomorInduk(String nomorInduk);
    public abstract String getProdiUnit();
    public abstract void setProdiUnit(String prodiUnit);

    @Override
    public String toString() {
        return nama + " (" + getJenis() + ")";
    }
}
