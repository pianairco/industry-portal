package ir.piana.business.portal.utils;

import java.security.SecureRandom;
import java.util.Base64;

public class SecureRandomUtil {
    private static final SecureRandom secureRandom = new SecureRandom();
    private static final Base64.Encoder base64UrlEncoder = Base64.getUrlEncoder().withoutPadding();

    /**
     * Generate a secure random Base64 URL-safe string.
     * @param length number of random bytes (not the final string length).
     */
    public static String randomBase64Url(int length) {
        byte[] randomBytes = new byte[length];
        secureRandom.nextBytes(randomBytes);
        return base64UrlEncoder.encodeToString(randomBytes);
    }

    public static void main(String[] args) {
        System.out.println(SecureRandomUtil.randomBase64Url(32));
    }
}
