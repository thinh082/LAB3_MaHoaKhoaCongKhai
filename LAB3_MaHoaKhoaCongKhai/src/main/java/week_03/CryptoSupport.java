package week_03;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/** Hàm tiện ích dùng chung cho Lab 3: Base64, UTF-8, số ngẫu nhiên, AES-GCM, HKDF, tệp khóa. */
public final class CryptoSupport {

    private static final SecureRandom NGAU_NHIEN = new SecureRandom();

    private CryptoSupport() {
    }

    public static byte[] taoByteNgauNhien(int n) {
        byte[] b = new byte[n];
        NGAU_NHIEN.nextBytes(b);
        return b;
    }

    public static String sangBase64(byte[] duLieu) {
        return Base64.getEncoder().encodeToString(duLieu);
    }

    /** Base64 -> byte (bỏ qua dấu xuống dòng, khoảng trắng). */
    public static byte[] tuBase64(String chuoi) {
        try {
            return Base64.getDecoder().decode(chuoi.replaceAll("\\s+", ""));
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Dữ liệu không phải Base64 hợp lệ.");
        }
    }

    public static byte[] sangUtf8(String s) {
        return s.getBytes(StandardCharsets.UTF_8);
    }

    public static String tuUtf8(byte[] b) {
        return new String(b, StandardCharsets.UTF_8);
    }

    /** Ghép các mảng byte nối tiếp nhau. */
    public static byte[] noiMang(byte[]... phan) {
        int tong = 0;
        for (byte[] p : phan) {
            tong += p.length;
        }
        byte[] ketQua = new byte[tong];
        int viTri = 0;
        for (byte[] p : phan) {
            System.arraycopy(p, 0, ketQua, viTri, p.length);
            viTri += p.length;
        }
        return ketQua;
    }

    /** Cắt đoạn [tu, den) của mảng, báo lỗi rõ ràng nếu bản mã quá ngắn. */
    public static byte[] catMang(byte[] duLieu, int tu, int den) {
        if (den > duLieu.length || tu > den) {
            throw new IllegalArgumentException("Bản mã quá ngắn hoặc bị hỏng.");
        }
        return Arrays.copyOfRange(duLieu, tu, den);
    }

    /** AES-256-GCM mã hóa (khóa 32 byte, nonce 12 byte). Kết quả có kèm tag 16 byte chống sửa. */
    public static byte[] aesGcmMaHoa(byte[] khoa, byte[] nonce, byte[] banRo) throws Exception {
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.ENCRYPT_MODE, new SecretKeySpec(khoa, "AES"), new GCMParameterSpec(128, nonce));
        return c.doFinal(banRo);
    }

    /** AES-256-GCM giải mã; sai khóa hoặc bản mã bị sửa -> ném AEADBadTagException. */
    public static byte[] aesGcmGiaiMa(byte[] khoa, byte[] nonce, byte[] duLieu) throws Exception {
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding");
        c.init(Cipher.DECRYPT_MODE, new SecretKeySpec(khoa, "AES"), new GCMParameterSpec(128, nonce));
        return c.doFinal(duLieu);
    }

    /** HKDF-SHA256 (RFC 5869): biến bí mật chung ECDH thành khóa AES 32 byte. */
    public static byte[] hkdf(byte[] biMat, byte[] salt, byte[] info) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(salt, "HmacSHA256"));
        byte[] prk = mac.doFinal(biMat);
        mac.init(new SecretKeySpec(prk, "HmacSHA256"));
        mac.update(info);
        mac.update((byte) 1);
        return Arrays.copyOf(mac.doFinal(), 32);
    }

    /** Nội dung tệp khóa: dòng 1 PUBLIC=..., dòng 2 PRIVATE=... (Base64). */
    public static String taoNoiDungTepKhoa(String pub, String pri) {
        return "PUBLIC=" + pub.trim() + "\n" + "PRIVATE=" + pri.trim() + "\n";
    }

    /** Đọc tệp khóa -> {public, private}; private có thể rỗng nếu tệp chỉ chứa khóa công khai. */
    public static String[] docTepKhoa(String noiDung) {
        String pub = null;
        String pri = "";
        for (String dong : noiDung.split("\\R")) {
            if (dong.startsWith("PUBLIC=")) {
                pub = dong.substring(7).trim();
            } else if (dong.startsWith("PRIVATE=")) {
                pri = dong.substring(8).trim();
            }
        }
        if (pub == null) {
            throw new IllegalArgumentException("Tệp khóa phải có dòng PUBLIC=...");
        }
        return new String[] {pub, pri};
    }
}
