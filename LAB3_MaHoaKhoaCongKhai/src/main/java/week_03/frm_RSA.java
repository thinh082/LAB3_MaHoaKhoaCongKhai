package week_03;

import java.awt.Cursor;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

/** Form Bài 3.2 - Mật mã RSA (OAEP - SHA-256). */
public class frm_RSA extends JFrame {

    final RSACipher rsa = new RSACipher();

    JComboBox<String> cbo_bits;
    JButton btn_generate;
    JLabel lbl_keyinfo;
    JTextArea txt_plaintext;
    JTextArea txt_ciphertext;
    JButton btn_encrypt;
    JButton btn_decrypt;
    JLabel lbl_status;

    public frm_RSA() {
        setTitle("RSA Cipher");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getContentPane().setLayout(null);
        taoGiaoDien();
        setSize(656, 445);
        setLocationRelativeTo(null);
    }

    private void taoGiaoDien() {
        int x = 20;
        int y = 16;

        JLabel tieuDe = GiaoDien.taoTieuDe("MẬT MÃ RSA (OAEP - SHA-256)", 18);
        tieuDe.setBounds(x, y, 600, 34);
        add(tieuDe);
        y += 42;

        JLabel lblBits = new JLabel("Key size:");
        lblBits.setBounds(x, y + 4, 70, 22);
        add(lblBits);

        cbo_bits = new JComboBox<>(new String[] {"2048", "3072"});
        cbo_bits.setBounds(x + 76, y + 1, 90, 28);
        add(cbo_bits);

        btn_generate = new JButton("Generate Keys");
        btn_generate.setBounds(x + 178, y, 130, 30);
        btn_generate.addActionListener(e -> xuLyTaoKhoa());
        add(btn_generate);

        lbl_keyinfo = new JLabel("Chưa có khóa.");
        lbl_keyinfo.setBounds(x + 318, y + 4, 282, 22);
        add(lbl_keyinfo);
        y += 38;

        JLabel lblPlain = new JLabel("Plaintext:");
        lblPlain.setBounds(x, y, 100, 22);
        add(lblPlain);
        y += 24;

        txt_plaintext = GiaoDien.taoVungChu(2, true);
        JScrollPane scPlain = GiaoDien.boc(txt_plaintext);
        scPlain.setBounds(x, y, 600, 60);
        add(scPlain);
        y += 68;

        JLabel lblCipher = new JLabel("Ciphertext:");
        lblCipher.setBounds(x, y, 100, 22);
        add(lblCipher);
        y += 24;

        txt_ciphertext = GiaoDien.taoVungChu(3, true);
        JScrollPane scCipher = GiaoDien.boc(txt_ciphertext);
        scCipher.setBounds(x, y, 600, 110);
        add(scCipher);
        y += 118;

        btn_encrypt = new JButton("Encrypt");
        btn_encrypt.setBounds(x, y, 110, 30);
        btn_encrypt.addActionListener(e -> xuLyMaHoa());
        add(btn_encrypt);

        btn_decrypt = new JButton("Decrypt");
        btn_decrypt.setBounds(x + 122, y, 110, 30);
        btn_decrypt.addActionListener(e -> xuLyGiaiMa());
        add(btn_decrypt);
        y += 38;

        lbl_status = new JLabel("Bấm Generate Keys để tạo cặp khóa.");
        lbl_status.setBounds(x, y, 600, 36);
        add(lbl_status);
    }

    private void xuLyTaoKhoa() {
        int soBit = Integer.parseInt((String) cbo_bits.getSelectedItem());
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            long batDau = System.currentTimeMillis();
            rsa.taoKhoa(soBit);
            long ms = System.currentTimeMillis() - batDau;
            lbl_keyinfo.setText("RSA-" + soBit + ": tạo khóa " + ms + " ms, tối đa "
                    + rsa.gioiHanBanRo() + " byte");
            lbl_status.setText("Đã tạo cặp khóa. Khóa công khai dùng để mã hóa, khóa riêng để giải mã.");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Không tạo được khóa: " + ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        } finally {
            setCursor(Cursor.getDefaultCursor());
        }
    }

    private void xuLyMaHoa() {
        String banRo = txt_plaintext.getText();
        if (banRo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Hãy nhập Plaintext trước khi mã hóa.");
            return;
        }
        try {
            String banMa = rsa.maHoa(banRo);
            txt_ciphertext.setText(banMa);
            txt_ciphertext.setCaretPosition(0);
            lbl_status.setText("Đã mã hóa RSA (" + banMa.length() + " ký tự Base64). "
                    + HistoryDao.thuThem("RSA", "ENCRYPT", banRo.length(), true));
        } catch (Exception ex) {
            HistoryDao.thuThem("RSA", "ENCRYPT", banRo.length(), false);
            JOptionPane.showMessageDialog(this, "Mã hóa thất bại: " + ex.getMessage(),
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xuLyGiaiMa() {
        String banMa = txt_ciphertext.getText();
        if (banMa.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Hãy nhập Ciphertext trước khi giải mã.");
            return;
        }
        try {
            String banRo = rsa.giaiMa(banMa);
            txt_plaintext.setText(banRo);
            txt_plaintext.setCaretPosition(0);
            lbl_status.setText("Đã giải mã RSA. "
                    + HistoryDao.thuThem("RSA", "DECRYPT", banMa.length(), true));
        } catch (Exception ex) {
            HistoryDao.thuThem("RSA", "DECRYPT", banMa.length(), false);
            lbl_status.setText("Giải mã RSA THẤT BẠI (sai khóa hoặc bản mã bị sửa).");
            JOptionPane.showMessageDialog(this,
                    "Giải mã thất bại: sai khóa riêng hoặc bản mã bị sửa.\n" + ex,
                    "Giải mã thất bại", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frm_RSA().setVisible(true));
    }
}
