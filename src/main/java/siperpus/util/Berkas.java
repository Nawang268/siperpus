package siperpus.util;

import java.awt.Component;
import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;

/** Bantuan berkas untuk laporan: memilih lokasi simpan PDF dan membukanya bila pengguna mau. */
public final class Berkas {
    private Berkas() {
    }

    /** Dialog "Simpan sebagai". Mengembalikan null bila dibatalkan atau bila pengguna menolak menimpa file. */
    public static File pilihSimpan(Component parent, String namaFile) {
        File folder = new File("laporan");
        JFileChooser fc = new JFileChooser(folder.isDirectory() ? folder : new File("."));
        fc.setDialogTitle("Simpan laporan sebagai PDF");
        fc.setFileFilter(new FileNameExtensionFilter("Dokumen PDF (*.pdf)", "pdf"));
        fc.setSelectedFile(new File(fc.getCurrentDirectory(), namaFile));
        if (fc.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        File file = fc.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".pdf")) {
            file = new File(file.getParentFile(), file.getName() + ".pdf");
        }
        if (file.exists() && !Pesan.konfirmasi(parent, "File " + file.getName() + " sudah ada. Timpa?")) {
            return null;
        }
        return file;
    }

    /** Setelah PDF tersimpan: beri tahu lokasinya dan tanyakan dulu apakah ingin dibuka (tidak dibuka otomatis). */
    public static void setelahSimpan(Component parent, File file) {
        if (!Pesan.konfirmasi(parent, "PDF tersimpan di:\n" + file.getAbsolutePath() + "\n\nBuka file sekarang?")) {
            return;
        }
        buka(parent, file);
    }

    public static void buka(Component parent, File file) {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                Desktop.getDesktop().open(file);
            } else {
                Pesan.info(parent, "Laporan tersimpan di:\n" + file.getAbsolutePath());
            }
        } catch (IOException e) {
            Pesan.info(parent, "Laporan tersimpan di:\n" + file.getAbsolutePath()
                    + "\n(Tidak dapat membuka otomatis: " + e.getMessage() + ")");
        }
    }
}
