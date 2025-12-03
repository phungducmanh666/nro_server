package game.server.application.util;

import java.security.SecureRandom;

public class GeneratorUtil {

    /**
     * Tạo một mảng byte ngẫu nhiên có độ dài 16.
     * 
     * @param size Kích thước của mảng byte.
     * 
     * @return Mảng byte ngẫu nhiên.
     */
    public static byte[] GenerateRandomBytes(int size) {
        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[size];
        random.nextBytes(bytes);
        return bytes;
    }

}
