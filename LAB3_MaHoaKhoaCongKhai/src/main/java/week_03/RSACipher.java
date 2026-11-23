package week_03;

import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.MGF1ParameterSpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import javax.crypto.Cipher;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource;

/**
 * RSA với đệm OAEP (SHA-256). Mã hóa bằng KHÓA CÔNG KHAI, giải mã bằng KHÓA RIÊNG.
 * RSA chỉ mã hóa được thông điệp ngắn: tối đa 190 byte (khóa 2048 bit) hoặc 318 byte (3072 bit).
 */
public final class RSACipher {

    private static final String THUAT_TOAN = "RSA/ECB/OAEPWithSHA-256AndMGF1Padding";
    private static final OAEPParameterSpec OAEP = new OAEPParameterSpec(
            "SHA-256", "MGF1", MGF1ParameterSpec.SHA256, PSource.PSpecified.DEFAULT);

    private PublicKey khoaCongKhai;
    private PrivateKey khoaRieng;
    private int soBit;

    /** Tạo cặp khóa mới 2048 hoặc 3072 bit. */
    public void taoKhoa(int soBitMoi) throws Exception {
        if (soBitMoi != 2048 && soBitMoi != 3072) {
            throw new IllegalArgumentException("Chỉ chọn 2048 hoặc 3072 bit.");
        }
        KeyPairGenerator boSinh = KeyPairGenerator.getInstance("RSA");
        boSinh.initialize(soBitMoi);
        KeyPair cap = boSinh.generateKeyPair();
        khoaCongKhai = cap.getPublic();
        khoaRieng = cap.getPrivate();
        soBit = soBitMoi;
    }

    public boolean coKhoa() {
        return khoaCongKhai != null && khoaRieng != null;
    }

    public int laySoBit() {
        return soBit;
    }

    /** Số byte tối đa mã hóa được với OAEP-SHA256: k - 2*32 - 2. */
    public int gioiHanBanRo() {
        return soBit / 8 - 66;
    }

    public String maHoa(String banRo) throws Exception {
        if (khoaCongKhai == null) {
            throw new IllegalStateException("Chưa có khóa: bấm Generate Keys trước.");
        }
        byte[] duLieu = CryptoSupport.sangUtf8(banRo);
        if (duLieu.length > gioiHanBanRo()) {
            throw new IllegalArgumentException("Bản rõ " + duLieu.length + " byte vượt giới hạn "
                    + gioiHanBanRo() + " byte của RSA-" + soBit
                    + ". Văn bản dài hãy dùng RSA + AES (bài 3.4).");
        }
        Cipher c = Cipher.getInstance(THUAT_TOAN);
        c.init(Cipher.ENCRYPT_MODE, khoaCongKhai, OAEP);
        return CryptoSupport.sangBase64(c.doFinal(duLieu));
    }

    public String giaiMa(String banMa) throws Exception {
        if (khoaRieng == null) {
            throw new IllegalStateException("Chưa có khóa riêng.");
        }
        Cipher c = Cipher.getInstance(THUAT_TOAN);
        c.init(Cipher.DECRYPT_MODE, khoaRieng, OAEP);
        return CryptoSupport.tuUtf8(c.doFinal(CryptoSupport.tuBase64(banMa)));
    }

    public String layKhoaCongKhai() {
        return CryptoSupport.sangBase64(khoaCongKhai.getEncoded());
    }

    public String layKhoaRieng() {
        return CryptoSupport.sangBase64(khoaRieng.getEncoded());
    }

    public void napKhoa(String pub, String pri) throws Exception {
        KeyFactory kf = KeyFactory.getInstance("RSA");
        khoaCongKhai = kf.generatePublic(new X509EncodedKeySpec(CryptoSupport.tuBase64(pub)));
        khoaRieng = pri.isBlank() ? null
                : kf.generatePrivate(new PKCS8EncodedKeySpec(CryptoSupport.tuBase64(pri)));
        soBit = ((RSAPublicKey) khoaCongKhai).getModulus().bitLength();
    }
}
