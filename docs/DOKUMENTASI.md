# Dokumentasi Rancangan, Pengujian, dan Refactoring – SiperPus

> Isi bagian-bagian ini ke dalam *Template Pengerjaan UAS PBO.docx* (Bagian 3, 7, 8).
> Kolom "Hasil aktual" dan catatan refactoring harus Anda verifikasi/sesuaikan sendiri setelah menjalankan aplikasi.

## 1. Deskripsi kasus (template 3.1)
SiperPus dipakai petugas perpustakaan program studi Sistem Informasi untuk mengelola data anggota (mahasiswa dan dosen) dan koleksi (buku dan skripsi), mencatat peminjaman beberapa koleksi sekaligus, mencatat pengembalian beserta denda keterlambatan, serta mencetak bukti peminjaman dan rekap per periode.

## 2. Class Diagram (D1)
```mermaid
classDiagram
    class Anggota {
        <<abstract>>
        -int id
        -String nama
        -String noHp
        +getBatasPinjam()* int
        +getLamaPinjam()* int
        +getJenis()* String
    }
    class Mahasiswa { -String nim; -String prodi }
    class Dosen { -String nidn; -String unit }
    class Koleksi {
        <<abstract>>
        -String kode
        -String judul
        -int stok
        +hitungDenda(int hari, int jumlah)* int
        +getPenulis()* String
    }
    class Buku { -String pengarang; +hitungDenda() Rp1.000 }
    class Skripsi { -String penulis; +hitungDenda() Rp3.000 }
    class Petugas { -int id; -String username; -String password; -String nama }
    class Peminjaman {
        -String no
        -LocalDate tanggal
        -LocalDate jatuhTempo
        -Status status
        +getTotalDenda() int
    }
    class DetailPeminjaman {
        -int jumlah
        -LocalDate tglKembali
        -int denda
        +kembalikan(tgl, jatuhTempo) int
    }
    class Dao~T~ { <<interface>> +simpan() +ubah() +hapus() +cariSemua() }
    class AnggotaDao
    class KoleksiDao
    class PeminjamanDao
    class PeminjamanService
    Anggota <|-- Mahasiswa
    Anggota <|-- Dosen
    Koleksi <|-- Buku
    Koleksi <|-- Skripsi
    Dao <|.. AnggotaDao
    Dao <|.. KoleksiDao
    Peminjaman o-- Anggota : aggregation
    Peminjaman o-- Petugas : aggregation
    Peminjaman *-- "1..*" DetailPeminjaman : composition
    DetailPeminjaman --> Koleksi
    PeminjamanService --> PeminjamanDao
    PeminjamanService --> KoleksiDao
```

## 3. ERD (5 tabel)
```mermaid
erDiagram
    PETUGAS ||--o{ PEMINJAMAN : mencatat
    ANGGOTA ||--o{ PEMINJAMAN : meminjam
    PEMINJAMAN ||--|{ DETAIL_PEMINJAMAN : berisi
    KOLEKSI ||--o{ DETAIL_PEMINJAMAN : dipinjam
    PETUGAS { int id PK
        string username UK
        string password
        string nama }
    ANGGOTA { int id PK
        string nama
        string no_hp
        enum jenis
        string nomor_induk UK
        string prodi_unit }
    KOLEKSI { string kode PK
        string judul
        string pengarang
        int stok
        enum jenis }
    PEMINJAMAN { string no_peminjaman PK
        date tanggal
        date tgl_jatuh_tempo
        int id_anggota FK
        int id_petugas FK
        enum status }
    DETAIL_PEMINJAMAN { int id PK
        string no_peminjaman FK
        string kode_koleksi FK
        int jumlah
        date tgl_kembali
        int denda }
```

## 4. Pemetaan class ↔ tabel
| Class | Tabel | Catatan |
|---|---|---|
| `Anggota` → `Mahasiswa`/`Dosen` | `anggota` | Satu tabel; kolom `jenis` memilih subclass saat dibaca (`AnggotaDao.dariBaris`). `nim`/`nidn` → `nomor_induk`, `prodi`/`unit` → `prodi_unit` |
| `Koleksi` → `Buku`/`Skripsi` | `koleksi` | Kolom `jenis` memilih subclass (`KoleksiDao.dariBaris`). `pengarang`/`penulis` → kolom `pengarang` |
| `Petugas` | `petugas` | Password disimpan sebagai SHA-256 |
| `Peminjaman` | `peminjaman` | `anggota`→`id_anggota`, `petugas`→`id_petugas`, `jatuhTempo`→`tgl_jatuh_tempo` |
| `DetailPeminjaman` | `detail_peminjaman` | `koleksi`→`kode_koleksi`; cascade delete dari header |

Sketsa form: Login (user, password) · Menu (5 tombol) · Anggota/Koleksi (kolom cari + tabel di kiri, formulir + tombol Tambah Baru/Ubah Data/Hapus/Kosongkan Form di kanan) · Transaksi (2 tab: Peminjaman Baru dengan langkah 1-2-3, dan Daftar Transaksi & Pengembalian) · Laporan (2 tab).

## 5. Kasus uji black-box (Q2)
Kolom "Hasil aktual": isi **Lulus/Gagal** setelah Anda menjalankannya dari GUI. Kasus 5, 6, 8, 9, 10, 11, 12 juga sudah diverifikasi lewat uji otomatis pada lapisan service/DAO.

