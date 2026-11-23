package week_03;

import java.awt.Color;
import java.awt.Font;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

/** Form Bài 3.5 - Chữ ký số ECDSA (SHA256withECDSA). */
public class frm_ECC_Signature extends JFrame {

    final ECCSignature ecdsa = new ECCSignature();

    JTextArea txt_public;
    JTextArea txt_private;
    JButton btn_generate;
    JButton btn_savekeys;
    JButton btn_loadkeys;
    JTextArea txt_message;
    JTextArea txt_signature;
    JButton btn_sign;
    JButton btn_verify;
    JLabel lbl_result;
    JLabel lbl_status;

    public frm_ECC_Signature() {
        setTitle("ECDSA Signature");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getContentPane().setLayout(null);
        taoGiaoDien();
        setSize(656, 540);
        setLocationRelativeTo(null);
    }

    private void taoGiaoDien() {
        int x = 20;
        int y = 16;

        JLabel tieuDe = GiaoDien.taoTieuDe("CHỮ KÝ SỐ ECDSA (SHA256withECDSA)", 18);
        tieuDe.setBounds(x, y, 600, 34);
        add(tieuDe);
        y += 42;

        JLabel lblPub = new JLabel("Public key:");
        lblPub.setBounds(x, y, 100, 22);
        add(lblPub);
        y += 24;

        txt_public = GiaoDien.taoVungChu(2, false);
        JScrollPane scPub = GiaoDien.boc(txt_public);
        scPub.setBounds(x, y, 600, 46);
        add(scPub);
        y += 54;

        JLabel lblPri = new JLabel("Private key:");
        lblPri.setBounds(x, y, 100, 22);
        add(lblPri);
        y += 24;

        txt_private = GiaoDien.taoVungChu(2, false);
        JScrollPane scPri = GiaoDien.boc(txt_private);
        scPri.setBounds(x, y, 600, 46);
        add(scPri);
        y += 54;

        btn_generate = new JButton("Generate Keys");
        btn_generate.setBounds(x, y, 140, 30);
        btn_generate.addActionListener(e -> xuLyTaoKhoa());
        add(btn_generate);

        btn_savekeys = new JButton("Save Keys");
        btn_savekeys.setBounds(x + 152, y, 120, 30);
        btn_savekeys.addActionListener(e -> xuLyLuuKhoa());
        add(btn_savekeys);

        btn_loadkeys = new JButton("Load Keys");
        btn_loadkeys.setBounds(x + 284, y, 120, 30);
        btn_loadkeys.addActionListener(e -> xuLyNapKhoa());
        add(btn_loadkeys);
        y += 38;

        JLabel lblMsg = new JLabel("Message:");
        lblMsg.setBounds(x, y, 100, 22);
        add(lblMsg);
        y += 24;

        txt_message = GiaoDien.taoVungChu(2, true);
        JScrollPane scMsg = GiaoDien.boc(txt_message);
        scMsg.setBounds(x, y, 600, 56);
        add(scMsg);
        y += 64;

        JLabel lblSig = new JLabel("Signature:");
        lblSig.setBounds(x, y, 100, 22);
        add(lblSig);
        y += 24;

        txt_signature = GiaoDien.taoVungChu(2, true);
        JScrollPane scSig = GiaoDien.boc(txt_signature);
        scSig.setBounds(x, y, 600, 56);
        add(scSig);
        y += 64;

        btn_sign = new JButton("Sign");
        btn_sign.setBounds(x, y + 4, 110, 30);
        btn_sign.addActionListener(e -> xuLyKySo());
        add(btn_sign);

        btn_verify = new JButton("Verify");
        btn_verify.setBounds(x + 122, y + 4, 110, 30);
        btn_verify.addActionListener(e -> xuLyXacMinh());
        add(btn_verify);

        lbl_result = new JLabel("");
        lbl_result.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lbl_result.setBounds(x + 250, y, 300, 38);
        add(lbl_result);
        y += 42;

        lbl_status = new JLabel("Bấm Generate Keys hoặc Load Keys.");
        lbl_status.setBounds(x, y, 600, 36);
        add(lbl_status);
    }

    private void hienKhoa() {
        txt_public.setText(ecdsa.layKhoaCongKhai());
        txt_private.setText(ecdsa.layKhoaRieng());
        txt_public.setCaretPosition(0);
        txt_private.setCaretPosition(0);
    }

    private void xuLyTaoKhoa() {
        try {
            ecdsa.taoKhoa();
            hienKhoa();
            lbl_status.setText("Đã tạo cặp khóa mới. Bản mã/chữ ký cũ sẽ không dùng được với khóa mới.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Không tạo được khóa: " + ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xuLyLuuKhoa() {
        if (txt_public.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Chưa có khóa để lưu.");
            return;
        }
        String noiDung = CryptoSupport.taoNoiDungTepKhoa(txt_public.getText(), txt_private.getText());
        String duongDan = FileTextIO.luuTep(this, noiDung, "ecdsa_keys.txt");
        if (duongDan != null) {
            lbl_status.setText("Đã lưu khóa vào: " + duongDan + " (giữ bí mật dòng PRIVATE).");
        }
    }

    private void xuLyNapKhoa() {
        String noiDung = FileTextIO.moTep(this);
        if (noiDung == null) {
            return;
        }
        try {
            String[] khoa = CryptoSupport.docTepKhoa(noiDung);
            ecdsa.napKhoa(khoa[0], khoa[1]);
            txt_public.setText(khoa[0]);
            txt_private.setText(khoa[1]);
            txt_public.setCaretPosition(0);
            txt_private.setCaretPosition(0);
            lbl_status.setText("Đã nạp khóa từ tệp.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Tệp khóa không hợp lệ: " + ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xuLyKySo() {
        String thongDiep = txt_message.getText();
        try {
            txt_signature.setText(ecdsa.kySo(thongDiep));
            txt_signature.setCaretPosition(0);
            lbl_result.setText("");
            lbl_status.setText("Đã ký bằng KHÓA RIÊNG. "
                    + HistoryDao.thuThem("ECDSA", "SIGN", thongDiep.length(), true));
        } catch (Exception ex) {
            HistoryDao.thuThem("ECDSA", "SIGN", thongDiep.length(), false);
            JOptionPane.showMessageDialog(this, "Ký thất bại: " + ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xuLyXacMinh() {
        String thongDiep = txt_message.getText();
        try {
            boolean hopLe = ecdsa.xacMinh(thongDiep, txt_signature.getText());
            lbl_result.setText(hopLe ? "VALID" : "INVALID");
            lbl_result.setForeground(hopLe ? new Color(0, 128, 0) : Color.RED);
            lbl_status.setText("Đã xác minh bằng KHÓA CÔNG KHAI. "
                    + HistoryDao.thuThem("ECDSA", "VERIFY", thongDiep.length(), hopLe));
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Xác minh thất bại: " + ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frm_ECC_Signature().setVisible(true));
    }
}
