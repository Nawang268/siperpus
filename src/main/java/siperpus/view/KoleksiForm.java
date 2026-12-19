package siperpus.view;

import java.awt.BorderLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import siperpus.dao.KoleksiDao;
import siperpus.model.Buku;
import siperpus.model.Koleksi;
import siperpus.model.Skripsi;
import siperpus.util.Format;
import siperpus.util.Pesan;
import siperpus.util.Tabel;
import siperpus.util.Tampilan;

/** CRUD master Koleksi (D3) dengan validasi, cek kode duplikat, dan pencarian. */
public class KoleksiForm extends JFrame {
    private final KoleksiDao dao = new KoleksiDao();
    private final DefaultTableModel model = Tabel.model("Kode", "Judul", "Pengarang/Penulis", "Stok", "Jenis");
    private final JTable tabel = Tabel.buat(model);
    private final JTextField txtCari = new JTextField(18);
    private final JComboBox<String> cmbFilter = new JComboBox<>(new String[]{"SEMUA", "BUKU", "SKRIPSI"});
    private final JTextField txtKode = new JTextField();
    private final JTextField txtJudul = new JTextField();
    private final JTextField txtPenulis = new JTextField();
    private final JTextField txtStok = new JTextField();
    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[]{"BUKU", "SKRIPSI"});
    private List<Koleksi> data = new ArrayList<>();

    public KoleksiForm() {
        setTitle("Data Koleksi (Buku dan Skripsi)");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1120, 720);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        add(Tampilan.header("Data Koleksi",
                "Cari buku atau skripsi di tabel. Pilih satu baris untuk mengubah atau menghapusnya."),
                BorderLayout.NORTH);

        // ---- kiri: pencarian + tabel ----
        JPanel cari = Tampilan.sebaris("Cari", txtCari, cmbFilter,
                Tampilan.tombol("Cari", this::muat),
                Tampilan.tombol("Tampilkan Semua", () -> {
                    txtCari.setText("");
                    cmbFilter.setSelectedIndex(0);
                    muat();
                }));
        txtCari.setToolTipText("Kode, judul, atau pengarang");

        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariTabel();
            }
        });
        Tabel.lebar(tabel, 90, 280, 170, 70, 110);

        JPanel kiri = new JPanel(new BorderLayout(0, 8));
        kiri.add(cari, BorderLayout.NORTH);
        kiri.add(Tampilan.tabelKartu(tabel), BorderLayout.CENTER);

        // ---- kanan: formulir ----
        JPanel form = Tampilan.formulir(
                "Kode", txtKode,
                "Judul", txtJudul,
                "Pengarang (buku) / Penulis (skripsi)", txtPenulis,
                "Stok (eksemplar)", txtStok,
                "Jenis", cmbJenis);
        JPanel tombol = Tampilan.grid(
                Tampilan.utama("Tambah Baru", this::simpan),
                Tampilan.tombol("Ubah Data", this::ubah),
                Tampilan.tombol("Hapus", this::hapus),
                Tampilan.tombol("Kosongkan Form", this::bersihkan));

        JPanel isi = Tampilan.tepi(new JPanel(new BorderLayout(16, 0)), 18, 22, 14, 22);
        isi.add(kiri, BorderLayout.CENTER);
        isi.add(Tampilan.samping("Data koleksi", form, tombol, 330), BorderLayout.EAST);
        add(isi, BorderLayout.CENTER);

        muat();
    }

    /** Memuat tabel; memakai overloading cari(kata) atau cari(kata, jenis). */
    private void muat() {
        try {
            String kata = txtCari.getText().trim();
            String filter = (String) cmbFilter.getSelectedItem();
            data = "SEMUA".equals(filter) ? dao.cari(kata) : dao.cari(kata, filter);
            model.setRowCount(0);
            for (Koleksi k : data) {
                model.addRow(new Object[]{k.getKode(), k.getJudul(), k.getPenulis(), k.getStok(), k.getJenis()});
            }
        } catch (SQLException ex) {
            Pesan.error(this, ex);
        }
    }

    private void isiFormDariTabel() {
        Koleksi k = terpilih();
        if (k == null) {
            return;
        }
        txtKode.setText(k.getKode());
        txtKode.setEditable(false);          // kode adalah primary key, tidak boleh diubah
        txtJudul.setText(k.getJudul());
        txtPenulis.setText(k.getPenulis());
        txtStok.setText(String.valueOf(k.getStok()));
        cmbJenis.setSelectedItem(k.getJenis());
    }

    private Koleksi terpilih() {
        int baris = tabel.getSelectedRow();
        return (baris < 0 || baris >= data.size()) ? null : data.get(baris);
    }

    /** Membaca form menjadi objek Koleksi; setter model menolak nilai tidak sah. */
    private Koleksi bacaForm() {
        Koleksi k = "BUKU".equals(cmbJenis.getSelectedItem()) ? new Buku() : new Skripsi();
        k.setKode(txtKode.getText());
        k.setJudul(txtJudul.getText());
        k.setPenulis(txtPenulis.getText());
        k.setStok(Format.parseAngka(txtStok.getText(), "Stok"));
        return k;
    }

    private void simpan() {
        try {
            Koleksi k = bacaForm();
            if (dao.existsKode(k.getKode())) {
                Pesan.peringatan(this, "Kode koleksi " + k.getKode() + " sudah dipakai");
                return;
            }
            dao.simpan(k);
            Pesan.info(this, "Data koleksi berhasil disimpan");
            bersihkan();
            muat();
        } catch (IllegalArgumentException ex) {
            Pesan.peringatan(this, ex.getMessage());
        } catch (SQLException ex) {
            Pesan.error(this, ex);
        }
    }

    private void ubah() {
        if (terpilih() == null) {
            Pesan.peringatan(this, "Pilih data pada tabel terlebih dahulu");
            return;
        }
        try {
            dao.ubah(bacaForm());
            Pesan.info(this, "Data koleksi berhasil diubah");
            muat();
        } catch (IllegalArgumentException ex) {
            Pesan.peringatan(this, ex.getMessage());
        } catch (SQLException ex) {
            Pesan.error(this, ex);
        }
    }

    private void hapus() {
        Koleksi dipilih = terpilih();
        if (dipilih == null) {
            Pesan.peringatan(this, "Pilih data pada tabel terlebih dahulu");
            return;
        }
        if (!Pesan.konfirmasi(this, "Hapus koleksi " + dipilih.getJudul() + "?")) {
            return;
        }
        try {
            dao.hapus(dipilih);
            bersihkan();
            muat();
        } catch (SQLException ex) {
            Pesan.error(this, ex);
        }
    }

    private void bersihkan() {
        txtKode.setText("");
        txtKode.setEditable(true);
        txtJudul.setText("");
        txtPenulis.setText("");
        txtStok.setText("");
        cmbJenis.setSelectedIndex(0);
        tabel.clearSelection();
    }
}
