package siperpus.util;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Shape;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;

/** Pembuat komponen tampilan agar semua form punya tata letak dan gaya yang seragam. */
public final class Tampilan {
    public static final Color BIRU = Tema.PRIMER;
    public static final Color TEKS_REDUP = Tema.REDUP;

    private Tampilan() {
    }

    // ------------------------------------------------------------------ pita judul
    /** Pita judul bergradasi di bagian atas jendela: judul besar + satu kalimat petunjuk. */
    public static JPanel header(String judul, String keterangan) {
        JLabel j = new JLabel(judul);
        j.setForeground(Color.WHITE);
        j.setFont(Tema.font(Font.BOLD, 22f));
        JLabel k = new JLabel(keterangan);
        k.setForeground(new Color(0xE0E7FF));
        k.setFont(Tema.font(Font.PLAIN, 13f));

        JPanel p = new Pita();
        p.setLayout(new BorderLayout(0, 4));
        p.setBorder(BorderFactory.createEmptyBorder(18, 28, 18, 28));
        p.add(j, BorderLayout.NORTH);
        p.add(k, BorderLayout.CENTER);
        return p;
    }

    /** Latar bergradasi indigo ke biru langit dengan dua lingkaran hiasan transparan. */
    public static class Pita extends JPanel {
        public Pita() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.halus(g);
            int w = getWidth();
            int h = getHeight();
            g2.setPaint(new GradientPaint(0, 0, new Color(0x3730A3), w, h, new Color(0x0EA5E9)));
            g2.fillRect(0, 0, w, h);
            g2.setColor(new Color(255, 255, 255, 22));
            g2.fillOval(w - 150, -70, 210, 210);
            g2.setColor(new Color(255, 255, 255, 16));
            g2.fillOval(w - 290, h - 60, 140, 140);
            g2.dispose();
        }
    }

    // ------------------------------------------------------------------ tombol dan label
    /** Tombol biasa. Tombol berawalan "Hapus" otomatis bergaya merah (aksi berbahaya). */
    public static JButton tombol(String teks, Runnable aksi) {
        JButton b = new JButton(teks);
        if (teks.startsWith("Hapus")) {
            b.putClientProperty("gaya", "bahaya");
        }
        b.addActionListener(e -> aksi.run());
        return b;
    }

    /** Tombol aksi utama pada satu layar (terisi warna indigo). */
    public static JButton utama(String teks, Runnable aksi) {
        JButton b = tombol(teks, aksi);
        b.putClientProperty("gaya", "utama");
        return b;
    }

    /** Teks petunjuk kecil berwarna abu-abu. */
    public static JLabel catatan(String teks) {
        JLabel l = new JLabel(teks);
        l.setForeground(Tema.REDUP);
        l.setFont(Tema.font(Font.PLAIN, 12f));
        return l;
    }

    /** Label tebal untuk judul kecil di atas kolom isian. */
    public static JLabel tebal(String teks) {
        JLabel l = new JLabel(teks);
        l.setForeground(new Color(0x334155));
        l.setFont(Tema.font(Font.BOLD, 12f));
        return l;
    }

    // ------------------------------------------------------------------ tata letak
    /** Formulir bertumpuk: label di atas, kolom isian di bawahnya. Argumen: "Label", komponen, "Label", komponen, ... */
    public static JPanel formulir(Object... pasangan) {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.NORTHWEST;
        int y = 0;
        for (int i = 0; i + 1 < pasangan.length; i += 2) {
            g.gridy = y++;
            g.insets = new Insets(i == 0 ? 0 : 14, 0, 6, 0);
            p.add(tebal((String) pasangan[i]), g);
            g.gridy = y++;
            g.insets = new Insets(0, 0, 0, 0);
            p.add((JComponent) pasangan[i + 1], g);
        }
        return p;
    }

    /** Satu baris mendatar: "Label", komponen, "Label", komponen, ... (komponen lain boleh disisipkan langsung). */
    public static JPanel sebaris(Object... isi) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        for (Object o : isi) {
            if (o instanceof String s) {
                JLabel l = new JLabel(s);
                l.setForeground(new Color(0x334155));
                l.setFont(Tema.font(Font.BOLD, 12f));
                p.add(l);
            } else {
                p.add((JComponent) o);
            }
        }
        return p;
    }

    /** Baris tombol rata kanan. */
    public static JPanel tombolKanan(JComponent... tombol) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        for (JComponent t : tombol) {
            p.add(t);
        }
        return p;
    }

    /** Memberi ruang tepi pada sebuah panel. */
    public static <T extends JComponent> T tepi(T c, int atas, int kiri, int bawah, int kanan) {
        c.setBorder(BorderFactory.createEmptyBorder(atas, kiri, bawah, kanan));
        return c;
    }

    /** Mengunci lebar sebuah panel (dipakai untuk kolom formulir di samping tabel). */
    public static <T extends JComponent> T lebar(T c, int lebar) {
        c.setPreferredSize(new Dimension(lebar, c.getPreferredSize().height));
        return c;
    }

    /** Tombol-tombol dalam grid dua kolom (rapi di kolom formulir yang sempit). */
    public static JPanel grid(JComponent... tombol) {
        JPanel p = new JPanel(new java.awt.GridLayout(0, 2, 8, 8));
        for (JComponent t : tombol) {
            p.add(t);
        }
        return p;
    }

    // ------------------------------------------------------------------ kartu
    /** Kartu putih bersudut membulat dengan bayangan tipis. Bila {@code klip}, isinya dipotong mengikuti sudut. */
    public static class Kartu extends JPanel {
        private final boolean klip;

        public Kartu(String judul, JComponent isi, boolean klip) {
            super(new BorderLayout(0, 12));
            this.klip = klip;
            setOpaque(false);
            if (klip) {
                setBorder(BorderFactory.createEmptyBorder(1, 1, 5, 1));
            } else {
                setBorder(BorderFactory.createEmptyBorder(18, 20, 22, 20));
            }
            if (judul != null && !judul.isEmpty()) {
                JLabel t = new JLabel(judul);
                t.setFont(Tema.font(Font.BOLD, 14f));
                t.setForeground(Tema.TEKS);
                add(t, BorderLayout.NORTH);
            }
            add(isi, BorderLayout.CENTER);
        }

        private Shape bentuk() {
            return new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 5f, 18, 18);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.halus(g);
            g2.setColor(new Color(15, 23, 42, 10));
            g2.fill(new RoundRectangle2D.Float(2f, 3f, getWidth() - 4f, getHeight() - 5f, 18, 18));
            g2.setColor(Color.WHITE);
            g2.fill(bentuk());
            g2.setColor(Tema.GARIS);
            g2.draw(bentuk());
            g2.dispose();
        }

        @Override
        protected void paintChildren(Graphics g) {
            if (klip) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.clip(bentuk());
                super.paintChildren(g2);
                g2.dispose();
            } else {
                super.paintChildren(g);
            }
        }
    }

    /** Panel berbingkai dengan judul dan ruang tepi yang lega. */
    public static JPanel kartu(String judul, JComponent isi) {
        return new Kartu(judul, isi, false);
    }

    /** Tabel di dalam kartu bersudut membulat (tanpa judul). */
    public static JPanel tabelKartu(JTable tabel) {
        JScrollPane sp = new JScrollPane(tabel);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(Color.WHITE);
        return new Kartu(null, sp, true);
    }

    /** Kolom formulir di samping tabel: isian di atas, tombol tepat di bawahnya. */
    public static JPanel samping(String judul, JComponent formulir, JComponent tombol, int lebar) {
        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(tombol, BorderLayout.NORTH);
        JPanel isi = new JPanel(new BorderLayout(0, 20));
        isi.add(formulir, BorderLayout.NORTH);
        isi.add(bawah, BorderLayout.CENTER);
        JPanel k = kartu(judul, isi);
        k.setPreferredSize(new Dimension(lebar, 10));
        return k;
    }
}
