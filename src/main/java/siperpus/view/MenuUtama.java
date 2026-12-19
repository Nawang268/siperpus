package siperpus.view;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import siperpus.dao.AnggotaDao;
import siperpus.dao.KoleksiDao;
import siperpus.dao.PeminjamanDao;
import siperpus.model.Peminjaman;
import siperpus.util.Ikon;
import siperpus.util.Sesi;
import siperpus.util.Tampilan;
import siperpus.util.Tema;

/** Menu utama: ringkasan angka di atas, empat kartu besar menuju form, dan satu tombol keluar. */
public class MenuUtama extends JFrame {

    public MenuUtama() {
        setTitle("SiperPus - Menu Utama");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(820, 610);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(Tampilan.header("Halo, " + Sesi.getPetugas().getNama(),
                "SiperPus \u2022 Sistem Peminjaman Koleksi Perpustakaan Prodi"), BorderLayout.NORTH);

        // ---- ringkasan angka ----
        JPanel ringkas = new JPanel(new GridLayout(1, 3, 16, 0));
        String[] angka = hitungRingkasan();
        ringkas.add(statistik("Anggota terdaftar", angka[0], new Color(0x4F46E5)));
        ringkas.add(statistik("Judul koleksi", angka[1], new Color(0x0284C7)));
        ringkas.add(statistik("Sedang dipinjam", angka[2], new Color(0xD97706)));

        // ---- kartu menu ----
        JPanel menu = new JPanel(new GridLayout(2, 2, 16, 16));
        menu.add(new KartuMenu("anggota", "Data Anggota", "Kelola mahasiswa dan dosen",
                new Color(0x4F46E5), () -> new AnggotaForm().setVisible(true)));
        menu.add(new KartuMenu("koleksi", "Data Koleksi", "Kelola buku dan skripsi",
                new Color(0x0284C7), () -> new KoleksiForm().setVisible(true)));
        menu.add(new KartuMenu("transaksi", "Transaksi Peminjaman", "Pinjam, kembalikan, bukti",
                new Color(0xD97706), () -> new TransaksiForm().setVisible(true)));
        menu.add(new KartuMenu("laporan", "Laporan", "Pratinjau dan simpan PDF",
                new Color(0x16A34A), () -> new LaporanForm().setVisible(true)));

        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(Tampilan.catatan("SiperPus v1.0"), BorderLayout.WEST);
        bawah.add(Tampilan.tombolKanan(Tampilan.tombol("Logout", () -> {
            Sesi.setPetugas(null);
            new LoginForm().setVisible(true);
            dispose();
        })), BorderLayout.EAST);

        JPanel tengah = new JPanel(new BorderLayout(0, 16));
        tengah.add(ringkas, BorderLayout.NORTH);
        tengah.add(menu, BorderLayout.CENTER);

        JPanel isi = Tampilan.tepi(new JPanel(new BorderLayout(0, 14)), 22, 28, 16, 28);
        isi.add(tengah, BorderLayout.CENTER);
        isi.add(bawah, BorderLayout.SOUTH);
        add(isi, BorderLayout.CENTER);
    }

    /** Mengambil tiga angka ringkasan; bila database bermasalah ditampilkan tanda "-" (menu tetap bisa dipakai). */
    private String[] hitungRingkasan() {
        String[] hasil = {"-", "-", "-"};
        try {
            hasil[0] = String.valueOf(new AnggotaDao().cariSemua().size());
            hasil[1] = String.valueOf(new KoleksiDao().cariSemua().size());
            hasil[2] = String.valueOf(new PeminjamanDao().cariSemua().stream()
                    .filter(p -> p.getStatus() == Peminjaman.Status.DIPINJAM).count());
        } catch (SQLException e) {
            // angka ringkasan hanya hiasan; kesalahan database akan muncul di form masing-masing
        }
        return hasil;
    }

    private JPanel statistik(String judul, String nilai, Color warna) {
        JLabel n = new JLabel(nilai);
        n.setFont(Tema.font(Font.BOLD, 28f));
        n.setForeground(Tema.TEKS);
        JLabel j = Tampilan.catatan(judul);
        JPanel isi = new JPanel(new BorderLayout(0, 0));
        isi.add(n, BorderLayout.CENTER);
        isi.add(j, BorderLayout.SOUTH);
        JPanel k = new Tampilan.Kartu(null, isi, false) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = Tema.halus(g);
                g2.setColor(warna);
                g2.fill(new RoundRectangle2D.Float(0, 18, 4, getHeight() - 41, 4, 4));
                g2.dispose();
            }
        };
        k.setBorder(BorderFactory.createEmptyBorder(14, 22, 20, 16));
        return k;
    }

    /** Kartu menu besar: ubin ikon berwarna, judul, keterangan, dan panah. Bisa diklik atau ditekan Enter/Spasi. */
    private static final class KartuMenu extends JPanel {
        private final String ikon;
        private final String judul;
        private final String keterangan;
        private final Color warna;
        private boolean hover;

        KartuMenu(String ikon, String judul, String keterangan, Color warna, Runnable aksi) {
            this.ikon = ikon;
            this.judul = judul;
            this.keterangan = keterangan;
            this.warna = warna;
            setOpaque(false);
            setFocusable(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setPreferredSize(new Dimension(200, 130));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    repaint();
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    aksi.run();
                }
            });
            addKeyListener(new KeyAdapter() {
                @Override
                public void keyPressed(KeyEvent e) {
                    if (e.getKeyCode() == KeyEvent.VK_ENTER || e.getKeyCode() == KeyEvent.VK_SPACE) {
                        aksi.run();
                    }
                }
            });
            addFocusListener(new java.awt.event.FocusAdapter() {
                @Override
                public void focusGained(java.awt.event.FocusEvent e) {
                    repaint();
                }

                @Override
                public void focusLost(java.awt.event.FocusEvent e) {
                    repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.halus(g);
            int w = getWidth();
            int h = getHeight() - 4;
            RoundRectangle2D.Float kotak = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, 20, 20);
            g2.setColor(new Color(15, 23, 42, hover ? 18 : 10));
            g2.fill(new RoundRectangle2D.Float(2f, hover ? 5f : 3f, w - 4f, h - 1f, 20, 20));
            g2.setColor(Color.WHITE);
            g2.fill(kotak);
            g2.setColor(hover ? warna : hasFocus() ? Tema.alfa(warna, 130) : Tema.GARIS);
            g2.setStroke(new BasicStroke(hover ? 1.6f : 1f));
            g2.draw(kotak);

            // ubin ikon
            g2.setColor(Tema.alfa(warna, 26));
            g2.fill(new RoundRectangle2D.Float(22, 22, 52, 52, 16, 16));
            Ikon.gambar(g2, ikon, 34, 34, 28, warna);

            // teks
            g2.setColor(Tema.TEKS);
            g2.setFont(Tema.font(Font.BOLD, 16f));
            g2.drawString(judul, 22, 98);
            g2.setColor(Tema.REDUP);
            g2.setFont(Tema.font(Font.PLAIN, 12.5f));
            g2.drawString(keterangan, 22, 117);

            // panah kanan atas
            g2.setColor(hover ? warna : new Color(0xCBD5E1));
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            Path2D p = new Path2D.Float();
            int ax = w - 34;
            p.moveTo(ax, 32);
            p.lineTo(ax + 8, 40);
            p.lineTo(ax, 48);
            g2.draw(p);
            g2.dispose();
        }
    }
}
