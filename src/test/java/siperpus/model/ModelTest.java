package siperpus.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** Pengujian model tanpa database: encapsulation, overriding, polymorphism. */
class ModelTest {

    @Test
    void aturanAnggotaDioverride() {
        Anggota m = new Mahasiswa("Budi", "081234567890", "2023001", "SI");
        Anggota d = new Dosen("Hendra", "081234567891", "0620108001", "SI");
        assertEquals(3, m.getBatasPinjam());
        assertEquals(7, m.getLamaPinjam());
        assertEquals(5, d.getBatasPinjam());
        assertEquals(14, d.getLamaPinjam());
    }

    @Test
    void dendaPolimorfis() {
        Koleksi buku = new Buku("BK-9", "Java", 5, "Budi");
        Koleksi skripsi = new Skripsi("SK-9", "Skripsi SI", 5, "Rina");
        assertEquals(6000, buku.hitungDenda(3, 2));      // 3 hari x 2 eks x 1.000
        assertEquals(18000, skripsi.hitungDenda(3, 2));  // 3 hari x 2 eks x 3.000
        assertEquals(0, buku.hitungDenda(0, 2));
    }

    @Test
    void totalDendaPeminjaman() {
        Anggota m = new Mahasiswa("Budi", "081234567890", "2023001", "SI");
        Peminjaman p = new Peminjaman("PJ-1", LocalDate.of(2026, 12, 1), m, new Petugas());
        p.tambahDetail(new DetailPeminjaman(new Buku("BK-9", "Java", 5, "Budi"), 1));
        p.tambahDetail(new DetailPeminjaman(new Skripsi("SK-9", "Skripsi SI", 5, "Rina"), 1));
        assertEquals(LocalDate.of(2026, 12, 8), p.getJatuhTempo());
        for (DetailPeminjaman d : p.getDetails()) {
            d.kembalikan(LocalDate.of(2026, 12, 13), p.getJatuhTempo());   // terlambat 5 hari
        }
        assertEquals(20000, p.getTotalDenda());
    }

    @Test
    void tepatWaktuTidakKenaDenda() {
        Koleksi k = new Buku("BK-9", "Java", 5, "Budi");
        DetailPeminjaman d = new DetailPeminjaman(k, 2);
        assertEquals(0, d.kembalikan(LocalDate.of(2026, 12, 8), LocalDate.of(2026, 12, 8)));
    }

    @Test
    void setterMenolakNilaiTidakSah() {
        assertThrows(IllegalArgumentException.class, () -> new Buku("BK-9", "Java", -1, "Budi"));
        assertThrows(IllegalArgumentException.class, () -> new Buku("BK-9", " ", 1, "Budi"));
        assertThrows(IllegalArgumentException.class, () -> new Skripsi("SK-9", "Judul", 1, ""));
        assertThrows(IllegalArgumentException.class, () -> new Mahasiswa("", "081234567890", "1", "SI"));
        assertThrows(IllegalArgumentException.class, () -> new Mahasiswa("Budi", "abc", "1", "SI"));
        assertThrows(IllegalArgumentException.class, () -> new DetailPeminjaman(new Buku(), 0));
    }
}
