package siperpus.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import siperpus.model.Buku;
import siperpus.model.Koleksi;
import siperpus.model.Skripsi;
import siperpus.util.Koneksi;

/** Akses tabel koleksi. Semua query memakai PreparedStatement. */
public class KoleksiDao implements Dao<Koleksi> {
    private static final String KOLOM = "kode, judul, pengarang, stok, jenis";

    @Override
    public void simpan(Koleksi k) throws SQLException {
        String sql = "INSERT INTO koleksi (kode, judul, pengarang, stok, jenis) VALUES (?,?,?,?,?)";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, k.getKode());
            ps.setString(2, k.getJudul());
            ps.setString(3, k.getPenulis());
            ps.setInt(4, k.getStok());
            ps.setString(5, k.getJenis());
            ps.executeUpdate();
        }
    }

    @Override
    public void ubah(Koleksi k) throws SQLException {
        String sql = "UPDATE koleksi SET judul=?, pengarang=?, stok=?, jenis=? WHERE kode=?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, k.getJudul());
            ps.setString(2, k.getPenulis());
            ps.setInt(3, k.getStok());
            ps.setString(4, k.getJenis());
            ps.setString(5, k.getKode());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(Koleksi k) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM koleksi WHERE kode=?")) {
            ps.setString(1, k.getKode());
            ps.executeUpdate();
        }
    }

    @Override
    public List<Koleksi> cariSemua() throws SQLException {
        return cari("");
    }

    /** Overloading 1: cari berdasarkan kode, judul, atau pengarang/penulis. */
    public List<Koleksi> cari(String kata) throws SQLException {
        String pola = "%" + kata.trim() + "%";
        String sql = "SELECT " + KOLOM + " FROM koleksi WHERE (kode LIKE ? OR judul LIKE ? OR pengarang LIKE ?) ORDER BY kode";
        return jalankan(sql, pola, pola, pola);
    }

    /** Overloading 2: dengan filter jenis (BUKU / SKRIPSI). */
    public List<Koleksi> cari(String kata, String jenis) throws SQLException {
        String pola = "%" + kata.trim() + "%";
        String sql = "SELECT " + KOLOM + " FROM koleksi WHERE (kode LIKE ? OR judul LIKE ? OR pengarang LIKE ?) AND jenis=? ORDER BY kode";
        return jalankan(sql, pola, pola, pola, jenis);
    }

    public boolean existsKode(String kode) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM koleksi WHERE kode=?")) {
            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    /**
     * Mengurangi stok secara atomik. Mengembalikan false bila stok tidak cukup
     * (tidak ada baris yang berubah). Memakai koneksi transaksi milik pemanggil.
     */
    public boolean kurangiStok(Connection c, String kode, int jumlah) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE koleksi SET stok = stok - ? WHERE kode=? AND stok >= ?")) {
            ps.setInt(1, jumlah);
            ps.setString(2, kode);
            ps.setInt(3, jumlah);
            return ps.executeUpdate() == 1;
        }
    }

    public void tambahStok(Connection c, String kode, int jumlah) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE koleksi SET stok = stok + ? WHERE kode=?")) {
            ps.setInt(1, jumlah);
            ps.setString(2, kode);
            ps.executeUpdate();
        }
    }

    private List<Koleksi> jalankan(String sql, String... param) throws SQLException {
        List<Koleksi> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < param.length; i++) {
                ps.setString(i + 1, param[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(dariBaris(rs));
                }
            }
        }
        return hasil;
    }

    /** Memetakan baris ke subclass yang tepat (kolom: kode, judul, pengarang, stok, jenis). */
    static Koleksi dariBaris(ResultSet rs) throws SQLException {
        String kode = rs.getString("kode");
        String judul = rs.getString("judul");
        String pengarang = rs.getString("pengarang");
        int stok = rs.getInt("stok");
        return switch (rs.getString("jenis")) {
            case "BUKU" -> new Buku(kode, judul, stok, pengarang);
            case "SKRIPSI" -> new Skripsi(kode, judul, stok, pengarang);
            default -> throw new SQLException("Jenis koleksi tidak dikenal");
        };
    }
}
