package week_03;

import java.util.Arrays;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

/** Form cấu hình và kiểm tra kết nối Microsoft SQL Server. */
public class frm_KetNoiSQL extends JFrame {

    JTextField txt_server;
    JTextField txt_port;
    JTextField txt_database;
    JTextField txt_user;
    JPasswordField txt_password;
    JButton btn_test;
    JButton btn_history;
    JLabel lbl_status;

    public frm_KetNoiSQL() {
        setTitle("Kết nối Microsoft SQL Server");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getContentPane().setLayout(null);
        taoGiaoDien();
        setSize(505, 365);
        setLocationRelativeTo(null);
    }

    private void taoGiaoDien() {
        int x = 20;
        int y = 16;

        JLabel tieuDe = GiaoDien.taoTieuDe("KẾT NỐI MICROSOFT SQL SERVER", 18);
        tieuDe.setBounds(x, y, 450, 34);
        add(tieuDe);
        y += 44;

        JLabel lblServer = new JLabel("Server:");
        lblServer.setBounds(x, y + 3, 100, 22);
        add(lblServer);
        txt_server = new JTextField("DESKTOP-5FEJ6AV");
        txt_server.setBounds(x + 110, y, 320, 28);
        add(txt_server);
        y += 36;

        JLabel lblPort = new JLabel("Port:");
        lblPort.setBounds(x, y + 3, 100, 22);
        add(lblPort);
        txt_port = new JTextField("14333");
        txt_port.setBounds(x + 110, y, 120, 28);
        add(txt_port);
        y += 36;

        JLabel lblDb = new JLabel("Database:");
        lblDb.setBounds(x, y + 3, 100, 22);
        add(lblDb);
        txt_database = new JTextField("LAB3_MaHoaKhoaCongKhai");
        txt_database.setBounds(x + 110, y, 320, 28);
        add(txt_database);
        y += 36;

        JLabel lblUser = new JLabel("User:");
        lblUser.setBounds(x, y + 3, 100, 22);
        add(lblUser);
        txt_user = new JTextField("lab3_user");
        txt_user.setBounds(x + 110, y, 320, 28);
        add(txt_user);
        y += 36;

        JLabel lblPass = new JLabel("Password:");
        lblPass.setBounds(x, y + 3, 100, 22);
        add(lblPass);
        txt_password = new JPasswordField();
        txt_password.setBounds(x + 110, y, 320, 28);
        add(txt_password);
        y += 40;

        btn_test = new JButton("Test Connection");
        btn_test.setBounds(x + 110, y, 150, 30);
        btn_test.addActionListener(e -> xuLyKiemTra());
        add(btn_test);

        btn_history = new JButton("Xem lịch sử");
        btn_history.setBounds(x + 272, y, 130, 30);
        btn_history.addActionListener(e -> xuLyXemLichSu());
        add(btn_history);
        y += 40;

        lbl_status = new JLabel("Chưa kết nối.");
        lbl_status.setBounds(x, y, 450, 44);
        add(lbl_status);
    }

    private void xuLyKiemTra() {
        char[] mk = txt_password.getPassword();
        try {
            int port = Integer.parseInt(txt_port.getText().trim());
            DbConfig.thietLap(txt_server.getText().trim(), port, txt_database.getText().trim(),
                    txt_user.getText().trim(), mk);
            lbl_status.setText("<html>" + DbConfig.kiemTra() + "</html>");
        } catch (Exception ex) {
            DbConfig.xoa();
            lbl_status.setText("<html>Kết nối thất bại: " + ex.getMessage() + "</html>");
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Không kết nối được SQL Server", JOptionPane.ERROR_MESSAGE);
        } finally {
            Arrays.fill(mk, '\0');
        }
    }

    private void xuLyXemLichSu() {
        new frm_LichSu().setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frm_KetNoiSQL().setVisible(true));
    }
}
