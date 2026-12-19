package siperpus.util;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/** Ikon garis sederhana yang digambar dengan Java2D (tanpa file gambar). Kanvas ikon 24 x 24. */
public final class Ikon {
    private Ikon() {
    }

    /** Menggambar ikon bernama {@code nama} di (x, y) berukuran {@code ukuran} piksel. */
    public static void gambar(Graphics2D g, String nama, int x, int y, int ukuran, Color warna) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(x, y);
        double skala = ukuran / 24.0;
        g2.transform(AffineTransform.getScaleInstance(skala, skala));
        g2.setColor(warna);
        g2.setStroke(new BasicStroke(1.9f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        switch (nama) {
            case "anggota" -> {
                g2.draw(new Ellipse2D.Float(8, 3.5f, 8, 8));
                Path2D p = new Path2D.Float();
                p.moveTo(4, 21);
                p.curveTo(4, 16, 8, 14.5, 12, 14.5);
                p.curveTo(16, 14.5, 20, 16, 20, 21);
                g2.draw(p);
            }
            case "koleksi" -> {
                g2.draw(new RoundRectangle2D.Float(5, 3, 14, 18, 3, 3));
                g2.drawLine(9, 3, 9, 21);
                g2.drawLine(12, 8, 16, 8);
                g2.drawLine(12, 12, 16, 12);
            }
            case "transaksi" -> {
                g2.drawLine(4, 8, 20, 8);
                Path2D a = new Path2D.Float();
                a.moveTo(16, 4);
                a.lineTo(20, 8);
                a.lineTo(16, 12);
                g2.draw(a);
                g2.drawLine(20, 16, 4, 16);
                Path2D b = new Path2D.Float();
                b.moveTo(8, 12);
                b.lineTo(4, 16);
                b.lineTo(8, 20);
                g2.draw(b);
            }
            case "laporan" -> {
                g2.draw(new RoundRectangle2D.Float(4, 13, 4, 8, 1.5f, 1.5f));
                g2.draw(new RoundRectangle2D.Float(10, 8, 4, 13, 1.5f, 1.5f));
                g2.draw(new RoundRectangle2D.Float(16, 3, 4, 18, 1.5f, 1.5f));
            }
            case "buku" -> {
                Path2D p = new Path2D.Float();
                p.moveTo(12, 6);
                p.curveTo(9, 3.8, 5.5, 3.5, 2.5, 4.5);
                p.lineTo(2.5, 19);
                p.curveTo(5.5, 18, 9, 18.3, 12, 20.5);
                p.curveTo(15, 18.3, 18.5, 18, 21.5, 19);
                p.lineTo(21.5, 4.5);
                p.curveTo(18.5, 3.5, 15, 3.8, 12, 6);
                g2.draw(p);
                g2.drawLine(12, 6, 12, 20);
            }
            case "keluar" -> {
                Path2D p = new Path2D.Float();
                p.moveTo(10, 4);
                p.lineTo(5, 4);
                p.lineTo(5, 20);
                p.lineTo(10, 20);
                g2.draw(p);
                g2.drawLine(10, 12, 20, 12);
                Path2D h = new Path2D.Float();
                h.moveTo(16, 8);
                h.lineTo(20, 12);
                h.lineTo(16, 16);
                g2.draw(h);
            }
            default -> {
            }
        }
        g2.dispose();
    }
}
