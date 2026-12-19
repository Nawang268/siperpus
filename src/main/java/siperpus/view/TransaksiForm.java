package siperpus.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperPrint;
import siperpus.dao.KoleksiDao;
import siperpus.dao.AnggotaDao;
import siperpus.dao.PeminjamanDao;
import siperpus.model.Koleksi;
import siperpus.model.Anggota;
import siperpus.model.DetailPeminjaman;
import siperpus.model.Peminjaman;
import siperpus.service.LaporanService;
import siperpus.service.PeminjamanService;
import siperpus.util.Format;
import siperpus.util.Pesan;
import siperpus.util.Sesi;
import siperpus.util.Tabel;
import siperpus.util.Tampilan;

/** Form transaksi master-detail: peminjaman (header + banyak koleksi) dan pengembalian. */
public class TransaksiForm extends JFrame {
    private final AnggotaDao anggotaDao = new AnggotaDao();
    private final KoleksiDao koleksiDao = new KoleksiDao();
    private final PeminjamanDao peminjamanDao = new PeminjamanDao();
    private final PeminjamanService service = new PeminjamanService();
    private final LaporanService laporan = new LaporanService();

    private final JComboBox<Anggota> cmbAnggota = new JComboBox<>();
    private final JTextField txtTanggal = new JTextField(LocalDate.now().toString(), 10);
    private final JComboBox<Koleksi> cmbKoleksi = new JComboBox<>();
    private final JSpinner spnJumlah = new JSpinner(new SpinnerNumberModel(1, 1, 99, 1));
    private final DefaultTableModel modelItem = Tabel.model("Kode", "Judul Koleksi", "Jumlah");
    private final JTable tabelItem = Tabel.buat(modelItem);
    private final List<DetailPeminjaman> keranjang = new ArrayList<>();

    private final DefaultTableModel modelPinjam =
            Tabel.model("No Transaksi", "Tanggal", "Peminjam", "Jatuh Tempo", "Status", "Total Unit", "Total Denda");
    private final JTable tabelPinjam = Tabel.buat(modelPinjam);
    private final JTextField txtTglKembali = new JTextField(LocalDate.now().toString(), 10);
    private final JLabel lblTotalItem = Tampilan.catatan("Daftar masih kosong. Pilih koleksi lalu tekan Tambah.");
    private List<Peminjaman> daftarPinjam = new ArrayList<>();

    public TransaksiForm() {
        setTitle("Transaksi Peminjaman");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(900, 640);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(Tampilan.header("Transaksi Peminjaman",
                "Tab pertama untuk mencatat peminjaman baru, tab kedua untuk pengembalian dan bukti."),
                BorderLayout.NORTH);

        cmbAnggota.setPreferredSize(new Dimension(280, cmbAnggota.getPreferredSize().height));
        cmbKoleksi.setPreferredSize(new Dimension(320, cmbKoleksi.getPreferredSize().height));
        Tabel.lebar(tabelItem, 90, 400, 80);
        Tabel.lebar(tabelPinjam, 130, 90, 180, 90, 90, 80, 100);

        JTabbedPane tab = new JTabbedPane();
        tab.addTab("Peminjaman Baru", panelPeminjamanBaru());
        tab.addTab("Daftar Transaksi & Pengembalian", panelDaftar());
        JPanel isi = Tampilan.tepi(new JPanel(new BorderLayout()), 14, 18, 14, 18);
        isi.add(tab, BorderLayout.CENTER);
        add(isi, BorderLayout.CENTER);

        muatSemua();
    }

    /** Alur tiga langkah: (1) peminjam, (2) tambah koleksi ke daftar, (3) simpan. */
    private JPanel panelPeminjamanBaru() {
        JPanel langkah1 = Tampilan.kartu("1. Siapa yang meminjam?",
                Tampilan.sebaris("Anggota", cmbAnggota, "Tanggal pinjam", txtTanggal));
        JPanel langkah2 = Tampilan.kartu("2. Koleksi apa yang dipinjam?",
                Tampilan.sebaris("Koleksi", cmbKoleksi, "Jumlah", spnJumlah,
                        Tampilan.tombol("Tambah ke Daftar", this::tambahItem)));

        JPanel atas = new JPanel(new GridLayout(2, 1, 0, 8));
        atas.add(langkah1);
        atas.add(langkah2);

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(lblTotalItem, BorderLayout.WEST);
        bawah.add(Tampilan.tombolKanan(
                Tampilan.tombol("Hapus Item Terpilih", this::hapusItem),
                Tampilan.utama("Simpan Peminjaman", this::simpanPeminjaman)), BorderLayout.EAST);

        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        p.add(atas, BorderLayout.NORTH);
        p.add(Tampilan.kartu("Daftar koleksi yang akan dipinjam", new JScrollPane(tabelItem)), BorderLayout.CENTER);
        p.add(bawah, BorderLayout.SOUTH);
        return p;
    }

    /** Semua transaksi; pilih satu baris lalu pilih aksinya di bawah. */
    private JPanel panelDaftar() {
        JPanel kiri = Tampilan.sebaris("Tanggal kembali", txtTglKembali,
                Tampilan.utama("Kembalikan", this::kembalikan));
        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(kiri, BorderLayout.WEST);
        bawah.add(Tampilan.tombolKanan(
                Tampilan.tombol("Pratinjau Bukti", this::cetakBukti),
                Tampilan.tombol("Refresh", this::muatSemua)), BorderLayout.EAST);

        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        p.add(Tampilan.catatan("Pilih satu transaksi pada tabel, lalu tekan aksi yang diinginkan di bawah."),
                BorderLayout.NORTH);
        p.add(Tampilan.tabelKartu(tabelPinjam), BorderLayout.CENTER);
        p.add(bawah, BorderLayout.SOUTH);
        return p;
    }

