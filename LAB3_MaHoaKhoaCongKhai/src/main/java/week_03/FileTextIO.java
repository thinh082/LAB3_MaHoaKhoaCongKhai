package week_03;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Mở và lưu tệp văn bản .txt (UTF-8) cho các JFrame Form.
 * Các hàm trả về nội dung/đường dẫn nếu thành công, trả về null nếu người dùng bấm Cancel hoặc bị lỗi.
 */
public final class FileTextIO {

    private FileTextIO() {
    }

    /** Hộp thoại Open chung: trả về nội dung tệp (UTF-8) hoặc null nếu Cancel/lỗi. */
    public static String moTep(JFrame cha) {
        JFileChooser hopChon = new JFileChooser();
        hopChon.setFileFilter(new FileNameExtensionFilter("Text file (*.txt)", "txt"));
        if (hopChon.showOpenDialog(cha) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        try {
            return Files.readString(hopChon.getSelectedFile().toPath(), StandardCharsets.UTF_8);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(cha, "Không đọc được tệp: " + ex.getMessage(),
                    "Lỗi mở tệp", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    /** Hộp thoại Save chung: ghi chuỗi noiDung ra tệp (tự thêm .txt nếu thiếu), trả về đường dẫn hoặc null. */
    public static String luuTep(JFrame cha, String noiDung, String tenMacDinh) {
        JFileChooser hopChon = new JFileChooser();
        hopChon.setSelectedFile(new File(tenMacDinh));
        if (hopChon.showSaveDialog(cha) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        File tep = hopChon.getSelectedFile();
        if (!tep.getName().toLowerCase().endsWith(".txt")) {
            tep = new File(tep.getParentFile(), tep.getName() + ".txt");
        }
        try {
            Files.writeString(tep.toPath(), noiDung, StandardCharsets.UTF_8);
            return tep.getAbsolutePath();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(cha, "Không lưu được tệp: " + ex.getMessage(),
                    "Lỗi lưu tệp", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }
}
