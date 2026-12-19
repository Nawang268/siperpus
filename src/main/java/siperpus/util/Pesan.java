package siperpus.util;

import java.awt.Component;
import java.sql.SQLException;
import javax.swing.JOptionPane;

/** Dialog pesan dan penerjemah exception menjadi kalimat ramah (Q1). */
public final class Pesan {
    private Pesan() {
    }

    public static String ramah(Throwable t) {
        if (t instanceof SQLException s) {
            return switch (s.getErrorCode()) {
                case 1062 -> "Data duplikat: kode/nomor induk sudah dipakai data lain.";
                case 1451 -> "Data tidak dapat dihapus karena masih dipakai pada data lain (misalnya riwayat peminjaman).";
                case 1452 -> "Data terkait tidak ditemukan (relasi tidak valid).";
                case 3819 -> "Nilai melanggar aturan database (misalnya stok negatif).";
                default -> s.getMessage();
            };
        }
        return t.getMessage();
    }

    public static void info(Component parent, String pesan) {
        JOptionPane.showMessageDialog(parent, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void peringatan(Component parent, String pesan) {
        JOptionPane.showMessageDialog(parent, pesan, "Periksa Input", JOptionPane.WARNING_MESSAGE);
    }

    public static void error(Component parent, Throwable t) {
        JOptionPane.showMessageDialog(parent, ramah(t), "Terjadi Kesalahan", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean konfirmasi(Component parent, String pesan) {
        return JOptionPane.showConfirmDialog(parent, pesan, "Konfirmasi",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}
