package siperpus;

import java.time.LocalDate;
import javax.swing.SwingUtilities;
import siperpus.model.Koleksi;
import siperpus.model.Buku;
import siperpus.model.Skripsi;
import siperpus.model.Anggota;
import siperpus.model.DetailPeminjaman;
import siperpus.model.Dosen;
import siperpus.model.Mahasiswa;
import siperpus.model.Peminjaman;
import siperpus.model.Petugas;
import siperpus.util.Tema;
import siperpus.view.LoginForm;

/**
 * Titik masuk aplikasi.
 *   java -jar siperpus-1.0.jar          -> membuka aplikasi GUI
 *   java -jar siperpus-1.0.jar --demo   -> demo polymorphism di konsol (tanpa database)
 */
public class Main {
    public static void main(String[] args) {
        if (args.length > 0 && args[0].equals("--demo")) {
            demoPolymorphism();
            return;
        }
        SwingUtilities.invokeLater(() -> {
            Tema.pasang();   // tema modern (flat, sudut membulat); lihat util/Tema.java
            new LoginForm().setVisible(true);
        });
    }

    /** Bukti Hari 1: upcasting, overriding, dynamic binding. */
    private static void demoPolymorphism() {
        Anggota[] daftarAnggota = {
            new Mahasiswa("Budi Santoso", "081234567801", "202351001", "Sistem Informasi"),
            new Dosen("Dr. Hendra Wijaya", "081234567805", "0620108001", "Fakultas Teknik")
        };
        System.out.println("== Aturan anggota (overriding) ==");
        for (Anggota a : daftarAnggota) {
            System.out.println(a + " -> batas " + a.getBatasPinjam() + " koleksi, lama " + a.getLamaPinjam() + " hari");
        }

        Koleksi[] daftarKoleksi = {
            new Buku("BK-001", "Pemrograman Java Dasar", 8, "Budi Raharjo"),
            new Skripsi("SK-001", "Sistem Informasi Penjualan Berbasis Web", 2, "Rina Wulandari")
        };
        System.out.println("\n== Denda 3 hari terlambat, 2 eksemplar (dynamic binding) ==");
        for (Koleksi a : daftarKoleksi) {
            System.out.println(a.getJudul() + " [" + a.getJenis() + "] -> Rp" + a.hitungDenda(3, 2));
        }

        System.out.println("\n== Peminjaman + total denda ==");
        Petugas petugas = new Petugas(1, "admin", "-", "Administrator Perpustakaan");
        Peminjaman p = new Peminjaman("PJ-DEMO-001", LocalDate.of(2026, 12, 1), daftarAnggota[0], petugas);
        p.tambahDetail(new DetailPeminjaman(daftarKoleksi[0], 1));
        p.tambahDetail(new DetailPeminjaman(daftarKoleksi[1], 1));
        LocalDate kembali = LocalDate.of(2026, 12, 13);
        for (DetailPeminjaman d : p.getDetails()) {
            d.kembalikan(kembali, p.getJatuhTempo());
        }
        System.out.println("Jatuh tempo " + p.getJatuhTempo() + ", kembali " + kembali
                + " -> total denda Rp" + p.getTotalDenda());
    }
}
