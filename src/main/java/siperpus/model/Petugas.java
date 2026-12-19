package siperpus.model;

/** Petugas perpustakaan. Berasosiasi dengan Peminjaman (satu petugas mencatat banyak peminjaman). */
public class Petugas {
    private int id;
    private String username;
    private String password;   // hash SHA-256
    private String nama;

    public Petugas() {
    }

    public Petugas(int id, String username, String password, String nama) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.nama = nama;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    @Override
    public String toString() { return nama; }
}
