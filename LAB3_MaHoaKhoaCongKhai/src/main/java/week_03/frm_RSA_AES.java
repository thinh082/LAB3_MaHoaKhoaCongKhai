package week_03;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

/** Form Bài 3.4 - Hệ mã lai RSA + AES-GCM (văn bản dài). */
public class frm_RSA_AES extends JFrame {

    final RSA_AES_Cipher hybrid = new RSA_AES_Cipher();

    JTextArea txt_public;
    JTextArea txt_private;
    JButton btn_generate;
    JButton btn_savekeys;
    JButton btn_loadkeys;
    JTextArea txt_plaintext;
    JTextArea txt_ciphertext;
    JButton btn_encrypt;
    JButton btn_decrypt;
    JButton btn_tamper;
    JLabel lbl_status;

    public frm_RSA_AES() {
        setTitle("RSA + AES Cipher");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getContentPane().setLayout(null);
        taoGiaoDien();
        setSize(656, 605);
        setLocationRelativeTo(null);
    }

    private void taoGiaoDien() {
        int x = 20;
        int y = 16;

        JLabel tieuDe = GiaoDien.taoTieuDe("HỆ MÃ LAI RSA + AES-GCM (VĂN BẢN DÀI)", 18);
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

        JLabel lblPlain = new JLabel("Plaintext:");
        lblPlain.setBounds(x, y, 100, 22);
        add(lblPlain);
        y += 24;

        txt_plaintext = GiaoDien.taoVungChu(3, true);
        JScrollPane scPlain = GiaoDien.boc(txt_plaintext);
        scPlain.setBounds(x, y, 600, 90);
        add(scPlain);
        y += 98;

        JLabel lblCipher = new JLabel("Ciphertext:");
        lblCipher.setBounds(x, y, 100, 22);
        add(lblCipher);
        y += 24;

        txt_ciphertext = GiaoDien.taoVungChu(3, true);
        JScrollPane scCipher = GiaoDien.boc(txt_ciphertext);
        scCipher.setBounds(x, y, 600, 90);
        add(scCipher);
        y += 98;

        btn_encrypt = new JButton("Encrypt");
        btn_encrypt.setBounds(x, y, 110, 30);
        btn_encrypt.addActionListener(e -> xuLyMaHoa());
        add(btn_encrypt);

        btn_decrypt = new JButton("Decrypt");
        btn_decrypt.setBounds(x + 122, y, 110, 30);
        btn_decrypt.addActionListener(e -> xuLyGiaiMa());
        add(btn_decrypt);

        btn_tamper = new JButton("Sửa 1 ký tự bản mã");
        btn_tamper.setBounds(x + 244, y, 180, 30);
        btn_tamper.addActionListener(e -> xuLySuaBanMa());
        add(btn_tamper);
        y += 38;

        lbl_status = new JLabel("Bấm Generate Keys hoặc Load Keys.");
        lbl_status.setBounds(x, y, 600, 36);
        add(lbl_status);
    }

    private void hienKhoa() {
        txt_public.setText(hybrid.layKhoaCongKhai());
        txt_private.setText(hybrid.layKhoaRieng());
        txt_public.setCaretPosition(0);
        txt_private.setCaretPosition(0);
    }

    private void xuLyTaoKhoa() {
        try {
            hybrid.taoKhoa();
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
        String duongDan = FileTextIO.luuTep(this, noiDung, "rsa_aes_keys.txt");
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
            hybrid.napKhoa(khoa[0], khoa[1]);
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

    private void xuLyMaHoa() {
        String banRo = txt_plaintext.getText();
        if (banRo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Hãy nhập Plaintext trước khi mã hóa.");
            return;
        }
        try {
            String banMa = hybrid.maHoa(banRo);
            txt_ciphertext.setText(banMa);
            txt_ciphertext.setCaretPosition(0);
            lbl_status.setText("Đã mã hóa RSA-AES (" + banMa.length() + " ký tự Base64). "
                    + HistoryDao.thuThem("RSA-AES", "ENCRYPT", banRo.length(), true));
        } catch (Exception ex) {
            HistoryDao.thuThem("RSA-AES", "ENCRYPT", banRo.length(), false);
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
            String banRo = hybrid.giaiMa(banMa);
            txt_plaintext.setText(banRo);
            txt_plaintext.setCaretPosition(0);
            lbl_status.setText("Đã giải mã RSA-AES. "
                    + HistoryDao.thuThem("RSA-AES", "DECRYPT", banMa.length(), true));
        } catch (Exception ex) {
            HistoryDao.thuThem("RSA-AES", "DECRYPT", banMa.length(), false);
            lbl_status.setText("Giải mã RSA-AES THẤT BẠI (sai khóa hoặc bản mã bị sửa).");
            JOptionPane.showMessageDialog(this,
                    "Giải mã thất bại: sai khóa riêng hoặc bản mã bị sửa.\n" + ex,
                    "Giải mã thất bại", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void xuLySuaBanMa() {
        String c = txt_ciphertext.getText();
        if (c.length() < 400) {
            JOptionPane.showMessageDialog(this, "Hãy Encrypt trước.");
            return;
        }
        int i = c.length() / 2;
        txt_ciphertext.setText(RSA_AES_Cipher.suaMotKyTu(c));
        txt_ciphertext.setCaretPosition(0);
        lbl_status.setText("Đã sửa ký tự thứ " + i + " của bản mã. Bấm Decrypt để xem AES-GCM phát hiện.");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frm_RSA_AES().setVisible(true));
    }
}
