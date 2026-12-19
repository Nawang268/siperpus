package siperpus.util;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Satu-satunya class yang membuat koneksi MySQL. Konfigurasi dibaca dari db.properties. */
public final class Koneksi {
    private static Properties props;

    private Koneksi() {
    }

    private static synchronized Properties props() {
        if (props == null) {
            Properties p = new Properties();
            File luar = new File("db.properties");   // prioritas: file di folder kerja
            try (InputStream in = luar.exists()
                    ? new FileInputStream(luar)
                    : Koneksi.class.getResourceAsStream("/db.properties")) {
                if (in == null) {
                    throw new IllegalStateException("File db.properties tidak ditemukan");
                }
                p.load(in);
            } catch (IOException e) {
                throw new IllegalStateException("Gagal membaca db.properties: " + e.getMessage(), e);
            }
            props = p;
        }
        return props;
    }

    public static Connection getConnection() throws SQLException {
        Properties p = props();
        String url = p.getProperty("db.url");
        try {
            return DriverManager.getConnection(url, p.getProperty("db.user"), p.getProperty("db.password", ""));
        } catch (SQLException e) {
            throw new SQLException("Tidak dapat terhubung ke database MySQL. "
                    + "Pastikan server MySQL berjalan, database 'siperpus' sudah dibuat dari sql/siperpus.sql, "
                    + "dan db.properties sudah benar.\nDetail: " + e.getMessage(),
                    e.getSQLState(), e.getErrorCode(), e);
        }
    }
}
