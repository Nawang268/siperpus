package siperpus.util;

import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableCellRenderer;

/** Pembuat model dan tampilan tabel yang seragam (tidak bisa diedit langsung, baris lega, kolom status berbentuk lencana). */
public final class Tabel {
    /** Kolom yang ditampilkan sebagai lencana berwarna. */
    private static final Map<String, Color> WARNA_LENCANA = Map.of(
            "MAHASISWA", new Color(0x4F46E5),
            "DOSEN", new Color(0x9333EA),
            "BUKU", new Color(0x0284C7),
            "SKRIPSI", new Color(0xD97706),
            "DIPINJAM", new Color(0xD97706),
            "KEMBALI", new Color(0x16A34A));

    private static final TableCellRenderer LENCANA = new Lencana();

    private Tabel() {
    }

    public static DefaultTableModel model(String... kolom) {
        return new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    /** Membuat JTable berisi: tinggi baris lega, garis tipis antarbaris, satu baris terpilih. */
    public static JTable buat(DefaultTableModel model) {
        JTable t = new JTable(model) {
            @Override
            public Component prepareRenderer(TableCellRenderer renderer, int row, int column) {
                Component c = super.prepareRenderer(renderer, row, column);
                if (c instanceof JComponent jc && !(c instanceof Lencana)) {
                    jc.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                }
                if (!isRowSelected(row)) {
                    c.setBackground(Color.WHITE);
                }
                return c;
            }

            @Override
            public TableCellRenderer getCellRenderer(int row, int column) {
                String nama = getColumnName(column);
                if (nama.equals("Jenis") || nama.equals("Status")) {
                    return LENCANA;
                }
                return super.getCellRenderer(row, column);
            }
        };
        t.setRowHeight(40);
        t.setFillsViewportHeight(true);
        t.setShowVerticalLines(false);
        t.setShowHorizontalLines(true);
        t.setIntercellSpacing(new Dimension(0, 1));
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.getTableHeader().setReorderingAllowed(false);
        t.getTableHeader().setDefaultRenderer(new Kepala());
        t.getTableHeader().setPreferredSize(new Dimension(10, 40));
        return t;
    }

    /** Menentukan lebar awal kolom (urutan sesuai kolom). */
    public static void lebar(JTable t, int... lebar) {
        for (int i = 0; i < lebar.length && i < t.getColumnCount(); i++) {
            t.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
    }

    /** Judul kolom: latar abu sangat muda, huruf kecil tebal berwarna redup. */
    private static final class Kepala extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean fokus, int r, int c) {
            super.getTableCellRendererComponent(t, v, false, false, r, c);
            setFont(Tema.font(Font.BOLD, 12f));
            setForeground(Tema.REDUP);
            setBackground(new Color(0xF8FAFC));
            setHorizontalAlignment(SwingConstants.LEFT);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, Tema.GARIS),
                    BorderFactory.createEmptyBorder(0, 12, 0, 12)));
            return this;
        }
    }

    /** Sel berbentuk lencana (pil) berwarna sesuai isi teksnya. */
    private static final class Lencana extends JLabel implements TableCellRenderer {
        private boolean terpilih;

        Lencana() {
            setOpaque(false);
        }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean fokus, int r, int c) {
            setText(v == null ? "" : v.toString());
            terpilih = sel;
            setFont(Tema.font(Font.BOLD, 11f));
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.halus(g);
            g2.setColor(terpilih ? Tema.PRIMER_MUDA : Color.WHITE);
            g2.fillRect(0, 0, getWidth(), getHeight());
            Color warna = WARNA_LENCANA.getOrDefault(getText(), Tema.REDUP);
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            int w = fm.stringWidth(getText()) + 20;
            int h = 22;
            int x = 12;
            int y = (getHeight() - h) / 2;
            g2.setColor(Tema.alfa(warna, 28));
            g2.fill(new RoundRectangle2D.Float(x, y, w, h, h, h));
            g2.setColor(warna);
            g2.drawString(getText(), x + 10, y + (h - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }
}
