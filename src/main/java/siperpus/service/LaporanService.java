package siperpus.service;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRParameter;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import siperpus.dao.PeminjamanDao;
import siperpus.model.DetailPeminjaman;
import siperpus.model.Peminjaman;
import siperpus.model.RekapAnggota;
import siperpus.model.RekapKoleksi;

/**
 * Laporan dengan JasperReports. Template ada di src/main/resources/reports/*.jrxml
 * (dapat diedit dengan Jaspersoft Studio). JRXML dikompilasi saat pertama dipakai,
 * diisi dengan data dari DAO, lalu dapat dipratinjau (PratinjauLaporan), dicetak, atau diekspor PDF.
 *   L1 = bukti_peminjaman.jrxml, L2 = rekap_periode.jrxml (per anggota) / rekap_koleksi.jrxml (per koleksi)
 */
public class LaporanService {
    private static final Locale INDONESIA = Locale.forLanguageTag("id-ID");
    private static final Map<String, JasperReport> TEMPLATE = new HashMap<>();

    private final PeminjamanDao peminjamanDao = new PeminjamanDao();

    /** L1: bukti peminjaman per nomor transaksi (header + detail). */
    public JasperPrint buktiPeminjaman(String no) throws SQLException, JRException {
        Peminjaman p = peminjamanDao.cariByNo(no == null ? "" : no.trim());
        if (p == null) {
            throw new IllegalArgumentException("Transaksi dengan nomor '" + no + "' tidak ditemukan");
        }
        Map<String, Object> param = parameterDasar();
        param.put("NO", p.getNo());
        param.put("TANGGAL", p.getTanggal().toString());
        param.put("JATUH_TEMPO", p.getJatuhTempo().toString());
        param.put("PEMINJAM", p.getAnggota().getNama() + " (" + p.getAnggota().getJenis() + ")");
        param.put("LABEL_INDUK", p.getAnggota().getJenis().equals("DOSEN") ? "NIDN" : "NIM");
        param.put("NOMOR_INDUK", p.getAnggota().getNomorInduk());
        param.put("PETUGAS", p.getPetugas().getNama());
        param.put("STATUS", p.getStatus().name());
        param.put("TOTAL_UNIT", p.getTotalUnit());
        param.put("TOTAL_DENDA", p.getTotalDenda());

        List<Map<String, ?>> baris = new ArrayList<>();
        int urut = 1;
        for (DetailPeminjaman d : p.getDetails()) {
            Map<String, Object> b = new HashMap<>();
            b.put("nomor", urut++);
            b.put("kode", d.getKoleksi().getKode());
            b.put("judul", d.getKoleksi().getJudul());
            b.put("jenis", d.getKoleksi().getJenis());
            b.put("jumlah", d.getJumlah());
            b.put("tglKembali", d.getTglKembali() == null ? "-" : d.getTglKembali().toString());
            b.put("denda", d.getDenda());
            baris.add(b);
        }
        return JasperFillManager.fillReport(muatTemplate("bukti_peminjaman"), param, new JRMapCollectionDataSource(baris));
    }

    /** L2: ambil data rekap (JOIN 3 tabel + agregasi) untuk periode tertentu. */
    public List<RekapAnggota> rekap(LocalDate awal, LocalDate akhir) throws SQLException {
        if (awal == null || akhir == null) throw new IllegalArgumentException("Tanggal awal dan akhir harus diisi");
        if (akhir.isBefore(awal)) throw new IllegalArgumentException("Tanggal akhir tidak boleh sebelum tanggal awal");
        return peminjamanDao.rekapPerAnggota(awal, akhir);
    }

