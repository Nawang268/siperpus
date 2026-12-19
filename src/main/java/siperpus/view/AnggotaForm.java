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
import siperpus.dao.AnggotaDao;
import siperpus.model.Anggota;
import siperpus.model.Dosen;
import siperpus.model.Mahasiswa;
import siperpus.util.Pesan;
import siperpus.util.Tabel;
import siperpus.util.Tampilan;

/** CRUD master Anggota (D3). Form hanya mengurus tampilan; akses data lewat AnggotaDao. */
public class AnggotaForm extends JFrame {
    private final AnggotaDao dao = new AnggotaDao();
    private final DefaultTableModel model = Tabel.model("ID", "Nama", "No HP", "Jenis", "NIM/NIDN", "Prodi/Unit");
    private final JTable tabel = Tabel.buat(model);
    private final JTextField txtCari = new JTextField(18);
    private final JComboBox<String> cmbFilter = new JComboBox<>(new String[]{"SEMUA", "MAHASISWA", "DOSEN"});
    private final JTextField txtNama = new JTextField();
    private final JTextField txtHp = new JTextField();
    private final JComboBox<String> cmbJenis = new JComboBox<>(new String[]{"MAHASISWA", "DOSEN"});
    private final JTextField txtInduk = new JTextField();
    private final JTextField txtProdi = new JTextField();
    private List<Anggota> data = new ArrayList<>();

    public AnggotaForm() {
        setTitle("Data Anggota");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1120, 680);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        add(Tampilan.header("Data Anggota",
                "Cari anggota di tabel. Pilih satu baris untuk mengubah atau menghapusnya."), BorderLayout.NORTH);

        // ---- kiri: pencarian + tabel ----
        JPanel cari = Tampilan.sebaris("Cari", txtCari, cmbFilter,
                Tampilan.tombol("Cari", this::muat),
                Tampilan.tombol("Tampilkan Semua", () -> {
                    txtCari.setText("");
                    cmbFilter.setSelectedIndex(0);
                    muat();
                }));
        txtCari.setToolTipText("Nama, NIM, atau NIDN");

        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                isiFormDariTabel();
            }
        });
        Tabel.lebar(tabel, 50, 190, 140, 130, 130, 180);

        JPanel kiri = new JPanel(new BorderLayout(0, 8));
        kiri.add(cari, BorderLayout.NORTH);
        kiri.add(Tampilan.tabelKartu(tabel), BorderLayout.CENTER);

        // ---- kanan: formulir ----
        JPanel form = Tampilan.formulir(
                "Nama", txtNama,
                "No HP", txtHp,
                "Jenis", cmbJenis,
                "NIM / NIDN", txtInduk,
                "Program Studi / Unit", txtProdi);
        JPanel tombol = Tampilan.grid(
                Tampilan.utama("Tambah Baru", this::simpan),
                Tampilan.tombol("Ubah Data", this::ubah),
                Tampilan.tombol("Hapus", this::hapus),
                Tampilan.tombol("Kosongkan Form", this::bersihkan));

        JPanel isi = Tampilan.tepi(new JPanel(new BorderLayout(16, 0)), 18, 22, 14, 22);
        isi.add(kiri, BorderLayout.CENTER);
        isi.add(Tampilan.samping("Data anggota", form, tombol, 330), BorderLayout.EAST);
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
            for (Anggota a : data) {
                model.addRow(new Object[]{a.getId(), a.getNama(), a.getNoHp(), a.getJenis(),
                    a.getNomorInduk(), a.getProdiUnit()});
            }
        } catch (SQLException ex) {
            Pesan.error(this, ex);
        }
    }

    private void isiFormDariTabel() {
        int baris = tabel.getSelectedRow();
        if (baris < 0 || baris >= data.size()) {
            return;
        }
        Anggota a = data.get(baris);
        txtNama.setText(a.getNama());
        txtHp.setText(a.getNoHp());
        cmbJenis.setSelectedItem(a.getJenis());
        txtInduk.setText(a.getNomorInduk());
        txtProdi.setText(a.getProdiUnit());
    }

    /** Membaca form menjadi objek Anggota; setter model menolak nilai tidak sah. */
    private Anggota bacaForm(int id) {
        Anggota a = "DOSEN".equals(cmbJenis.getSelectedItem()) ? new Dosen() : new Mahasiswa();
        a.setId(id);
        a.setNama(txtNama.getText());
        a.setNoHp(txtHp.getText());
        a.setNomorInduk(txtInduk.getText());
        a.setProdiUnit(txtProdi.getText());
        return a;
    }

    private Anggota terpilih() {
        int baris = tabel.getSelectedRow();
        if (baris < 0 || baris >= data.size()) {
            return null;
        }
        return data.get(baris);
    }

    private void simpan() {
        try {
            Anggota a = bacaForm(0);
            if (dao.existsNomorInduk(a.getNomorInduk(), 0)) {
                Pesan.peringatan(this, "NIM/NIDN " + a.getNomorInduk() + " sudah terdaftar");
                return;
            }
            dao.simpan(a);
            Pesan.info(this, "Data anggota berhasil disimpan");
            bersihkan();
            muat();
        } catch (IllegalArgumentException ex) {
            Pesan.peringatan(this, ex.getMessage());
        } catch (SQLException ex) {
            Pesan.error(this, ex);
        }
    }

    private void ubah() {
        Anggota dipilih = terpilih();
        if (dipilih == null) {
            Pesan.peringatan(this, "Pilih data pada tabel terlebih dahulu");
            return;
        }
        try {
            Anggota a = bacaForm(dipilih.getId());
            if (dao.existsNomorInduk(a.getNomorInduk(), a.getId())) {
                Pesan.peringatan(this, "NIM/NIDN " + a.getNomorInduk() + " sudah dipakai anggota lain");
                return;
            }
            dao.ubah(a);
            Pesan.info(this, "Data anggota berhasil diubah");
            muat();
        } catch (IllegalArgumentException ex) {
            Pesan.peringatan(this, ex.getMessage());
        } catch (SQLException ex) {
            Pesan.error(this, ex);
        }
    }

    private void hapus() {
        Anggota dipilih = terpilih();
        if (dipilih == null) {
            Pesan.peringatan(this, "Pilih data pada tabel terlebih dahulu");
            return;
        }
        if (!Pesan.konfirmasi(this, "Hapus anggota " + dipilih.getNama() + "?")) {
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
        txtNama.setText("");
        txtHp.setText("");
        txtInduk.setText("");
        txtProdi.setText("");
        cmbJenis.setSelectedIndex(0);
        tabel.clearSelection();
    }
}
