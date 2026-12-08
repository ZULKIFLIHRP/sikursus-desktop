
package report;

import config.Database;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.Date;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JOptionPane;

import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.util.JRLoader;
import net.sf.jasperreports.view.JasperViewer;

public class ReportService {

    // ==========================================
    // LAPORAN PESERTA
    // ==========================================
    public static void tampilkanLaporanPeserta() {

        try (Connection conn = Database.getConnection();
             InputStream reportStream = ReportService.class
                     .getResourceAsStream("/report/laporan_peserta.jasper")) {

            if (reportStream == null) {
                throw new IllegalStateException(
                    "File laporan_peserta.jasper tidak ditemukan!"
                );
            }

            JasperPrint print = JasperFillManager.fillReport(
                reportStream,
                null,
                conn
            );

            if (print.getPages().isEmpty()) {
                JOptionPane.showMessageDialog(
                    null,
                    "Data laporan peserta tidak ditemukan."
                );
                return;
            }

            JasperViewer.viewReport(print, false);

        } catch (Exception ex) {

            ex.printStackTrace();

            JOptionPane.showMessageDialog(
                null,
                "Gagal mencetak laporan peserta: " + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }


    // ==========================================
    // LAPORAN PENDAFTARAN
    // ==========================================
    public static void cetakPendaftaran(int idPendaftaran) {

        try (Connection conn = Database.getConnection();
             InputStream reportStream = ReportService.class
                     .getResourceAsStream("/report/laporan_pendaftaran.jasper")) {

            if (reportStream == null) {
                throw new IllegalStateException(
                    "File laporan_pendaftaran.jasper tidak ditemukan!"
                );
            }

            Map<String, Object> params = new HashMap<>();

            params.put("P_ID_PENDAFTARAN", idPendaftaran);

            JasperPrint print = JasperFillManager.fillReport(
                reportStream,
                params,
                conn
            );

            if (print.getPages().isEmpty()) {
                JOptionPane.showMessageDialog(
                    null,
                    "Data laporan pendaftaran tidak ditemukan."
                );
                return;
            }

            JasperViewer.viewReport(print, false);

        } catch (Exception ex) {

            ex.printStackTrace();

            JOptionPane.showMessageDialog(
                null,
                "Gagal mencetak laporan pendaftaran: " + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }


    // ==========================================
    // LAPORAN PEMBAYARAN BERDASARKAN RENTANG TANGGAL
    // ==========================================
    public static void cetakLaporanPembayaran(
            Date tanggalAwal,
            Date tanggalAkhir) {

        try (Connection conn = Database.getConnection();
             InputStream reportStream = ReportService.class
                     .getResourceAsStream("/report/laporan_pembayaran.jasper")) {

            if (reportStream == null) {
                throw new IllegalStateException(
                    "File laporan_pembayaran.jasper tidak ditemukan!"
                );
            }

            if (tanggalAwal == null || tanggalAkhir == null) {
                JOptionPane.showMessageDialog(
                    null,
                    "Tanggal awal dan tanggal akhir wajib diisi."
                );
                return;
            }

            if (tanggalAwal.after(tanggalAkhir)) {
                JOptionPane.showMessageDialog(
                    null,
                    "Tanggal awal tidak boleh lebih besar dari tanggal akhir."
                );
                return;
            }

            Map<String, Object> params = new HashMap<>();

            params.put("P_TANGGAL_AWAL", tanggalAwal);
            params.put("P_TANGGAL_AKHIR", tanggalAkhir);

            JasperPrint print = JasperFillManager.fillReport(
                reportStream,
                params,
                conn
            );

            if (print.getPages().isEmpty()) {
                JOptionPane.showMessageDialog(
                    null,
                    "Data laporan pembayaran tidak ditemukan."
                );
                return;
            }

            JasperViewer.viewReport(print, false);

        } catch (Exception ex) {

            ex.printStackTrace();

            JOptionPane.showMessageDialog(
                null,
                "Gagal mencetak laporan pembayaran: " + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }


    // ==========================================
    // CETAK KUITANSI PEMBAYARAN
    // ==========================================
    public static void cetakKuitansiPembayaran(int idPembayaran) {

        // Validasi ID pembayaran
        if (idPembayaran <= 0) {
            JOptionPane.showMessageDialog(
                null,
                "ID pembayaran tidak valid!",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try (Connection conn = Database.getConnection()) {

            JasperReport jasperReport;

            // Utamakan file JRXML agar perubahan terbaru digunakan
            try (InputStream jrxmlStream = ReportService.class
                    .getResourceAsStream(
                        "/report/kuitansi_pembayaran.jrxml"
                    )) {

                if (jrxmlStream != null) {

                    // Compile JRXML
                    jasperReport = JasperCompileManager.compileReport(
                        jrxmlStream
                    );

                } else {

                    // Gunakan file JASPER jika JRXML tidak tersedia
                    try (InputStream jasperStream = ReportService.class
                            .getResourceAsStream(
                                "/report/kuitansi_pembayaran.jasper"
                            )) {

                        if (jasperStream == null) {
                            throw new IllegalStateException(
                                "File kuitansi_pembayaran.jrxml "
                                + "dan kuitansi_pembayaran.jasper "
                                + "tidak ditemukan!"
                            );
                        }

                        jasperReport = (JasperReport)
                            JRLoader.loadObject(jasperStream);
                    }
                }
            }

            // Kirim parameter ID pembayaran
            Map<String, Object> params = new HashMap<>();

            params.put("P_ID_PEMBAYARAN", idPembayaran);

            // Isi laporan menggunakan koneksi database
            JasperPrint print = JasperFillManager.fillReport(
                jasperReport,
                params,
                conn
            );

            // Periksa hasil laporan
            if (print.getPages().isEmpty()) {

                JOptionPane.showMessageDialog(
                    null,
                    "Data kuitansi pembayaran tidak ditemukan "
                    + "untuk ID Pembayaran: " + idPembayaran,
                    "Informasi",
                    JOptionPane.INFORMATION_MESSAGE
                );

                return;
            }

            // Tampilkan kuitansi
            JasperViewer.viewReport(print, false);

        } catch (Exception ex) {

            ex.printStackTrace();

            JOptionPane.showMessageDialog(
                null,
                "Gagal mencetak kuitansi pembayaran: "
                + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
