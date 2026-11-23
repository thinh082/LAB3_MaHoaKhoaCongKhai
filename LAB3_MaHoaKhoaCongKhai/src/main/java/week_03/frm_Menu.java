package week_03;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;

/** Menu chính của LAB 3 - Mã hóa khóa công khai. */
public class frm_Menu extends JFrame {

    JButton btn_rsa;
    JButton btn_ecc;
    JButton btn_rsaaes;
    JButton btn_signature;
    JButton btn_sql;
    JButton btn_history;

    public frm_Menu() {
        setTitle("LAB 3 - Mã hóa khóa công khai");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setLayout(null);
        taoGiaoDien();
        setSize(690, 260);
        setLocationRelativeTo(null);
    }

    private void taoGiaoDien() {
        int x = 20;
        int y = 16;

        JLabel tieuDe = GiaoDien.taoTieuDe("LAB 3 - MÃ HÓA KHÓA CÔNG KHAI", 20);
        tieuDe.setBounds(x, y, 640, 38);
        add(tieuDe);
        y += 44;

        JLabel huongDan = new JLabel(
                "Chọn một bài để mở form tương ứng (bài 3.1 chạy RSADemo.java bằng Run File):");
        huongDan.setBounds(x, y, 640, 22);
        add(huongDan);
        y += 34;

        btn_rsa = new JButton("3.2 RSA (Swing)");
        btn_rsa.setBounds(x, y, 200, 30);
        btn_rsa.addActionListener(e -> new frm_RSA().setVisible(true));
        add(btn_rsa);

        btn_ecc = new JButton("3.3 ECC");
        btn_ecc.setBounds(x + 220, y, 200, 30);
        btn_ecc.addActionListener(e -> new frm_ECC().setVisible(true));
        add(btn_ecc);

        btn_rsaaes = new JButton("3.4 RSA + AES");
        btn_rsaaes.setBounds(x + 440, y, 200, 30);
        btn_rsaaes.addActionListener(e -> new frm_RSA_AES().setVisible(true));
        add(btn_rsaaes);
        y += 44;

        btn_signature = new JButton("3.5 Chữ ký ECDSA");
        btn_signature.setBounds(x, y, 200, 30);
        btn_signature.addActionListener(e -> new frm_ECC_Signature().setVisible(true));
        add(btn_signature);

        btn_sql = new JButton("Kết nối SQL Server");
        btn_sql.setBounds(x + 220, y, 200, 30);
        btn_sql.addActionListener(e -> new frm_KetNoiSQL().setVisible(true));
        add(btn_sql);

        btn_history = new JButton("Xem lịch sử");
        btn_history.setBounds(x + 440, y, 200, 30);
        btn_history.addActionListener(e -> new frm_LichSu().setVisible(true));
        add(btn_history);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frm_Menu().setVisible(true));
    }
}
