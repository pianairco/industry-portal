package ir.piana.business.portal.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Objects;

public class PkceUtil {
    // codeChallengeMethod = "S256" or "plain"
    public static boolean verifyCodeVerifier(String codeChallenge, String method, String codeVerifier) throws NoSuchAlgorithmException {
        if ("plain".equalsIgnoreCase(method)) {
            return Objects.equals(codeChallenge, codeVerifier);
        } else if ("S256".equalsIgnoreCase(method)) {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(codeVerifier.getBytes(StandardCharsets.US_ASCII));
            String computed = Base64.getUrlEncoder().withoutPadding().encodeToString(digest);
            return Objects.equals(codeChallenge, computed);
        } else {
            return false;
        }
    }
}