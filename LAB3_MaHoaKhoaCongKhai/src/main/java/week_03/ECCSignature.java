package week_03;

import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.SignatureException;
import java.security.spec.ECGenParameterSpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;

/** Chữ ký số ECDSA (SHA256withECDSA, đường cong secp256r1): KÝ bằng khóa riêng, XÁC MINH bằng khóa công khai. */
public final class ECCSignature {

    private PublicKey khoaCongKhai;
    private PrivateKey khoaRieng;

    public void taoKhoa() throws Exception {
        KeyPairGenerator boSinh = KeyPairGenerator.getInstance("EC");
        boSinh.initialize(new ECGenParameterSpec("secp256r1"));
        KeyPair cap = boSinh.generateKeyPair();
        khoaCongKhai = cap.getPublic();
        khoaRieng = cap.getPrivate();
    }

    public String kySo(String thongDiep) throws Exception {
        if (khoaRieng == null) {
            throw new IllegalStateException("Chưa có khóa riêng: bấm Generate Keys hoặc Load Keys.");
        }
        Signature s = Signature.getInstance("SHA256withECDSA");
        s.initSign(khoaRieng);
        s.update(CryptoSupport.sangUtf8(thongDiep));
        return CryptoSupport.sangBase64(s.sign());
    }

    /** true = VALID: chữ ký đúng với thông điệp và khóa công khai. */
    public boolean xacMinh(String thongDiep, String chuKyBase64) throws Exception {
        if (khoaCongKhai == null) {
            throw new IllegalStateException("Chưa có khóa công khai.");
        }
        Signature s = Signature.getInstance("SHA256withECDSA");
        s.initVerify(khoaCongKhai);
        s.update(CryptoSupport.sangUtf8(thongDiep));
        try {
            return s.verify(CryptoSupport.tuBase64(chuKyBase64));
        } catch (SignatureException | IllegalArgumentException ex) {
            return false; // chữ ký sai định dạng hoặc không phải Base64 cũng là INVALID
        }
    }

    public String layKhoaCongKhai() {
        return CryptoSupport.sangBase64(khoaCongKhai.getEncoded());
    }

    public String layKhoaRieng() {
        return CryptoSupport.sangBase64(khoaRieng.getEncoded());
    }

    public void napKhoa(String pub, String pri) throws Exception {
        KeyFactory kf = KeyFactory.getInstance("EC");
        khoaCongKhai = kf.generatePublic(new X509EncodedKeySpec(CryptoSupport.tuBase64(pub)));
        khoaRieng = pri.isBlank() ? null
                : kf.generatePrivate(new PKCS8EncodedKeySpec(CryptoSupport.tuBase64(pri)));
    }
}
