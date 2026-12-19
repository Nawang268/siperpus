package siperpus.util;

import siperpus.model.Petugas;

/** Menyimpan petugas yang sedang login. */
public final class Sesi {
    private static Petugas petugas;

    private Sesi() {
    }

    public static Petugas getPetugas() { return petugas; }
    public static void setPetugas(Petugas p) { petugas = p; }
}