    /** L2: mengisi template rekap dengan data hasil rekap(). */
    public JasperPrint cetakRekap(LocalDate awal, LocalDate akhir, List<RekapAnggota> data) throws JRException {
        Map<String, Object> param = parameterDasar();
        param.put("PERIODE", awal + " s.d. " + akhir);

        List<Map<String, ?>> baris = new ArrayList<>();
        int urut = 1;
        for (RekapAnggota r : data) {
            Map<String, Object> b = new HashMap<>();
            b.put("nomor", urut++);
            b.put("nama", r.nama());
            b.put("jenis", r.jenis());
            b.put("jumlahPinjam", r.jumlahPinjam());
            b.put("totalUnit", r.totalUnit());
            b.put("totalDenda", r.totalDenda());
            baris.add(b);
        }
        return JasperFillManager.fillReport(muatTemplate("rekap_periode"), param, new JRMapCollectionDataSource(baris));
    }

    /** L2 (mode Per Koleksi): ambil data rekap per judul koleksi untuk periode tertentu. */
    public List<RekapKoleksi> rekapKoleksi(LocalDate awal, LocalDate akhir) throws SQLException {
        if (awal == null || akhir == null) throw new IllegalArgumentException("Tanggal awal dan akhir harus diisi");
        if (akhir.isBefore(awal)) throw new IllegalArgumentException("Tanggal akhir tidak boleh sebelum tanggal awal");
        return peminjamanDao.rekapPerKoleksi(awal, akhir);
    }

    /** L2 (mode Per Koleksi): mengisi template rekap_koleksi dengan data hasil rekapKoleksi(). */
    public JasperPrint cetakRekapKoleksi(LocalDate awal, LocalDate akhir, List<RekapKoleksi> data) throws JRException {
        Map<String, Object> param = parameterDasar();
        param.put("PERIODE", awal + " s.d. " + akhir);

        List<Map<String, ?>> baris = new ArrayList<>();
        int urut = 1;
        for (RekapKoleksi r : data) {
            Map<String, Object> b = new HashMap<>();
            b.put("nomor", urut++);
            b.put("kode", r.kode());
            b.put("judul", r.judul());
            b.put("jenis", r.jenis());
            b.put("jumlahPeminjam", r.jumlahPeminjam());
            b.put("totalUnit", r.totalUnit());
            b.put("masihDipinjam", r.masihDipinjam());
            b.put("totalDenda", r.totalDenda());
            baris.add(b);
        }
        return JasperFillManager.fillReport(muatTemplate("rekap_koleksi"), param, new JRMapCollectionDataSource(baris));
    }

    /** Ekspor hasil laporan ke file PDF pada lokasi yang dipilih pengguna. */
    public void eksporPdf(JasperPrint print, File tujuan) throws JRException, IOException {
        File folder = tujuan.getAbsoluteFile().getParentFile();
        if (folder != null && !folder.exists() && !folder.mkdirs()) {
            throw new IOException("Tidak dapat membuat folder " + folder);
        }
        JasperExportManager.exportReportToPdfFile(print, tujuan.getPath());
    }

    /** Ekspor hasil laporan ke file PDF di folder laporan/. */
    public File eksporPdf(JasperPrint print, String namaFile) throws JRException, IOException {
        File folder = new File("laporan");
        if (!folder.exists() && !folder.mkdirs()) {
            throw new IOException("Tidak dapat membuat folder laporan");
        }
        File file = new File(folder, namaFile);
        JasperExportManager.exportReportToPdfFile(print, file.getPath());
        return file;
    }

    // ----------------------------- helper -----------------------------
    private Map<String, Object> parameterDasar() {
        Map<String, Object> param = new HashMap<>();
        param.put(JRParameter.REPORT_LOCALE, INDONESIA);   // format angka: Rp31.000
        return param;
    }

    /** Mengompilasi JRXML dari classpath sekali saja, lalu disimpan di cache. */
    private static synchronized JasperReport muatTemplate(String nama) throws JRException {
        JasperReport report = TEMPLATE.get(nama);
        if (report == null) {
            try (InputStream in = LaporanService.class.getResourceAsStream("/reports/" + nama + ".jrxml")) {
                if (in == null) {
                    throw new JRException("Template reports/" + nama + ".jrxml tidak ditemukan");
                }
                report = JasperCompileManager.compileReport(in);
            } catch (IOException e) {
                throw new JRException("Gagal membaca template " + nama, e);
            }
            TEMPLATE.put(nama, report);
        }
        return report;
    }
}
