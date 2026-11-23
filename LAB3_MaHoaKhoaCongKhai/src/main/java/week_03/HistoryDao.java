package week_03;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.table.DefaultTableModel;

/** Ghi / đọc bảng dbo.History (LAB3_MaHoaKhoaCongKhai). Chỉ lưu độ dài dữ liệu và kết quả, không lưu khóa. */
public final class HistoryDao {

    private HistoryDao() {
    }

    /** thaoTac: ENCRYPT, DECRYPT, SIGN hoặc VERIFY (ràng buộc CHECK trong SQL). */
    public static void them(String thuatToan, String thaoTac, int doDai, boolean thanhCong) throws SQLException {
        String sql = "INSERT INTO dbo.History(Algorithm, Operation, InputLength, Success) VALUES (?, ?, ?, ?)";
        try (Connection con = DbConfig.moKetNoi(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, thuatToan);
            ps.setString(2, thaoTac);
            ps.setInt(3, doDai);
            ps.setBoolean(4, thanhCong);
            ps.executeUpdate();
        }
    }

    public static String thuThem(String thuatToan, String thaoTac, int doDai, boolean thanhCong) {
        if (!DbConfig.daSanSang()) {
            return "(Chưa kết nối SQL Server - chưa lưu lịch sử)";
        }
        try {
            them(thuatToan, thaoTac, doDai, thanhCong);
            return "(Đã lưu lịch sử SQL Server)";
        } catch (SQLException ex) {
            return "(Lỗi lưu lịch sử: " + ex.getMessage() + ")";
        }
    }

    public static DefaultTableModel taoBangRong() {
        return new DefaultTableModel(
                new Object[] {"Id", "Thời gian", "Thuật toán", "Thao tác", "Độ dài vào", "Thành công"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static DefaultTableModel docMoiNhat(int top) throws SQLException {
        DefaultTableModel bang = taoBangRong();
        String sql = "SELECT TOP (?) Id, CreatedAt, Algorithm, Operation, InputLength, Success "
                + "FROM dbo.History ORDER BY Id DESC";
        try (Connection con = DbConfig.moKetNoi(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, top);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    bang.addRow(new Object[] {
                        rs.getLong(1),
                        rs.getTimestamp(2),
                        rs.getString(3),
                        rs.getString(4),
                        rs.getInt(5),
                        rs.getBoolean(6) ? "Có" : "Không"
                    });
                }
            }
        }
        return bang;
    }
}
