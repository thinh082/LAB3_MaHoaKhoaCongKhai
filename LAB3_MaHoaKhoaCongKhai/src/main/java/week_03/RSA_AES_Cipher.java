package week_03;

import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.interfaces.RSAKey;
import java.security.spec.MGF1ParameterSpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import javax.crypto.Cipher;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource;

/**
 * Hệ mã lai RSA + AES: AES-256-GCM mã hóa văn bản dài (nhanh), RSA-OAEP chỉ mã hóa KHÓA AES 32 byte.
 * Bản mã = Base64( khóa AES đã bọc RSA || nonce 12 || dữ liệu AES-GCM ).
 */
public final class RSA_AES_Cipher {

    private static final String RSA = "RSA/ECB/OAEPWithSHA-256AndMGF1Padding";
    private static final OAEPParameterSpec OAEP = new OAEPParameterSpec(
            "SHA-256", "MGF1", MGF1ParameterSpec.SHA256, PSource.PSpecified.DEFAULT);

    private PublicKey khoaCongKhai;
    private PrivateKey khoaRieng;

    public void taoKhoa() throws Exception {
        KeyPairGenerator boSinh = KeyPairGenerator.getInstance("RSA");
        boSinh.initialize(2048);
        KeyPair cap = boSinh.generateKeyPair();
        khoaCongKhai = cap.getPublic();
        khoaRieng = cap.getPrivate();
    }

    public String maHoa(String banRo) throws Exception {
        if (khoaCongKhai == null) {
            throw new IllegalStateException("Chưa có khóa: bấm Generate Keys hoặc Load Keys.");
        }
        byte[] khoaAes = CryptoSupport.taoByteNgauNhien(32);
        byte[] nonce = CryptoSupport.taoByteNgauNhien(12);
        byte[] duLieu = CryptoSupport.aesGcmMaHoa(khoaAes, nonce, CryptoSupport.sangUtf8(banRo));
        Cipher rsa = Cipher.getInstance(RSA);
        rsa.init(Cipher.ENCRYPT_MODE, khoaCongKhai, OAEP);
        byte[] khoaBoc = rsa.doFinal(khoaAes);
        return CryptoSupport.sangBase64(CryptoSupport.noiMang(khoaBoc, nonce, duLieu));
    }

    public String giaiMa(String banMa) throws Exception {
        if (khoaRieng == null) {
            throw new IllegalStateException("Chưa có khóa riêng.");
        }
        int doDaiBoc = ((RSAKey) khoaRieng).getModulus().bitLength() / 8;
        byte[] tatCa = CryptoSupport.tuBase64(banMa);
        byte[] khoaBoc = CryptoSupport.catMang(tatCa, 0, doDaiBoc);
        byte[] nonce = CryptoSupport.catMang(tatCa, doDaiBoc, doDaiBoc + 12);
        byte[] duLieu = CryptoSupport.catMang(tatCa, doDaiBoc + 12, tatCa.length);
        Cipher rsa = Cipher.getInstance(RSA);
        rsa.init(Cipher.DECRYPT_MODE, khoaRieng, OAEP);
        byte[] khoaAes = rsa.doFinal(khoaBoc);
        return CryptoSupport.tuUtf8(CryptoSupport.aesGcmGiaiMa(khoaAes, nonce, duLieu));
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
    }

    /** Đổi 1 ký tự ở giữa bản mã để kiểm tra tính toàn vẹn của AES-GCM. */
    public static String suaMotKyTu(String banMa) {
        int i = banMa.length() / 2;
        char thayThe = banMa.charAt(i) == 'A' ? 'B' : 'A';
        return banMa.substring(0, i) + thayThe + banMa.substring(i + 1);
    }
}