| No | Fitur | Langkah / input | Hasil yang diharapkan | Hasil aktual |
|---|---|---|---|---|
| 1 | Login | admin / password salah | Pesan "Username atau password salah", tidak masuk | |
| 2 | Anggota – tambah | Nama kosong, klik Simpan | Peringatan "Nama tidak boleh kosong" | |
| 3 | Anggota – duplikat | NIM `202351001` (sudah ada) | Peringatan NIM sudah terdaftar | |
| 4 | Koleksi – validasi | Stok `-5` atau `abc` | Peringatan stok negatif / harus angka | |
| 5 | Koleksi – duplikat | Kode `BK-001` | Peringatan kode sudah dipakai | |
| 6 | Pencarian | Cari `java` di form Koleksi | Hanya BK-001 Pemrograman Java Dasar tampil | |
| 7 | Hapus relasi | Hapus anggota yang punya riwayat peminjaman | Pesan ramah "masih dipakai pada data lain" | |
| 8 | Pinjam – batas | Mahasiswa meminjam 4 eksemplar | Ditolak: melebihi batas 3 koleksi | |
| 9 | Pinjam – stok | Pinjam melebihi stok koleksi | Ditolak, stok & data tidak berubah (rollback) | |
| 10 | Pinjam – sukses | Mahasiswa pinjam 1 buku + 1 skripsi | Nomor `PJyyyymmdd-00n`, stok berkurang, jatuh tempo +7 hari | |
| 11 | Kembali – denda | Kembalikan 5 hari lewat tempo (1 buku + 1 skripsi) | Denda Rp20.000 (5.000 + 15.000), stok bertambah, status KEMBALI | |
| 12 | Kembali ulang | Kembalikan transaksi yang sudah KEMBALI | Ditolak: sudah dikembalikan | |
| 13 | Laporan L1 (Jasper) | Pilih transaksi, klik Pratinjau Bukti | Jendela pratinjau berisi header + detail + total denda; pratinjau tidak mencetak apa pun; Simpan PDF dan Cetak (dengan konfirmasi) berfungsi | |
| 14 | Laporan L2 (Jasper) | Periode 2026-12-01 s.d. 2026-12-31, Pratinjau lalu Simpan PDF | Rekap per anggota dengan baris jumlah; PDF tersimpan di lokasi yang dipilih (bawaan `laporan/`) | |
| 15 | Koneksi | Matikan MySQL lalu login | Pesan jelas bahwa MySQL tidak terhubung | |

## 6. Catatan debugging & refactoring (Q3) – contoh, sesuaikan dengan pengalaman Anda
**Catatan 1 – JRXML gagal dimuat (urutan elemen).**
- *Sebelum:* band `<summary>` ditulis sebelum `<pageFooter>` di `bukti_peminjaman.jrxml` dan `rekap_periode.jrxml` → `SAXParseException: Invalid content ... pageFooter`, laporan tidak terbentuk.
- *Sesudah:* urutan disesuaikan dengan skema Jasper: `title → columnHeader → detail → pageFooter → summary`.
- *Dampak:* template dapat dikompilasi dan laporan terbentuk.

**Catatan 1b – Tampilan laporan.** Pola angka `"Rp"#,##0` mencetak tanda kutip secara harfiah; diganti `'Rp'#,##0`. Baris dengan judul panjang tidak rata karena kolom lain tidak ikut membesar; diperbaiki dengan `stretchType="RelativeToBandHeight"` pada elemen di band `detail` dan `textAdjust="StretchHeight"` pada kolom judul.

**Catatan 2 – Refactor duplikasi transaksi.**
- *Sebelum:* tiap operasi (pinjam, kembalikan) menulis ulang `setAutoCommit(false)` / `commit` / `rollback`.
- *Sesudah:* diekstrak menjadi `PeminjamanService.dalamTransaksi(Kerja<T>)` yang dipakai ulang.
- *Dampak:* rollback konsisten di satu tempat, method bisnis lebih pendek dan mudah dibaca.

**Catatan 3 (opsional) – Query pencarian.** `AnggotaDao.cari(...)` dan `KoleksiDao.cari(...)` berbagi helper `jalankan(sql, param...)` sehingga tidak ada duplikasi blok `PreparedStatement`/`ResultSet`.

## 7. Panduan cepat tugas Hari 6 (petunjuk lokasi kode)
- **A1 Kategori:** tabel `kategori` + kolom FK `koleksi.id_kategori`; model `Kategori`, `KategoriDao implements Dao<Kategori>`, form CRUD mengikuti pola `KoleksiForm`; tambahkan kolom ke query di `KoleksiDao`.
- **A2 Perpanjangan:** `PeminjamanService.perpanjang(no, hari)` memakai `dalamTransaksi`; tolak bila tanggal sekarang setelah `jatuhTempo`; tambahkan `updateJatuhTempo` di `PeminjamanDao`.
- **A3 Subclass baru** (mis. `MajalahJurnal extends Koleksi`): override `hitungDenda`, tambah nilai ENUM `jenis` di SQL dan satu `case` pada `KoleksiDao.dariBaris` – `Peminjaman.getTotalDenda()` tidak diubah.
- **A4 Filter gabungan:** tambah `PeminjamanDao.cari(Status, LocalDate, LocalDate)` dengan `PreparedStatement`, panggil dari `TransaksiForm`.
- **B3 Laporan baru:** salin pola `rekapPerAnggota` dengan `GROUP BY a.id, DATE_FORMAT(p.tanggal,'%Y-%m')`, `ORDER BY` jumlah, `LIMIT 5`; buat `top_anggota.jrxml` dengan menyalin `rekap_periode.jrxml`, lalu tambahkan method di `LaporanService` yang memanggil `muatTemplate("top_anggota")`.
