package ir.piana.business.portal.utils;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.util.Base64;

public class ClientSecretUtil {
    private static final int SALT_LENGTH = 16;       // bytes
    private static final int ITERATIONS = 100_000;   // recommended
    private static final int KEY_LENGTH = 256;       // bits

    private static final SecureRandom secureRandom = new SecureRandom();

    /**
     * Generate a secure random salt.
     */
    public static byte[] generateSalt() {
        byte[] salt = new byte[SALT_LENGTH];
        secureRandom.nextBytes(salt);
        return salt;
    }

    /**
     * Hash the secret with PBKDF2 + HMAC SHA256
     * Returns Base64(salt):Base64(hash)
     */
    public static String hashSecret(String secret) throws Exception {
        byte[] salt = generateSalt();
        byte[] hash = pbkdf2(secret, salt);

        return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(hash);
    }

    /**
     * Verify a provided secret against the stored hash.
     */
    public static boolean verifySecret(String providedSecret, String storedHash) throws Exception {
        if (storedHash == null || storedHash.isBlank()) return false;

        String[] parts = storedHash.split(":");
        if (parts.length != 2) return false;

        byte[] salt = Base64.getDecoder().decode(parts[0]);
        byte[] hash = Base64.getDecoder().decode(parts[1]);

        byte[] providedHash = pbkdf2(providedSecret, salt);

        // Constant-time comparison
        if (providedHash.length != hash.length) return false;
        int result = 0;
        for (int i = 0; i < hash.length; i++) {
            result |= hash[i] ^ providedHash[i];
        }
        return result == 0;
    }

    private static byte[] pbkdf2(String secret, byte[] salt) throws Exception {
        KeySpec spec = new PBEKeySpec(secret.toCharArray(), salt, ITERATIONS, KEY_LENGTH);
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256", "BC"); // Bouncy Castle provider
        return factory.generateSecret(spec).getEncoded();
    }

    public static void main(String[] args) throws Exception {
        // Example usage
        String secret = "my-client-secret";
        String hash = hashSecret(secret);

        System.out.println("Stored hash: " + hash);
        System.out.println("Match? " + verifySecret("my-client-secret", hash));
        System.out.println("Match? " + verifySecret("wrong-secret", hash));
    }
}
