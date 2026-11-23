package week_03;

import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;

/** Form hiển thị lịch sử thao tác từ bảng dbo.History trong SQL Server. */
public class frm_LichSu extends JFrame {

    JTable tbl_history;
    JButton btn_refresh;
    JLabel lbl_status;

    public frm_LichSu() {
        setTitle("Lịch sử thao tác (SQL Server)");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getContentPane().setLayout(null);
        taoGiaoDien();
        setSize(816, 405);
        setLocationRelativeTo(null);
        tbl_history.setModel(HistoryDao.taoBangRong());
        taiDuLieu();
    }

    private void taoGiaoDien() {
        int x = 20;
        int y = 16;

        JLabel tieuDe = GiaoDien.taoTieuDe("LỊCH SỬ THAO TÁC - BẢNG DBO.HISTORY", 18);
        tieuDe.setBounds(x, y, 760, 34);
        add(tieuDe);
        y += 42;

        tbl_history = new JTable();
        JScrollPane cuon = new JScrollPane(tbl_history);
        cuon.setBounds(x, y, 760, 260);
        add(cuon);
        y += 270;

        btn_refresh = new JButton("Tải lại");
        btn_refresh.setBounds(x, y, 110, 30);
        btn_refresh.addActionListener(e -> xuLyTaiLai());
        add(btn_refresh);

        lbl_status = new JLabel("Đang tải...");
        lbl_status.setBounds(x + 122, y + 4, 638, 22);
        add(lbl_status);
    }

    /** Đọc 50 dòng mới nhất từ SQL Server và hiện lên JTable. */
    void taiDuLieu() {
        try {
            tbl_history.setModel(HistoryDao.docMoiNhat(50));
            lbl_status.setText("Đã tải " + tbl_history.getRowCount() + " dòng mới nhất từ dbo.History.");
        } catch (SQLException ex) {
            lbl_status.setText("Không đọc được lịch sử: " + ex.getMessage());
        }
    }

    private void xuLyTaiLai() {
        taiDuLieu();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frm_LichSu().setVisible(true));
    }
}
