package week_03;

import java.awt.Font;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/** Tiện ích tạo điều khiển Swing dùng chung cho các form Lab 3. */
public final class GiaoDien {

    private GiaoDien() {
    }

    public static JTextArea taoVungChu(int soDong, boolean choSua) {
        JTextArea vung = new JTextArea();
        vung.setRows(soDong);
        vung.setLineWrap(true);
        vung.setWrapStyleWord(false);
        vung.setEditable(choSua);
        return vung;
    }

    public static JScrollPane boc(JTextArea vung) {
        return new JScrollPane(vung);
    }

    public static JLabel taoTieuDe(String chu, int coChu) {
        JLabel nhan = new JLabel(chu);
        nhan.setFont(new Font("Segoe UI", Font.BOLD, coChu));
        return nhan;
    }
}
