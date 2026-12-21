package siperpus.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import siperpus.model.DetailPeminjaman;
import siperpus.model.Peminjaman;
import siperpus.model.RekapAnggota;
import siperpus.model.RekapKoleksi;
import siperpus.util.Koneksi;

public class PeminjamanDao {
    private final AnggotaDao anggotaDao = new AnggotaDao();
    private final PetugasDao petugasDao = new PetugasDao();

    public void insertHeader(Connection c, Peminjaman p) throws SQLException {
        String sql = "INSERT INTO peminjaman (no_peminjaman, tanggal, tgl_jatuh_tempo, id_anggota, id_petugas, status) "
                + "VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNo());
            ps.setDate(2, Date.valueOf(p.getTanggal()));
            ps.setDate(3, Date.valueOf(p.getJatuhTempo()));
            ps.setInt(4, p.getAnggota().getId());
            ps.setInt(5, p.getPetugas().getId());
            ps.setString(6, p.getStatus().name());
            ps.executeUpdate();
        }
    }

    public void insertDetail(Connection c, String no, DetailPeminjaman d) throws SQLException {
        String sql = "INSERT INTO detail_peminjaman (no_peminjaman, kode_koleksi, jumlah) VALUES (?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, no);
            ps.setString(2, d.getKoleksi().getKode());
            ps.setInt(3, d.getJumlah());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    d.setId(rs.getInt(1));
                }
            }
        }
    }

    public void updateDetailKembali(Connection c, DetailPeminjaman d) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE detail_peminjaman SET tgl_kembali=?, denda=? WHERE id=?")) {
            if (d.getTglKembali() == null) {
                ps.setNull(1, Types.DATE);
            } else {
                ps.setDate(1, Date.valueOf(d.getTglKembali()));
            }
            ps.setInt(2, d.getDenda());
            ps.setInt(3, d.getId());
            ps.executeUpdate();
        }
    }

    public void updateStatus(Connection c, String no, Peminjaman.Status status) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE peminjaman SET status=? WHERE no_peminjaman=?")) {
            ps.setString(1, status.name());
            ps.setString(2, no);
            ps.executeUpdate();
        }
    }

    public int hitungDenganAwalan(Connection c, String awalan) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT COUNT(*) FROM peminjaman WHERE no_peminjaman LIKE ?")) {
            ps.setString(1, awalan + "%");
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public int jumlahUnitAktif(Connection c, int idAnggota) throws SQLException {
        String sql = "SELECT COALESCE(SUM(d.jumlah),0) FROM detail_peminjaman d "
                + "JOIN peminjaman p ON p.no_peminjaman = d.no_peminjaman "
                + "WHERE p.id_anggota=? AND d.tgl_kembali IS NULL";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idAnggota);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public Peminjaman cariByNo(String no) throws SQLException {
        try (Connection c = Koneksi.getConnection()) {
            return cariByNo(c, no);
        }
    }

    public Peminjaman cariByNo(Connection c, String no) throws SQLException {
        String sql = "SELECT no_peminjaman, tanggal, tgl_jatuh_tempo, id_anggota, id_petugas, status "
                + "FROM peminjaman WHERE no_peminjaman=?";
        Peminjaman p;
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, no);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                p = new Peminjaman(rs.getString("no_peminjaman"),
                        rs.getDate("tanggal").toLocalDate(),
                        rs.getDate("tgl_jatuh_tempo").toLocalDate(),
                        anggotaDao.cariById(c, rs.getInt("id_anggota")),
                        petugasDao.cariById(c, rs.getInt("id_petugas")),
                        Peminjaman.Status.valueOf(rs.getString("status")));
            }
        }
        muatDetail(c, p);
        return p;
    }

    public List<Peminjaman> cariSemua() throws SQLException {
        List<Peminjaman> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection()) {
            List<String> daftarNo = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT no_peminjaman FROM peminjaman ORDER BY tanggal DESC, no_peminjaman DESC");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    daftarNo.add(rs.getString(1));
                }
            }
            for (String no : daftarNo) {
                hasil.add(cariByNo(c, no));
            }
        }
        return hasil;
    }

    private void muatDetail(Connection c, Peminjaman p) throws SQLException {
        String sql = "SELECT d.id, d.jumlah, d.tgl_kembali, d.denda, a.kode, a.judul, a.pengarang, a.stok, a.jenis "
                + "FROM detail_peminjaman d JOIN koleksi a ON a.kode = d.kode_koleksi "
                + "WHERE d.no_peminjaman=? ORDER BY d.id";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNo());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date kembali = rs.getDate("tgl_kembali");
                    p.tambahDetail(new DetailPeminjaman(rs.getInt("id"), KoleksiDao.dariBaris(rs),
                            rs.getInt("jumlah"), kembali == null ? null : kembali.toLocalDate(), rs.getInt("denda")));
                }
            }
        }
    }

    public List<RekapAnggota> rekapPerAnggota(LocalDate awal, LocalDate akhir) throws SQLException {
        String sql = "SELECT a.id, a.nama, a.jenis, "
                + "COUNT(DISTINCT p.no_peminjaman) AS jumlah_pinjam, "
                + "SUM(d.jumlah) AS total_unit, "
                + "SUM(d.denda) AS total_denda "
                + "FROM peminjaman p "
                + "JOIN anggota a ON a.id = p.id_anggota "
                + "JOIN detail_peminjaman d ON d.no_peminjaman = p.no_peminjaman "
                + "WHERE p.tanggal BETWEEN ? AND ? "
                + "GROUP BY a.id, a.nama, a.jenis "
                + "ORDER BY total_denda DESC, jumlah_pinjam DESC, a.nama";
        List<RekapAnggota> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(awal));
            ps.setDate(2, Date.valueOf(akhir));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new RekapAnggota(rs.getInt("id"), rs.getString("nama"), rs.getString("jenis"),
                            rs.getInt("jumlah_pinjam"), rs.getInt("total_unit"), rs.getInt("total_denda")));
                }
            }
        }
        return hasil;
    }

    public List<RekapKoleksi> rekapPerKoleksi(LocalDate awal, LocalDate akhir) throws SQLException {
        String sql = "SELECT k.kode, k.judul, k.jenis, "
                + "COUNT(DISTINCT p.id_anggota) AS jumlah_peminjam, "
                + "SUM(d.jumlah) AS total_unit, "
                + "SUM(CASE WHEN d.tgl_kembali IS NULL THEN d.jumlah ELSE 0 END) AS masih_dipinjam, "
                + "SUM(d.denda) AS total_denda "
                + "FROM detail_peminjaman d "
                + "JOIN koleksi k ON k.kode = d.kode_koleksi "
                + "JOIN peminjaman p ON p.no_peminjaman = d.no_peminjaman "
                + "WHERE p.tanggal BETWEEN ? AND ? "
                + "GROUP BY k.kode, k.judul, k.jenis "
                + "ORDER BY total_unit DESC, k.judul";
        List<RekapKoleksi> hasil = new ArrayList<>();
        try (Connection c = Koneksi.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(awal));
            ps.setDate(2, Date.valueOf(akhir));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(new RekapKoleksi(rs.getString("kode"), rs.getString("judul"), rs.getString("jenis"),
                            rs.getInt("jumlah_peminjam"), rs.getInt("total_unit"),
                            rs.getInt("masih_dipinjam"), rs.getInt("total_denda")));
                }
            }
        }
        return hasil;
    }
}