# SiperPus – Sistem Informasi Peminjaman Koleksi Perpustakaan Prodi

Proyek UAS Praktek PBO (SOB213) – varian **Perpustakaan prodi** (digit akhir NIM 2/3):
Anggota → Mahasiswa, Dosen · Koleksi → Buku, Skripsi · Transaksi Peminjaman + Detail.
Java 17+, Maven, Swing, JDBC (tanpa ORM), MySQL 8, laporan **JasperReports (template `.jrxml`)**.

## 1. Prasyarat
- JDK 17 atau lebih baru
- Maven 3.8+ (atau Extension Pack for Java di VS Code yang sudah memuat Maven)
- MySQL 8 / MariaDB, engine InnoDB

## 2. Menyiapkan database
```bash
mysql -u root -p < sql/siperpus.sql
```
Script membuat database `siperpus`, 5 tabel, dan data contoh. Jalankan ulang kapan saja untuk reset.

Sesuaikan koneksi di `src/main/resources/db.properties` (`db.url`, `db.user`, `db.password`).
Alternatif: salin file itu ke folder kerja (sejajar `pom.xml`); file di folder kerja diprioritaskan.

## 3. Menjalankan
```bash
mvn compile exec:java        # langsung jalan
# atau
mvn package                  # hasil: target/siperpus-1.0.jar (sudah berisi semua library)
java -jar target/siperpus-1.0.jar
java -jar target/siperpus-1.0.jar --demo   # demo polymorphism di konsol, tanpa database
mvn test                     # unit test model
```
Di VS Code: buka folder ini, tunggu Maven import selesai, lalu Run pada `siperpus.Main`.

**Login contoh:** `admin` / `admin123` atau `petugas1` / `petugas123`.

## 4. Fitur
| Menu | Isi |
|---|---|
| Data Anggota | CRUD Mahasiswa/Dosen, validasi, cek NIM/NIDN duplikat, pencarian |
| Data Koleksi | CRUD Buku/Skripsi, validasi, cek kode duplikat, pencarian (kode/judul/pengarang) |
| Transaksi Peminjaman | Form master–detail; cek batas pinjam & stok; pengembalian + denda; cetak bukti |
| Laporan | L1 bukti peminjaman dan L2 rekap per periode (JOIN 3 tabel + agregasi), keduanya dengan pratinjau (hanya melihat), simpan PDF, dan cetak yang harus dipilih sendiri |

### Laporan JasperReports
- Template ada di `src/main/resources/reports/`: `bukti_peminjaman.jrxml` (L1) dan `rekap_periode.jrxml` (L2). Dapat dibuka dan diedit dengan Jaspersoft Studio atau editor teks.
- Alur: `LaporanService` mengompilasi JRXML (`JasperCompileManager`), mengisinya dengan data dari DAO (`JasperFillManager`), lalu hasilnya ditampilkan di `PratinjauLaporan` (halaman digambar dengan `JasperPrintManager.printPageToImage`) atau diekspor PDF (`JasperExportManager`).
- Tombol **Pratinjau** hanya membuka jendela untuk melihat laporan (navigasi halaman dan zoom); tidak ada yang tercetak atau tersimpan otomatis.
- Tombol **Simpan PDF...** (di form Laporan maupun di jendela pratinjau) membuka dialog pilih lokasi, lalu menanyakan apakah file ingin dibuka. Tombol **Cetak...** di jendela pratinjau meminta konfirmasi dan menampilkan dialog printer lebih dulu.
- Perubahan JRXML tidak perlu kompilasi ulang proyek Java secara khusus: cukup jalankan ulang aplikasi (resource disalin Maven).
- Dependensi: `net.sf.jasperreports:jasperreports:6.20.6` (library pendukung dan compiler `ecj` ikut terunduh otomatis oleh Maven).


### Tampilan (UI)
Tampilan memakai tema modern buatan sendiri dengan **Swing murni** (tanpa library tambahan): flat, sudut membulat, palet indigo,
tombol/isian/combo/tab/scrollbar bergaya baru, tabel dengan lencana berwarna (Jenis & Status), dan menu utama berbentuk dashboard.
- `util/Tema.java` – palet warna, pilihan font otomatis (Segoe UI/Inter/Roboto/dst. bila ada), dan UI delegate kustom. Dipasang sekali di `Main` lewat `Tema.pasang()`.
- `util/Tampilan.java` – header bergradasi, kartu putih membulat, helper formulir/tombol (tombol berawalan "Hapus" otomatis merah).
- `util/Tabel.java` – tabel lega, judul kolom lembut, lencana warna. `util/Ikon.java` – ikon vektor digambar dengan Java2D.
- Gaya tombol lewat client property: `b.putClientProperty("gaya", "utama" | "bahaya")`; teks petunjuk isian: `txt.putClientProperty("placeholder", "...")`.
- Pratinjau gambar semua layar ada di `docs/tampilan/`.

