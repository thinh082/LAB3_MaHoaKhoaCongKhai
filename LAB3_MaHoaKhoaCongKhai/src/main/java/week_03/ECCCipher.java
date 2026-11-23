package week_03;

import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.spec.ECGenParameterSpec;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import javax.crypto.KeyAgreement;

/**
 * Mã hóa ECC kiểu ECIES: ECDH trên đường cong secp256r1 + HKDF-SHA256 + AES-256-GCM.
 * Mỗi lần mã hóa sinh một cặp khóa tạm (ephemeral); bí mật chung ECDH -> khóa AES.
 * Bản mã = Base64( khóa công khai tạm 91 byte || salt 16 || nonce 12 || dữ liệu AES-GCM ).
 */
public final class ECCCipher {

    private static final byte[] INFO = CryptoSupport.sangUtf8("LAB3-ECC-AESGCM");
    private static final int EPH = 91; // độ dài khóa công khai secp256r1 dạng X.509

    private PublicKey khoaCongKhai;
    private PrivateKey khoaRieng;

    private static KeyPair taoCapMoi() throws Exception {
        KeyPairGenerator boSinh = KeyPairGenerator.getInstance("EC");
        boSinh.initialize(new ECGenParameterSpec("secp256r1"));
        return boSinh.generateKeyPair();
    }

    public void taoKhoa() throws Exception {
        KeyPair cap = taoCapMoi();
        khoaCongKhai = cap.getPublic();
        khoaRieng = cap.getPrivate();
    }

    public String maHoa(String banRo) throws Exception {
        if (khoaCongKhai == null) {
            throw new IllegalStateException("Chưa có khóa: bấm Generate Keys hoặc Load Keys.");
        }
        KeyPair tam = taoCapMoi();
        KeyAgreement ka = KeyAgreement.getInstance("ECDH");
        ka.init(tam.getPrivate());
        ka.doPhase(khoaCongKhai, true);
        byte[] salt = CryptoSupport.taoByteNgauNhien(16);
        byte[] nonce = CryptoSupport.taoByteNgauNhien(12);
        byte[] khoaAes = CryptoSupport.hkdf(ka.generateSecret(), salt, INFO);
        byte[] duLieu = CryptoSupport.aesGcmMaHoa(khoaAes, nonce, CryptoSupport.sangUtf8(banRo));
        return CryptoSupport.sangBase64(CryptoSupport.noiMang(tam.getPublic().getEncoded(), salt, nonce, duLieu));
    }

    public String giaiMa(String banMa) throws Exception {
        if (khoaRieng == null) {
            throw new IllegalStateException("Chưa có khóa riêng.");
        }
        byte[] tatCa = CryptoSupport.tuBase64(banMa);
        PublicKey khoaTam = KeyFactory.getInstance("EC")
                .generatePublic(new X509EncodedKeySpec(CryptoSupport.catMang(tatCa, 0, EPH)));
        byte[] salt = CryptoSupport.catMang(tatCa, EPH, EPH + 16);
        byte[] nonce = CryptoSupport.catMang(tatCa, EPH + 16, EPH + 28);
        byte[] duLieu = CryptoSupport.catMang(tatCa, EPH + 28, tatCa.length);
        KeyAgreement ka = KeyAgreement.getInstance("ECDH");
        ka.init(khoaRieng);
        ka.doPhase(khoaTam, true);
        byte[] khoaAes = CryptoSupport.hkdf(ka.generateSecret(), salt, INFO);
        return CryptoSupport.tuUtf8(CryptoSupport.aesGcmGiaiMa(khoaAes, nonce, duLieu));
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
