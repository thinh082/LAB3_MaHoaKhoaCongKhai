package week_03;

import java.util.Scanner;

/** Bài 3.1 - RSA chạy trong cửa sổ Output (console). */
public final class RSADemo {

    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in, "UTF-8");
        System.out.println("===== BAI 3.1 - RSA (OAEP, SHA-256) =====");
        System.out.print("Nhap kich thuoc khoa (2048 hoac 3072): ");
        int soBit = Integer.parseInt(sc.nextLine().trim());
        RSACipher rsa = new RSACipher();
        long batDau = System.nanoTime();
        rsa.taoKhoa(soBit);
        System.out.printf("Da tao cap khoa RSA-%d trong %.0f ms%n",
                soBit, (System.nanoTime() - batDau) / 1e6);
        System.out.println("Khoa cong khai (Base64, " + rsa.layKhoaCongKhai().length() + " ky tu): "
                + rsa.layKhoaCongKhai().substring(0, 40) + "...");
        System.out.println("Gioi han ban ro: " + rsa.gioiHanBanRo() + " byte");
        System.out.print("Nhap ban ro: ");
        String banRo = sc.nextLine();
        String banMa = rsa.maHoa(banRo);
        System.out.println("Ban ma (Base64, " + banMa.length() + " ky tu): " + banMa);
        String giaiMa = rsa.giaiMa(banMa);
        System.out.println("Giai ma: " + giaiMa);
        System.out.println("Khoi phuc dung: " + banRo.equals(giaiMa));
    }
}
