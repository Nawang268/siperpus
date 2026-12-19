package siperpus.util;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.KeyboardFocusManager;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Set;
import javax.swing.AbstractButton;
import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JSpinner;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.AbstractBorder;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicComboBoxRenderer;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.BasicPanelUI;
import javax.swing.plaf.basic.BasicPasswordFieldUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import javax.swing.plaf.basic.BasicSpinnerUI;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import javax.swing.plaf.basic.BasicTextFieldUI;
import javax.swing.plaf.basic.ComboPopup;
import javax.swing.plaf.metal.MetalLookAndFeel;
import javax.swing.text.JTextComponent;
import javax.swing.JList;

/**
 * Tema tampilan modern (flat, sudut membulat, warna indigo) yang dibuat murni dengan Swing,
 * tanpa library tambahan. Dipasang sekali di Main lewat {@link #pasang()}; setelah itu semua
 * JButton, JTextField, JComboBox, JTable, JScrollBar, JTabbedPane, dsb. otomatis bergaya baru.
 */
public final class Tema {
    // ---------- palet warna ----------
    public static final Color PRIMER = new Color(0x4F46E5);
    public static final Color PRIMER_GELAP = new Color(0x4338CA);
    public static final Color PRIMER_MUDA = new Color(0xEEF2FF);
    public static final Color LATAR = new Color(0xF4F6FB);
    public static final Color PUTIH = Color.WHITE;
    public static final Color GARIS = new Color(0xE2E8F0);
    public static final Color GARIS_ISIAN = new Color(0xCBD5E1);
    public static final Color TEKS = new Color(0x1E293B);
    public static final Color REDUP = new Color(0x64748B);
    public static final Color BAHAYA = new Color(0xDC2626);
    public static final Color SUKSES = new Color(0x16A34A);
    public static final Color PERINGATAN = new Color(0xD97706);

    /** Keluarga font yang dipakai (dipilih dari yang tersedia di komputer). */
    private static String keluarga = Font.SANS_SERIF;

    private Tema() {
    }

    public static Font font(int gaya, float ukuran) {
        return new Font(keluarga, gaya, 1).deriveFont(ukuran);
    }

    /** Memasang tema ke seluruh aplikasi. Panggil sekali sebelum membuat jendela apa pun. */
    public static void pasang() {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        UIManager.put("swing.boldMetal", Boolean.FALSE);
        try {
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (Exception e) {
            // tetap lanjut dengan tampilan bawaan
        }
        pilihFont();
        pasangWarna();
        pasangKomponen();

        // Tepi isian ikut berubah saat fokus berpindah.
        KeyboardFocusManager.getCurrentKeyboardFocusManager().addPropertyChangeListener("permanentFocusOwner", e -> {
            for (Object o : new Object[]{e.getOldValue(), e.getNewValue()}) {
                if (o instanceof JComponent c) {
                    c.repaint();
                    Component p = SwingUtilities.getAncestorOfClass(JComboBox.class, c);
                    if (p == null) {
                        p = SwingUtilities.getAncestorOfClass(JSpinner.class, c);
                    }
                    if (p != null) {
                        p.repaint();
                    }
                }
            }
        });
    }

    private static void pilihFont() {
        Set<String> ada = new HashSet<>(Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames()));
        for (String f : new String[]{"Segoe UI", "Inter", "SF Pro Text", "Helvetica Neue", "Roboto", "Open Sans",
            "Noto Sans", "Ubuntu", "Cantarell", "Liberation Sans", "Arial"}) {
            if (ada.contains(f)) {
                keluarga = f;
                break;
            }
        }
        Enumeration<Object> kunci = UIManager.getDefaults().keys();
        while (kunci.hasMoreElements()) {
            Object k = kunci.nextElement();
            if (UIManager.get(k) instanceof Font f) {
                UIManager.put(k, new FontUIResource(new Font(keluarga, f.getStyle() & ~Font.BOLD, 13)));
            }
        }
        UIManager.put("TabbedPane.font", new FontUIResource(font(Font.BOLD, 13f)));
        UIManager.put("TableHeader.font", new FontUIResource(font(Font.BOLD, 12f)));
        UIManager.put("ToolTip.font", new FontUIResource(font(Font.PLAIN, 12f)));
    }

