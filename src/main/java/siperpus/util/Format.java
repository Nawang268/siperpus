package siperpus.util;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;

/** Format dan parsing input pengguna. Kesalahan input dilempar sebagai IllegalArgumentException. */
public final class Format {
    private Format() {
    }

    public static String rupiah(int nilai) {
        return String.format(Locale.US, "Rp%,d", nilai).replace(',', '.');
    }

    public static LocalDate parseTanggal(String teks, String label) {
        try {
            return LocalDate.parse(teks == null ? "" : teks.trim());
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException(label + " harus berformat yyyy-MM-dd, contoh 2026-12-18");
        }
    }

    public static int parseAngka(String teks, String label) {
        try {
            return Integer.parseInt(teks == null ? "" : teks.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(label + " harus berupa angka bulat");
        }
    }
}
