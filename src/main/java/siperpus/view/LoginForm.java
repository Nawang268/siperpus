package siperpus.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.geom.RoundRectangle2D;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import siperpus.dao.PetugasDao;
import siperpus.model.Petugas;
import siperpus.util.Ikon;
import siperpus.util.Pesan;
import siperpus.util.Sesi;
import siperpus.util.Tampilan;
import siperpus.util.Tema;

/** Form login petugas. Form tidak berisi SQL: autentikasi lewat PetugasDao. */
public class LoginForm extends JFrame {
    private final PetugasDao petugasDao = new PetugasDao();
    private final JTextField txtUser = new JTextField();
    private final JPasswordField txtPass = new JPasswordField();

    public LoginForm() {
        setTitle("SiperPus - Login Petugas");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(860, 520);
        setResizable(false);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(new PanelMerek(), BorderLayout.WEST);

        txtUser.putClientProperty("placeholder", "Masukkan username");
        txtPass.putClientProperty("placeholder", "Masukkan password");
        JButton btnLogin = Tampilan.utama("Masuk", this::login);
        txtPass.addActionListener(e -> login());
        getRootPane().setDefaultButton(btnLogin);

        JLabel sapa = new JLabel("Selamat datang");
        sapa.setFont(Tema.font(Font.BOLD, 26f));
        sapa.setForeground(Tema.TEKS);
        JLabel sub = Tampilan.catatan("Silakan masuk dengan akun petugas.");
        sub.setFont(Tema.font(Font.PLAIN, 13f));

        JPanel kolom = new JPanel(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.NORTHWEST;
        g.gridy = 0;
        kolom.add(sapa, g);
        g.gridy = 1;
        g.insets = new Insets(6, 0, 28, 0);
        kolom.add(sub, g);
        g.gridy = 2;
        g.insets = new Insets(0, 0, 0, 0);
        kolom.add(Tampilan.formulir("Username", txtUser, "Password", txtPass), g);
        g.gridy = 3;
        g.insets = new Insets(26, 0, 0, 0);
        btnLogin.setPreferredSize(new Dimension(10, 44));
        kolom.add(btnLogin, g);

        JPanel kanan = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics gr) {
                gr.setColor(Color.WHITE);
                gr.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        kolom.setPreferredSize(new Dimension(340, kolom.getPreferredSize().height));
        kanan.add(kolom);
        add(kanan, BorderLayout.CENTER);
    }

    /** Panel kiri bermerek: gradasi, lingkaran hiasan, logo, dan nama aplikasi. */
    private static final class PanelMerek extends JPanel {
        PanelMerek() {
            setOpaque(false);
            setPreferredSize(new Dimension(390, 520));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = Tema.halus(g);
            int w = getWidth();
            int h = getHeight();
            g2.setPaint(new GradientPaint(0, 0, new Color(0x312E81), w, h, new Color(0x0EA5E9)));
            g2.fillRect(0, 0, w, h);
            g2.setColor(new Color(255, 255, 255, 20));
            g2.fillOval(-90, h - 230, 330, 330);
            g2.setColor(new Color(255, 255, 255, 16));
            g2.fillOval(w - 170, -90, 280, 280);
            g2.setColor(new Color(255, 255, 255, 12));
            g2.fillOval(w - 120, h - 150, 170, 170);

            g2.setColor(new Color(255, 255, 255, 40));
            g2.fill(new RoundRectangle2D.Float(44, 56, 64, 64, 20, 20));
            Ikon.gambar(g2, "buku", 58, 70, 36, Color.WHITE);

            g2.setColor(Color.WHITE);
            g2.setFont(Tema.font(Font.BOLD, 38f));
            g2.drawString("SiperPus", 44, 196);
            g2.setColor(new Color(0xE0E7FF));
            g2.setFont(Tema.font(Font.PLAIN, 15f));
            g2.drawString("Sistem Informasi Peminjaman", 44, 228);
            g2.drawString("Koleksi Perpustakaan Prodi", 44, 250);

            g2.setColor(new Color(255, 255, 255, 170));
            g2.setFont(Tema.font(Font.PLAIN, 12f));
            g2.drawString("Anggota \u2022 Koleksi \u2022 Transaksi \u2022 Laporan", 44, h - 40);
            g2.dispose();
        }
    }

    private void login() {
        String user = txtUser.getText().trim();
        String pass = new String(txtPass.getPassword());
        if (user.isEmpty() || pass.isEmpty()) {
            Pesan.peringatan(this, "Username dan password wajib diisi");
            return;
        }
        try {
            Petugas p = petugasDao.login(user, pass);
            if (p == null) {
                Pesan.peringatan(this, "Username atau password salah");
                return;
            }
            Sesi.setPetugas(p);
            new MenuUtama().setVisible(true);
            dispose();
        } catch (SQLException ex) {
            Pesan.error(this, ex);
        }
    }
}