    private JButton aksi(String teks, Runnable r) {
        JButton b = new JButton(teks);
        b.addActionListener(e -> r.run());
        return b;
    }

    /** Memuat ulang combo anggota/koleksi (stok terbaru) dan daftar transaksi. */
    private void muatSemua() {
        try {
            cmbAnggota.removeAllItems();
            for (Anggota a : anggotaDao.cariSemua()) {
                cmbAnggota.addItem(a);
            }
            cmbKoleksi.removeAllItems();
            for (Koleksi a : koleksiDao.cariSemua()) {
                cmbKoleksi.addItem(a);
            }
            daftarPinjam = peminjamanDao.cariSemua();
            modelPinjam.setRowCount(0);
            for (Peminjaman p : daftarPinjam) {
                modelPinjam.addRow(new Object[]{p.getNo(), p.getTanggal(), p.getAnggota().getNama(),
                    p.getJatuhTempo(), p.getStatus(), p.getTotalUnit(), Format.rupiah(p.getTotalDenda())});
            }
        } catch (SQLException ex) {
            Pesan.error(this, ex);
        }
    }

    private void tambahItem() {
        Koleksi koleksi = (Koleksi) cmbKoleksi.getSelectedItem();
        if (koleksi == null) {
            Pesan.peringatan(this, "Pilih koleksi terlebih dahulu");
            return;
        }
        try {
            int jumlah = (Integer) spnJumlah.getValue();
            for (DetailPeminjaman d : keranjang) {          // koleksi yang sama digabung
                if (d.getKoleksi().getKode().equals(koleksi.getKode())) {
                    d.setJumlah(d.getJumlah() + jumlah);
                    tampilkanKeranjang();
                    return;
                }
            }
            keranjang.add(new DetailPeminjaman(koleksi, jumlah));
            tampilkanKeranjang();
        } catch (IllegalArgumentException ex) {
            Pesan.peringatan(this, ex.getMessage());
        }
    }

    private void hapusItem() {
        int baris = tabelItem.getSelectedRow();
        if (baris < 0) {
            Pesan.peringatan(this, "Pilih item pada daftar koleksi");
            return;
        }
        keranjang.remove(baris);
        tampilkanKeranjang();
    }

    private void tampilkanKeranjang() {
        modelItem.setRowCount(0);
        int eksemplar = 0;
        for (DetailPeminjaman d : keranjang) {
            modelItem.addRow(new Object[]{d.getKoleksi().getKode(), d.getKoleksi().getJudul(), d.getJumlah()});
            eksemplar += d.getJumlah();
        }
        lblTotalItem.setText(keranjang.isEmpty()
                ? "Daftar masih kosong. Pilih koleksi lalu tekan Tambah."
                : keranjang.size() + " judul  \u00B7  " + eksemplar + " eksemplar");
    }

    private void simpanPeminjaman() {
        try {
            Anggota anggota = (Anggota) cmbAnggota.getSelectedItem();
            LocalDate tanggal = Format.parseTanggal(txtTanggal.getText(), "Tanggal peminjaman");
            Peminjaman p = service.pinjam(anggota, Sesi.getPetugas(), tanggal, new ArrayList<>(keranjang));
            Pesan.info(this, "Peminjaman " + p.getNo() + " tersimpan.\nJatuh tempo: " + p.getJatuhTempo());
            keranjang.clear();
            tampilkanKeranjang();
            muatSemua();
        } catch (IllegalArgumentException ex) {
            Pesan.peringatan(this, ex.getMessage());
        } catch (SQLException ex) {
            Pesan.error(this, ex);
        }
    }

    private String noTerpilih() {
        int baris = tabelPinjam.getSelectedRow();
        return baris < 0 ? null : (String) modelPinjam.getValueAt(baris, 0);
    }

    private void kembalikan() {
        String no = noTerpilih();
        if (no == null) {
            Pesan.peringatan(this, "Pilih transaksi pada daftar terlebih dahulu");
            return;
        }
        try {
            LocalDate tgl = Format.parseTanggal(txtTglKembali.getText(), "Tanggal kembali");
            Peminjaman p = service.kembalikan(no, tgl);
            Pesan.info(this, "Transaksi " + no + " dikembalikan.\nTotal denda: " + Format.rupiah(p.getTotalDenda()));
            muatSemua();
        } catch (IllegalArgumentException ex) {
            Pesan.peringatan(this, ex.getMessage());
        } catch (SQLException ex) {
            Pesan.error(this, ex);
        }
    }

    private void cetakBukti() {
        String no = noTerpilih();
        if (no == null) {
            Pesan.peringatan(this, "Pilih transaksi pada daftar terlebih dahulu");
            return;
        }
        try {
            JasperPrint print = laporan.buktiPeminjaman(no);
            new PratinjauLaporan("Bukti Peminjaman " + no, print).setVisible(true);
        } catch (IllegalArgumentException ex) {
            Pesan.peringatan(this, ex.getMessage());
        } catch (SQLException | JRException ex) {
            Pesan.error(this, ex);
        }
    }
}