### Aturan bisnis (angka disesuaikan untuk varian ini)
| | Batas pinjam | Lama pinjam | Denda |
|---|---|---|---|
| Mahasiswa | 3 eksemplar | 7 hari | – |
| Dosen | 5 eksemplar | 14 hari | – |
| Buku | – | – | Rp1.000 /eksemplar/hari |
| Skripsi | – | – | Rp3.000 /eksemplar/hari |

Batas pinjam dihitung terhadap **total eksemplar** yang sedang dipinjam anggota ditambah yang baru. Denda = hari terlambat × jumlah × tarif per jenis koleksi, dihitung lewat `Koleksi.hitungDenda()` yang di-override (tanpa `instanceof`).

## 5. Struktur kode
```
src/main/java/siperpus
├── Main.java                  T1  titik masuk (+ --demo)
├── model/                     F1–F4  Anggota(abstract) → Mahasiswa, Dosen
│                                     Koleksi(abstract) → Buku, Skripsi
│                                     Petugas, Peminjaman, DetailPeminjaman, RekapAnggota
├── dao/                       F5, D3  Dao<T>, AnggotaDao, KoleksiDao, PetugasDao, PeminjamanDao
├── service/                   D4, L1, L2  PeminjamanService (transaksi), LaporanService (JasperReports)
├── view/                      D2  LoginForm, MenuUtama, AnggotaForm, KoleksiForm, TransaksiForm, LaporanForm, PratinjauLaporan
└── util/                      Koneksi (db.properties), Pesan, Format, Sandi, Sesi, Berkas, Tema, Tampilan, Tabel, Ikon
src/main/resources/reports/    bukti_peminjaman.jrxml (L1), rekap_periode.jrxml (L2)
sql/siperpus.sql               DDL 5 tabel + data contoh
docs/DOKUMENTASI.md            Class Diagram, ERD, pemetaan class↔tabel, kasus uji, catatan refactoring
```

## 6. Pemetaan kebutuhan → lokasi kode
| Kode | Lokasi |
|---|---|
| T1 | `Main`, README ini |
| F1 | Constructor kosong & berparameter di semua model; overloading `cari(kata)` / `cari(kata, jenis)` di `AnggotaDao`, `KoleksiDao`; overloading constructor `Mahasiswa`/`Dosen` |
| F2 | Atribut `private` + setter berpengecualian `IllegalArgumentException` (mis. `Koleksi.setStok`) |
| F3 | `extends` + `super(...)` pada `Mahasiswa`, `Dosen`, `Buku`, `Skripsi` |
| F4 | `@Override` `getBatasPinjam/getLamaPinjam/hitungDenda`; `DetailPeminjaman.kembalikan()` dan `Peminjaman.getTotalDenda()` |
| F5 | Package `model/dao/service/view/util`; `Dao<T>` diimplementasikan `AnggotaDao` dan `KoleksiDao`; form tanpa SQL |
| D1 | `docs/DOKUMENTASI.md` |
| D2 | `view/*`, `util/Koneksi` (pesan jelas bila MySQL tidak terhubung) |
| D3 | `AnggotaForm`, `KoleksiForm`, `AnggotaDao`, `KoleksiDao` (semua `PreparedStatement`) |
| D4 | `PeminjamanService.dalamTransaksi()` (`setAutoCommit(false)`, `commit`, `rollback`) |
| L1/L2 | `reports/*.jrxml`, `LaporanService`, `PratinjauLaporan`, `PeminjamanDao.rekapPerAnggota()` (JOIN 3 tabel + COUNT/SUM/GROUP BY) |
| Q1 | try-with-resources di semua DAO; `Pesan.ramah()` menerjemahkan `SQLException` |
| Q2/Q3 | `docs/DOKUMENTASI.md` bagian 4–5 |

## 7. Alur Git (wajib commit harian)
```bash
git init
git add .
git commit -m "hari-1"
# ... hari-2, hari-3, hari-4, hari-5, lalu pada ujian: uas-live
```
