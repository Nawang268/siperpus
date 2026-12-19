package siperpus.model;

/** Dosen: batas pinjam 5 koleksi, lama pinjam 14 hari. */
public class Dosen extends Anggota {
    public static final int BATAS_PINJAM = 5;
    public static final int LAMA_PINJAM = 14;

    private String nidn;
    private String unit;

    public Dosen() {
        super();
    }

    public Dosen(int id, String nama, String noHp, String nidn, String unit) {
        super(id, nama, noHp);
        setNidn(nidn);
        setUnit(unit);
    }

    public Dosen(String nama, String noHp, String nidn, String unit) {
        this(0, nama, noHp, nidn, unit);
    }

    public String getNidn() { return nidn; }
    public void setNidn(String nidn) {
        if (nidn == null || nidn.isBlank()) {
            throw new IllegalArgumentException("NIDN tidak boleh kosong");
        }
        this.nidn = nidn.trim();
    }

    public String getUnit() { return unit; }
    public void setUnit(String unit) {
        if (unit == null || unit.isBlank()) {
            throw new IllegalArgumentException("Unit tidak boleh kosong");
        }
        this.unit = unit.trim();
    }

    @Override public int getBatasPinjam() { return BATAS_PINJAM; }
    @Override public int getLamaPinjam() { return LAMA_PINJAM; }
    @Override public String getJenis() { return "DOSEN"; }
    @Override public String getNomorInduk() { return nidn; }
    @Override public void setNomorInduk(String nomorInduk) { setNidn(nomorInduk); }
    @Override public String getProdiUnit() { return unit; }
    @Override public void setProdiUnit(String prodiUnit) { setUnit(prodiUnit); }
}
