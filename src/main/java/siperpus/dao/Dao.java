package siperpus.dao;

import java.sql.SQLException;
import java.util.List;

/** Kontrak generik akses data (F5): diimplementasikan AnggotaDao dan KoleksiDao. */
public interface Dao<T> {
    void simpan(T objek) throws SQLException;
    void ubah(T objek) throws SQLException;
    void hapus(T objek) throws SQLException;
    List<T> cariSemua() throws SQLException;
}
