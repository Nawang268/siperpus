package siperpus.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.event.KeyEvent;
import java.io.File;
import java.io.IOException;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperPrintManager;
import siperpus.service.LaporanService;
import siperpus.util.Berkas;
import siperpus.util.Pesan;
import siperpus.util.Tampilan;

/**
 * Jendela pratinjau laporan. Murni untuk MELIHAT: halaman hanya digambar di layar, tidak ada yang dikirim ke printer.
 * Mencetak atau menyimpan PDF hanya terjadi bila pengguna menekan tombolnya sendiri di bagian bawah jendela.
 */
public class PratinjauLaporan extends JFrame {
    private static final float ZOOM_MIN = 0.5f;
    private static final float ZOOM_MAKS = 3.0f;

    private final JasperPrint print;
    private final String judul;
    private final int jumlahHalaman;
    private int halamanAktif = 0;
    private float zoom = 1.3f;

    private final JLabel gambar = new JLabel();
    private final JLabel lblHalaman = new JLabel();
    private final JLabel lblZoom = new JLabel();
    private final JButton btnSebelum = Tampilan.tombol("\u25C0", this::halamanSebelum);
    private final JButton btnBerikut = Tampilan.tombol("\u25B6", this::halamanBerikut);
    private final JScrollPane scroll;

    public PratinjauLaporan(String judul, JasperPrint print) throws JRException {
        if (print.getPages().isEmpty()) {
            throw new JRException("Laporan tidak memiliki halaman untuk ditampilkan");
        }
        this.print = print;
        this.judul = judul;
        this.jumlahHalaman = print.getPages().size();

        setTitle("Pratinjau - " + judul);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(860, 760);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(Tampilan.header("Pratinjau: " + judul, "Hanya untuk dilihat. Belum ada yang dicetak atau disimpan."),
                BorderLayout.NORTH);

        // ---- area halaman (kertas di tengah, latar abu-abu) ----
        gambar.setBorder(BorderFactory.createLineBorder(new Color(0x9AA5B1)));
        JPanel latar = new JPanel(new GridBagLayout());
        latar.setOpaque(true);
        latar.setBackground(new Color(0xDDE2E8));
        latar.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        latar.add(gambar);
        scroll = new JScrollPane(latar);
        scroll.getVerticalScrollBar().setUnitIncrement(24);
        scroll.setBorder(BorderFactory.createEmptyBorder());

        JPanel tengah = new JPanel(new BorderLayout());
        tengah.add(alatTampilan(), BorderLayout.NORTH);
        tengah.add(scroll, BorderLayout.CENTER);
        add(tengah, BorderLayout.CENTER);

        add(barisBawah(), BorderLayout.SOUTH);

        // tombol Esc menutup jendela pratinjau
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);

        gambarUlang();
    }

    /** Baris alat: pindah halaman dan zoom. Tidak ada tombol cetak di sini. */
    private JPanel alatTampilan() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0xC9D1DA)),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));

        JPanel kiri = Tampilan.sebaris(btnSebelum, lblHalaman, btnBerikut);
        JPanel kanan = Tampilan.sebaris(
                Tampilan.tombol("\u2212", () -> ubahZoom(zoom - 0.2f)), lblZoom,
                Tampilan.tombol("+", () -> ubahZoom(zoom + 0.2f)),
                Tampilan.tombol("Pas Lebar", this::pasLebar));
        p.add(kiri, BorderLayout.WEST);
        p.add(kanan, BorderLayout.EAST);
        return p;
    }

    /** Baris bawah: pernyataan "hanya pratinjau" + tombol Simpan PDF / Cetak / Tutup yang terpisah dan sadar. */
    private JPanel barisBawah() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0xC9D1DA)),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        p.add(Tampilan.catatan("Tekan Esc untuk menutup."), BorderLayout.WEST);
        p.add(Tampilan.tombolKanan(
                Tampilan.tombol("Simpan PDF...", this::simpanPdf),
                Tampilan.tombol("Cetak...", this::cetak),
                Tampilan.utama("Tutup", this::dispose)), BorderLayout.EAST);
        return p;
    }

    // ------------------------------ tampilan ------------------------------
    private void gambarUlang() {
        try {
            Image img = JasperPrintManager.printPageToImage(print, halamanAktif, zoom);
            gambar.setIcon(new ImageIcon(img));
        } catch (JRException ex) {
            Pesan.error(this, ex);
        }
        lblHalaman.setText("Halaman " + (halamanAktif + 1) + " dari " + jumlahHalaman);
        lblZoom.setText(Math.round(zoom * 100) + "%");
        btnSebelum.setEnabled(halamanAktif > 0);
        btnBerikut.setEnabled(halamanAktif < jumlahHalaman - 1);
        SwingUtilities.invokeLater(() -> scroll.getVerticalScrollBar().setValue(0));
    }

    private void halamanSebelum() {
        if (halamanAktif > 0) {
            halamanAktif--;
            gambarUlang();
        }
    }

    private void halamanBerikut() {
        if (halamanAktif < jumlahHalaman - 1) {
            halamanAktif++;
            gambarUlang();
        }
    }

    private void ubahZoom(float baru) {
        zoom = Math.max(ZOOM_MIN, Math.min(ZOOM_MAKS, baru));
        gambarUlang();
    }

    private void pasLebar() {
        int lebarTersedia = scroll.getViewport().getWidth() - 48;
        if (lebarTersedia > 0 && print.getPageWidth() > 0) {
            ubahZoom(lebarTersedia / (float) print.getPageWidth());
        }
    }

    // ------------------------------ aksi sadar ------------------------------
    private void simpanPdf() {
        File file = Berkas.pilihSimpan(this, judul.replaceAll("[^A-Za-z0-9._-]+", "_") + ".pdf");
        if (file == null) {
            return;
        }
        try {
            new LaporanService().eksporPdf(print, file);
            Berkas.setelahSimpan(this, file);
        } catch (JRException | IOException ex) {
            Pesan.error(this, ex);
        }
    }

    /** Mencetak hanya setelah konfirmasi, dan selalu lewat dialog pilih printer (tidak langsung terkirim). */
    private void cetak() {
        if (!Pesan.konfirmasi(this, "Cetak laporan ini?\nDialog pilihan printer akan ditampilkan lebih dulu.")) {
            return;
        }
        new Thread(() -> {
            try {
                JasperPrintManager.printReport(print, true);
            } catch (JRException ex) {
                SwingUtilities.invokeLater(() -> Pesan.error(this, ex));
            }
        }, "cetak-laporan").start();
    }
}
