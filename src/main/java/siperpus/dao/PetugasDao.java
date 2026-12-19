package siperpus.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import siperpus.model.Petugas;
import siperpus.util.Koneksi;
import siperpus.util.Sandi;

/** Akses tabel petugas (login). */
public class PetugasDao {

    /** Mengembalikan petugas bila username dan password cocok, selain itu null. */
    public Petugas login(String username, String passwordPolos) throws SQLException {
        String sql = "SELECT id, username, password, nama FROM petugas WHERE username=? AND password=?";
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, Sandi.sha256(passwordPolos));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? dariBaris(rs) : null;
            }
        }
    }

    public Petugas cariById(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT id, username, password, nama FROM petugas WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? dariBaris(rs) : null;
            }
        }
    }

    private Petugas dariBaris(ResultSet rs) throws SQLException {
        return new Petugas(rs.getInt("id"), rs.getString("username"), rs.getString("password"), rs.getString("nama"));
    }
}
