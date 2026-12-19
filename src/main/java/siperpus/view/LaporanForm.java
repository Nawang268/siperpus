package siperpus.view;

import java.awt.BorderLayout;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperPrint;
import siperpus.dao.PeminjamanDao;
import siperpus.model.Peminjaman;
import siperpus.model.RekapAnggota;
import siperpus.service.LaporanService;
import siperpus.util.Berkas;
import siperpus.util.Format;
import siperpus.util.Pesan;
import siperpus.util.Tabel;
import siperpus.util.Tampilan;

/**
 * Laporan JasperReports: L1 (bukti peminjaman) dan L2 (rekap per periode).
 * Tombol Pratinjau hanya membuka jendela untuk melihat laporan; PDF baru dibuat bila "Simpan PDF" ditekan.
 */
public class LaporanForm extends JFrame {
    private final LaporanService service = new LaporanService();
    private final PeminjamanDao peminjamanDao = new PeminjamanDao();

    private final JComboBox<String> cmbNo = new JComboBox<>();
    private final JTextField txtAwal = new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 10);
    private final JTextField txtAkhir = new JTextField(LocalDate.now().toString(), 10);
    private final DefaultTableModel model =
            Tabel.model("No", "Nama", "Jenis", "Jumlah Pinjam", "Total Eksemplar", "Total Denda");
    private final JTable tabel = Tabel.buat(model);
    private final JLabel lblRingkasan = Tampilan.catatan("Tekan Tampilkan untuk melihat hasil rekap di tabel ini.");

    public LaporanForm() {
        setTitle("Laporan");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(900, 640);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(Tampilan.header("Laporan", "Pilih jenis laporan, lalu tekan Pratinjau untuk melihatnya. Tidak ada yang tercetak otomatis."),
                BorderLayout.NORTH);

        cmbNo.setEditable(true);
        Tabel.lebar(tabel, 50, 260, 120, 130, 140, 130);

        JTabbedPane tab = new JTabbedPane();
        tab.addTab("Bukti Peminjaman", panelBukti());
        tab.addTab("Rekap per Periode", panelRekap());
        tab.addChangeListener(e -> muatNomor());
        JPanel isi = Tampilan.tepi(new JPanel(new BorderLayout()), 14, 18, 14, 18);
        isi.add(tab, BorderLayout.CENTER);
        add(isi, BorderLayout.CENTER);

        muatNomor();
    }

    // ------------------------------- tampilan -------------------------------
    private JPanel panelBukti() {
        JPanel isi = new JPanel(new BorderLayout(0, 4));
        isi.add(Tampilan.formulir("Nomor transaksi", cmbNo), BorderLayout.CENTER);
        isi.add(Tampilan.catatan("Pilih dari daftar, atau ketik nomornya langsung."), BorderLayout.SOUTH);

        JPanel tombol = Tampilan.tombolKanan(
                Tampilan.tombol("Simpan PDF...", this::simpanBukti),
                Tampilan.utama("Pratinjau", this::pratinjauBukti));

        JPanel kartu = Tampilan.kartu("Bukti peminjaman per transaksi", isi);
        JPanel atas = new JPanel(new BorderLayout(0, 10));
        atas.add(kartu, BorderLayout.NORTH);
        atas.add(tombol, BorderLayout.CENTER);

        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        p.add(Tampilan.lebar(atas, 460), BorderLayout.WEST);
        return p;
    }

    private JPanel panelRekap() {
        JPanel filter = Tampilan.sebaris("Dari", txtAwal, "sampai", txtAkhir,
                Tampilan.tombol("Tampilkan", this::tampilkanRekap),
                Tampilan.catatan("format yyyy-MM-dd"));

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(lblRingkasan, BorderLayout.WEST);
        bawah.add(Tampilan.tombolKanan(
                Tampilan.tombol("Simpan PDF...", this::simpanRekap),
                Tampilan.utama("Pratinjau", this::pratinjauRekap)), BorderLayout.EAST);

        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        p.add(Tampilan.kartu("Periode peminjaman", filter), BorderLayout.NORTH);
        p.add(Tampilan.tabelKartu(tabel), BorderLayout.CENTER);
        p.add(bawah, BorderLayout.SOUTH);
        return p;
    }

    /** Mengisi daftar nomor transaksi tanpa menghapus nomor yang sedang diketik. */
    private void muatNomor() {
        try {
            String lama = noDipilih();
            cmbNo.removeAllItems();
            for (Peminjaman p : peminjamanDao.cariSemua()) {
                cmbNo.addItem(p.getNo());
            }
            if (!lama.isEmpty()) {
                cmbNo.setSelectedItem(lama);
            }
        } catch (SQLException ex) {
            Pesan.error(this, ex);
        }
    }

    private String noDipilih() {
        Object o = cmbNo.getEditor().getItem();
        return o == null ? "" : o.toString().trim();
    }

    // ------------------------------- L1 -------------------------------
    private void pratinjauBukti() {
        try {
            String no = noDipilih();
            JasperPrint print = service.buktiPeminjaman(no);
            new PratinjauLaporan("Bukti Peminjaman " + no, print).setVisible(true);
        } catch (IllegalArgumentException ex) {
            Pesan.peringatan(this, ex.getMessage());
        } catch (SQLException | JRException ex) {
            Pesan.error(this, ex);
        }
    }

    private void simpanBukti() {
        try {
            String no = noDipilih();
            JasperPrint print = service.buktiPeminjaman(no);
            File file = Berkas.pilihSimpan(this, "bukti_" + no + ".pdf");
            if (file == null) {
                return;
            }
            service.eksporPdf(print, file);
            Berkas.setelahSimpan(this, file);
        } catch (IllegalArgumentException ex) {
            Pesan.peringatan(this, ex.getMessage());
        } catch (SQLException | JRException | IOException ex) {
            Pesan.error(this, ex);
        }
    }

    // ------------------------------- L2 -------------------------------
    private List<RekapAnggota> ambilRekap(LocalDate awal, LocalDate akhir) throws SQLException {
        return service.rekap(awal, akhir);
    }

    private void tampilkanRekap() {
        try {
            LocalDate awal = Format.parseTanggal(txtAwal.getText(), "Tanggal awal");
            LocalDate akhir = Format.parseTanggal(txtAkhir.getText(), "Tanggal akhir");
            List<RekapAnggota> hasil = ambilRekap(awal, akhir);
            model.setRowCount(0);
            int no = 1;
            int unit = 0;
            int denda = 0;
            for (RekapAnggota r : hasil) {
                model.addRow(new Object[]{no++, r.nama(), r.jenis(), r.jumlahPinjam(), r.totalUnit(),
                    Format.rupiah(r.totalDenda())});
                unit += r.totalUnit();
                denda += r.totalDenda();
            }
            if (hasil.isEmpty()) {
                lblRingkasan.setText("Tidak ada peminjaman pada periode tersebut.");
            } else {
                lblRingkasan.setText(hasil.size() + " anggota  \u00B7  " + unit + " eksemplar  \u00B7  denda "
                        + Format.rupiah(denda));
            }
        } catch (IllegalArgumentException ex) {
            Pesan.peringatan(this, ex.getMessage());
        } catch (SQLException ex) {
            Pesan.error(this, ex);
        }
    }

    private void pratinjauRekap() {
        try {
            LocalDate awal = Format.parseTanggal(txtAwal.getText(), "Tanggal awal");
            LocalDate akhir = Format.parseTanggal(txtAkhir.getText(), "Tanggal akhir");
            JasperPrint print = service.cetakRekap(awal, akhir, ambilRekap(awal, akhir));
            new PratinjauLaporan("Rekap Peminjaman " + awal + " s.d. " + akhir, print).setVisible(true);
        } catch (IllegalArgumentException ex) {
            Pesan.peringatan(this, ex.getMessage());
        } catch (SQLException | JRException ex) {
            Pesan.error(this, ex);
        }
    }

    private void simpanRekap() {
        try {
            LocalDate awal = Format.parseTanggal(txtAwal.getText(), "Tanggal awal");
            LocalDate akhir = Format.parseTanggal(txtAkhir.getText(), "Tanggal akhir");
            JasperPrint print = service.cetakRekap(awal, akhir, ambilRekap(awal, akhir));
            File file = Berkas.pilihSimpan(this, "rekap_" + awal + "_sd_" + akhir + ".pdf");
            if (file == null) {
                return;
            }
            service.eksporPdf(print, file);
            Berkas.setelahSimpan(this, file);
        } catch (IllegalArgumentException ex) {
            Pesan.peringatan(this, ex.getMessage());
        } catch (SQLException | JRException | IOException ex) {
            Pesan.error(this, ex);
        }
    }
}
