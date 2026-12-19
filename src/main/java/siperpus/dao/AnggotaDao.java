package siperpus.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import siperpus.model.Anggota;
import siperpus.model.Dosen;
import siperpus.model.Mahasiswa;
import siperpus.util.Koneksi;

/** Akses tabel anggota. Semua query memakai PreparedStatement. */
public class AnggotaDao implements Dao<Anggota> {
    private static final String KOLOM = "id, nama, no_hp, jenis, nomor_induk, prodi_unit";

    @Override
    public void simpan(Anggota a) throws SQLException {
        String sql = "INSERT INTO anggota (nama, no_hp, jenis, nomor_induk, prodi_unit) VALUES (?,?,?,?,?)";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            isi(ps, a);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    a.setId(rs.getInt(1));
                }
            }
        }
    }

    @Override
    public void ubah(Anggota a) throws SQLException {
        String sql = "UPDATE anggota SET nama=?, no_hp=?, jenis=?, nomor_induk=?, prodi_unit=? WHERE id=?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            isi(ps, a);
            ps.setInt(6, a.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void hapus(Anggota a) throws SQLException {
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM anggota WHERE id=?")) {
            ps.setInt(1, a.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public List<Anggota> cariSemua() throws SQLException {
        return cari("");
    }

    /** Overloading 1: cari berdasarkan nama atau nomor induk. */
    public List<Anggota> cari(String kata) throws SQLException {
        String sql = "SELECT " + KOLOM + " FROM anggota WHERE (nama LIKE ? OR nomor_induk LIKE ?) ORDER BY nama";
        return jalankan(sql, "%" + kata.trim() + "%", "%" + kata.trim() + "%");
    }

    /** Overloading 2: cari dengan filter jenis (MAHASISWA / DOSEN). */
    public List<Anggota> cari(String kata, String jenis) throws SQLException {
        String sql = "SELECT " + KOLOM + " FROM anggota WHERE (nama LIKE ? OR nomor_induk LIKE ?) AND jenis=? ORDER BY nama";
        return jalankan(sql, "%" + kata.trim() + "%", "%" + kata.trim() + "%", jenis);
    }

    public Anggota cariById(int id) throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
            return cariById(c, id);
        }
    }

    /** Dipakai dalam transaksi: memakai koneksi yang sudah ada. */
    public Anggota cariById(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT " + KOLOM + " FROM anggota WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? dariBaris(rs) : null;
            }
        }
    }

    /** Cek duplikat nomor induk (abaikan anggota dengan id tertentu saat ubah). */
    public boolean existsNomorInduk(String nomorInduk, int kecualiId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM anggota WHERE nomor_induk=? AND id<>?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, nomorInduk);
            ps.setInt(2, kecualiId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    private List<Anggota> jalankan(String sql, String... param) throws SQLException {
        List<Anggota> hasil = new ArrayList<>();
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

    private void isi(PreparedStatement ps, Anggota a) throws SQLException {
        ps.setString(1, a.getNama());
        ps.setString(2, a.getNoHp());
        ps.setString(3, a.getJenis());
        ps.setString(4, a.getNomorInduk());
        ps.setString(5, a.getProdiUnit());
    }

    /** Memetakan baris tabel ke subclass yang tepat (hasilnya bertipe Anggota). */
    static Anggota dariBaris(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String nama = rs.getString("nama");
        String hp = rs.getString("no_hp");
        String induk = rs.getString("nomor_induk");
        String prodiUnit = rs.getString("prodi_unit");
        return switch (rs.getString("jenis")) {
            case "MAHASISWA" -> new Mahasiswa(id, nama, hp, induk, prodiUnit);
            case "DOSEN" -> new Dosen(id, nama, hp, induk, prodiUnit);
            default -> throw new SQLException("Jenis anggota tidak dikenal");
        };
    }
}