    private static void pasangWarna() {
        UIManager.put("control", LATAR);
        UIManager.put("Panel.background", LATAR);
        UIManager.put("OptionPane.background", LATAR);
        UIManager.put("Label.foreground", TEKS);
        UIManager.put("Label.disabledForeground", REDUP);
        UIManager.put("OptionPane.messageForeground", TEKS);
        for (String k : new String[]{"TextField", "PasswordField", "FormattedTextField", "ComboBox", "Spinner"}) {
            UIManager.put(k + ".background", PUTIH);
            UIManager.put(k + ".foreground", TEKS);
        }
        for (String k : new String[]{"TextField", "PasswordField", "FormattedTextField"}) {
            UIManager.put(k + ".caretForeground", PRIMER);
            UIManager.put(k + ".selectionBackground", new Color(0xC7D2FE));
            UIManager.put(k + ".selectionForeground", TEKS);
            UIManager.put(k + ".inactiveBackground", new Color(0xF1F5F9));
        }
        UIManager.put("ComboBox.selectionBackground", PRIMER_MUDA);
        UIManager.put("ComboBox.selectionForeground", PRIMER_GELAP);
        UIManager.put("ComboBox.disabledBackground", new Color(0xF1F5F9));
        UIManager.put("Table.background", PUTIH);
        UIManager.put("Table.foreground", TEKS);
        UIManager.put("Table.selectionBackground", PRIMER_MUDA);
        UIManager.put("Table.selectionForeground", PRIMER_GELAP);
        UIManager.put("Table.gridColor", new Color(0xEEF2F6));
        UIManager.put("Viewport.background", PUTIH);
        UIManager.put("ToolTip.background", TEKS);
        UIManager.put("ToolTip.foreground", PUTIH);
        UIManager.put("ToolTip.border", BorderFactory.createEmptyBorder(6, 10, 6, 10));
    }

    private static void pasangKomponen() {
        UIManager.put("PanelUI", PanelUI.class.getName());
        UIManager.put("ButtonUI", TombolUI.class.getName());
        UIManager.put("TextFieldUI", IsianUI.class.getName());
        UIManager.put("PasswordFieldUI", SandiUI.class.getName());
        UIManager.put("ComboBoxUI", KomboUI.class.getName());
        UIManager.put("ScrollBarUI", GulirUI.class.getName());
        UIManager.put("TabbedPaneUI", TabUI.class.getName());
        UIManager.put("SpinnerUI", PemutarUI.class.getName());

        UIManager.put("Button.margin", new Insets(0, 0, 0, 0));
        UIManager.put("Button.border", BorderFactory.createEmptyBorder(9, 14, 9, 14));
        UIManager.put("TextField.border", new IsianBorder(8, 12, 8, 12));
        UIManager.put("PasswordField.border", new IsianBorder(8, 12, 8, 12));
        UIManager.put("FormattedTextField.border", new IsianBorder(8, 12, 8, 12));
        UIManager.put("ScrollPane.border", BorderFactory.createEmptyBorder());
        UIManager.put("ScrollBar.width", 12);
        UIManager.put("OptionPane.border", BorderFactory.createEmptyBorder(18, 20, 14, 20));
        UIManager.put("OptionPane.buttonAreaBorder", BorderFactory.createEmptyBorder(10, 0, 0, 0));
        UIManager.put("OptionPane.informationIcon", new IkonBulat(new Color(0x2563EB), "i"));
        UIManager.put("OptionPane.warningIcon", new IkonBulat(PERINGATAN, "!"));
        UIManager.put("OptionPane.errorIcon", new IkonBulat(BAHAYA, "\u00D7"));
        UIManager.put("OptionPane.questionIcon", new IkonBulat(PRIMER, "?"));
    }

    // ------------------------------------------------------------------ util gambar
    public static Graphics2D halus(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        return g2;
    }

    public static Color alfa(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), a);
    }

    private static boolean berfokus(Component c) {
        Component f = KeyboardFocusManager.getCurrentKeyboardFocusManager().getPermanentFocusOwner();
        return f != null && (f == c || SwingUtilities.isDescendingFrom(f, c));
    }

    /** Latar isian membulat (putih, atau abu-abu bila dinonaktifkan). */
    static void latarIsian(Component c, Graphics g, int radius) {
        Graphics2D g2 = halus(g);
        g2.setColor(c.isEnabled() ? PUTIH : new Color(0xF1F5F9));
        g2.fill(new RoundRectangle2D.Float(0.5f, 0.5f, c.getWidth() - 1f, c.getHeight() - 1f, radius, radius));
        g2.dispose();
    }

    // ------------------------------------------------------------------ panel
    /** Panel tembus pandang agar latar halaman dan kartu terlihat apa adanya. */
    public static class PanelUI extends BasicPanelUI {
        public static ComponentUI createUI(JComponent c) {
            return new PanelUI();
        }

        @Override
        public void installUI(JComponent c) {
            super.installUI(c);
            c.setOpaque(false);
        }
    }

    // ------------------------------------------------------------------ tombol
    /** Tombol membulat. Gaya lewat client property "gaya": utama | bahaya | (kosong = biasa). */
    public static class TombolUI extends BasicButtonUI {
        public static ComponentUI createUI(JComponent c) {
            return new TombolUI();
        }

        @Override
        protected void installDefaults(AbstractButton b) {
            super.installDefaults(b);
            b.setOpaque(false);
            b.setFocusPainted(false);
            b.setRolloverEnabled(true);
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        public void update(Graphics g, JComponent c) {
            AbstractButton b = (AbstractButton) c;
            ButtonModel m = b.getModel();
            String gaya = String.valueOf(b.getClientProperty("gaya"));
            boolean on = b.isEnabled();
            boolean hover = on && m.isRollover();
            boolean tekan = on && m.isPressed();
            Color bg;
            Color fg;
            Color garis = null;
            switch (gaya) {
                case "utama" -> {
                    bg = !on ? new Color(0xA5B4FC) : tekan ? new Color(0x3730A3) : hover ? PRIMER_GELAP : PRIMER;
                    fg = PUTIH;
                }
                case "bahaya" -> {
                    bg = tekan ? new Color(0xFEE2E2) : hover ? new Color(0xFEF2F2) : PUTIH;
                    fg = on ? BAHAYA : new Color(0xFCA5A5);
                    garis = on ? new Color(0xFCA5A5) : GARIS;
                }
                default -> {
                    bg = tekan ? PRIMER_MUDA : hover ? new Color(0xF8FAFC) : PUTIH;
                    fg = on ? TEKS : new Color(0x94A3B8);
                    garis = hover || tekan ? new Color(0xA5B4FC) : GARIS_ISIAN;
                }
            }
            b.setForeground(fg);
            Graphics2D g2 = halus(g);
            RoundRectangle2D.Float bentuk = new RoundRectangle2D.Float(0.5f, 0.5f, c.getWidth() - 1f, c.getHeight() - 1f, 12, 12);
            g2.setColor(bg);
            g2.fill(bentuk);
            if (garis != null) {
                g2.setColor(garis);
                g2.draw(bentuk);
            }
            if (b.hasFocus() && on) {
                g2.setColor(alfa(PRIMER, 90));
                g2.setStroke(new BasicStroke(2f));
                g2.draw(new RoundRectangle2D.Float(1.5f, 1.5f, c.getWidth() - 3f, c.getHeight() - 3f, 10, 10));
            }
            g2.dispose();
            paint(g, c);
        }
    }

    // ------------------------------------------------------------------ isian teks
    /** Tepi isian membulat; berubah warna saat fokus. */
    public static class IsianBorder extends AbstractBorder {
        private final Insets sisip;

        public IsianBorder(int atas, int kiri, int bawah, int kanan) {
            this.sisip = new Insets(atas, kiri, bawah, kanan);
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = halus(g);
            boolean fokus = berfokus(c) && c.isEnabled();
            g2.setColor(fokus ? PRIMER : GARIS_ISIAN);
            g2.setStroke(new BasicStroke(fokus ? 1.6f : 1f));
            g2.draw(new RoundRectangle2D.Float(x + 0.5f, y + 0.5f, w - 1f, h - 1f, 10, 10));
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return (Insets) sisip.clone();
        }

        @Override
        public Insets getBorderInsets(Component c, Insets i) {
            i.set(sisip.top, sisip.left, sisip.bottom, sisip.right);
            return i;
        }
    }

    private static void teksPetunjuk(JTextComponent c, Graphics g) {
        Object ph = c.getClientProperty("placeholder");
        if (ph == null || !c.getText().isEmpty()) {
            return;
        }
        Graphics2D g2 = halus(g);
        g2.setFont(c.getFont());
        g2.setColor(new Color(0x94A3B8));
        Insets in = c.getInsets();
        FontMetrics fm = g2.getFontMetrics();
        int y = in.top + (c.getHeight() - in.top - in.bottom - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString(ph.toString(), in.left, y);
        g2.dispose();
    }

    public static class IsianUI extends BasicTextFieldUI {
        public static ComponentUI createUI(JComponent c) {
            return new IsianUI();
        }

        @Override
        protected void installDefaults() {
            super.installDefaults();
            if (getComponent().getBorder() instanceof IsianBorder) {
                getComponent().setOpaque(false);
            }
        }

        @Override
        protected void paintSafely(Graphics g) {
            if (getComponent().getBorder() instanceof IsianBorder) {
                latarIsian(getComponent(), g, 10);
            }
            super.paintSafely(g);
            teksPetunjuk(getComponent(), g);
        }
    }

    public static class SandiUI extends BasicPasswordFieldUI {
        public static ComponentUI createUI(JComponent c) {
            return new SandiUI();
        }

        @Override
        protected void installDefaults() {
            super.installDefaults();
            getComponent().setOpaque(false);
        }

        @Override
        protected void paintSafely(Graphics g) {
            latarIsian(getComponent(), g, 10);
            super.paintSafely(g);
            teksPetunjuk(getComponent(), g);
        }
    }

    // ------------------------------------------------------------------ combo box
    /** Tombol panah kecil (chevron) untuk combo box dan spinner. */
    private static class Panah extends JButton {
        private final int arah; // SwingConstants.NORTH / SOUTH

        Panah(int arah) {
            this.arah = arah;
            setBorder(null);
            setContentAreaFilled(false);
            setFocusable(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(24, 16);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = halus(g);
            g2.setColor(isEnabled() ? REDUP : new Color(0xCBD5E1));
            g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            Path2D p = new Path2D.Float();
            if (arah == javax.swing.SwingConstants.NORTH) {
                p.moveTo(cx - 3.5, cy + 1.5);
                p.lineTo(cx, cy - 2);
                p.lineTo(cx + 3.5, cy + 1.5);
            } else {
                p.moveTo(cx - 3.5, cy - 1.5);
                p.lineTo(cx, cy + 2);
                p.lineTo(cx + 3.5, cy - 1.5);
            }
            g2.draw(p);
            g2.dispose();
        }
    }

    public static class KomboUI extends BasicComboBoxUI {
        public static ComponentUI createUI(JComponent c) {
            return new KomboUI();
        }

        @Override
        protected void installDefaults() {
            super.installDefaults();
            comboBox.setOpaque(false);
            comboBox.setBorder(new IsianBorder(4, 6, 4, 2));
        }

        @Override
        public void installUI(JComponent c) {
            super.installUI(c);
            comboBox.setRenderer(new BasicComboBoxRenderer.UIResource() {
                @Override
                public Component getListCellRendererComponent(JList list, Object value, int index,
                        boolean selected, boolean fokus) {
                    super.getListCellRendererComponent(list, value, index, selected, false);
                    setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
                    return this;
                }
            });
        }

        @Override
        protected JButton createArrowButton() {
            return new Panah(javax.swing.SwingConstants.SOUTH);
        }

        @Override
        protected ComboPopup createPopup() {
            return new BasicComboPopup(comboBox) {
                @Override
                protected void configurePopup() {
                    super.configurePopup();
                    setBorder(BorderFactory.createLineBorder(GARIS_ISIAN));
                }
            };
        }

        @Override
        public void paint(Graphics g, JComponent c) {
            latarIsian(c, g, 10);
            super.paint(g, c);
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
            // latar sudah digambar membulat di paint()
        }

        @Override
        public void paintCurrentValue(Graphics g, Rectangle bounds, boolean hasFocus) {
            @SuppressWarnings("unchecked")
            javax.swing.ListCellRenderer<Object> r = comboBox.getRenderer();
            Component c = r.getListCellRendererComponent(listBox, comboBox.getSelectedItem(), -1, false, false);
            c.setFont(comboBox.getFont());
            c.setForeground(comboBox.isEnabled() ? TEKS : REDUP);
            c.setBackground(comboBox.isEnabled() ? PUTIH : new Color(0xF1F5F9));
            if (c instanceof JComponent jc) {
                jc.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
            }
            currentValuePane.paintComponent(g, c, comboBox, bounds.x, bounds.y, bounds.width, bounds.height,
                    c instanceof javax.swing.JPanel);
        }
    }

    // ------------------------------------------------------------------ spinner
    public static class PemutarUI extends BasicSpinnerUI {
        public static ComponentUI createUI(JComponent c) {
            return new PemutarUI();
        }

        @Override
        protected void installDefaults() {
            super.installDefaults();
            spinner.setOpaque(false);
            spinner.setBorder(new IsianBorder(4, 6, 4, 2));
        }

        @Override
        protected JComponent createEditor() {
            JComponent e = super.createEditor();
            if (e instanceof JSpinner.DefaultEditor d) {
                d.setOpaque(false);
                d.getTextField().setOpaque(false);
                d.getTextField().setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 4));
            }
            return e;
        }

        @Override
        protected Component createNextButton() {
            Component b = new Panah(javax.swing.SwingConstants.NORTH);
            b.setName("Spinner.nextButton");
            installNextButtonListeners(b);
            return b;
        }

        @Override
        protected Component createPreviousButton() {
            Component b = new Panah(javax.swing.SwingConstants.SOUTH);
            b.setName("Spinner.previousButton");
            installPreviousButtonListeners(b);
            return b;
        }

        @Override
        public void update(Graphics g, JComponent c) {
            latarIsian(c, g, 10);
            paint(g, c);
        }
    }

    // ------------------------------------------------------------------ scrollbar
    public static class GulirUI extends BasicScrollBarUI {
        private boolean hover;

        public static ComponentUI createUI(JComponent c) {
            return new GulirUI();
        }

        @Override
        protected void installDefaults() {
            super.installDefaults();
            scrollbar.setOpaque(false);
        }

        @Override
        protected void installListeners() {
            super.installListeners();
            scrollbar.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hover = true;
                    scrollbar.repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hover = false;
                    scrollbar.repaint();
                }
            });
        }

        private JButton kosong() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            b.setMinimumSize(new Dimension(0, 0));
            b.setMaximumSize(new Dimension(0, 0));
            return b;
        }

        @Override
        protected JButton createDecreaseButton(int orientation) {
            return kosong();
        }

        @Override
        protected JButton createIncreaseButton(int orientation) {
            return kosong();
        }

        @Override
        protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
            // trek dibiarkan bening
        }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty() || !scrollbar.isEnabled()) {
                return;
            }
            Graphics2D g2 = halus(g);
            g2.setColor(isDragging || hover ? new Color(0x94A3B8) : new Color(0xCBD5E1));
            g2.fill(new RoundRectangle2D.Float(r.x + 2, r.y + 2, r.width - 4, r.height - 4,
                    Math.min(r.width, r.height) - 4, Math.min(r.width, r.height) - 4));
            g2.dispose();
        }
    }

    // ------------------------------------------------------------------ tab
    /** Tab gaya garis bawah: tab aktif berwarna indigo dengan garis tebal di bawahnya. */
    public static class TabUI extends BasicTabbedPaneUI {
        public static ComponentUI createUI(JComponent c) {
            return new TabUI();
        }

        @Override
        protected void installDefaults() {
            super.installDefaults();
            tabPane.setOpaque(false);
            tabInsets = new Insets(10, 20, 11, 20);
            selectedTabPadInsets = new Insets(0, 0, 0, 0);
            tabAreaInsets = new Insets(0, 0, 0, 0);
            contentBorderInsets = new Insets(1, 0, 0, 0);
        }

        @Override
        protected void paintTabBackground(Graphics g, int tabPlacement, int tabIndex, int x, int y, int w, int h,
                boolean isSelected) {
            // transparan
        }

        @Override
        protected void paintTabBorder(Graphics g, int tabPlacement, int tabIndex, int x, int y, int w, int h,
                boolean isSelected) {
            if (!isSelected) {
                return;
            }
            Graphics2D g2 = halus(g);
            g2.setColor(PRIMER);
            g2.fill(new RoundRectangle2D.Float(x + 6, y + h - 3, w - 12, 4, 4, 4));
            g2.dispose();
        }

        @Override
        protected void paintContentBorder(Graphics g, int tabPlacement, int selectedIndex) {
            if (selectedIndex < 0 || selectedIndex >= rects.length) {
                return;
            }
            Rectangle r = rects[selectedIndex];
            g.setColor(GARIS);
            g.fillRect(0, r.y + r.height, tabPane.getWidth(), 1);
        }

        @Override
        protected void paintFocusIndicator(Graphics g, int tabPlacement, Rectangle[] rects, int tabIndex,
                Rectangle iconRect, Rectangle textRect, boolean isSelected) {
            // tanpa kotak fokus putus-putus
        }

        @Override
        protected void paintText(Graphics g, int tabPlacement, Font font, FontMetrics metrics, int tabIndex,
                String title, Rectangle textRect, boolean isSelected) {
            Graphics2D g2 = halus(g);
            g2.setFont(font);
            g2.setColor(isSelected ? PRIMER : REDUP);
            g2.drawString(title, textRect.x, textRect.y + metrics.getAscent());
            g2.dispose();
        }
    }

    // ------------------------------------------------------------------ ikon dialog
    /** Ikon bulat berwarna untuk dialog pesan (pengganti ikon bawaan Metal). */
    private static final class IkonBulat implements Icon {
        private final Color warna;
        private final String huruf;

        IkonBulat(Color warna, String huruf) {
            this.warna = warna;
            this.huruf = huruf;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = halus(g);
            g2.setColor(alfa(warna, 28));
            g2.fillOval(x, y, 40, 40);
            g2.setColor(warna);
            g2.fillOval(x + 6, y + 6, 28, 28);
            g2.setColor(PUTIH);
            g2.setFont(font(Font.BOLD, 18f));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(huruf, x + 20 - fm.stringWidth(huruf) / 2, y + 20 + (fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return 40;
        }

        @Override
        public int getIconHeight() {
            return 40;
        }
    }
}
