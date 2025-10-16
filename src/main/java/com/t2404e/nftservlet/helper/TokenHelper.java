package com.t2404e.nftservlet.helper;

import java.security.SecureRandom;
import java.util.Base64;
import java.security.MessageDigest;
public class TokenHelper {
    private static final SecureRandom random = new SecureRandom();

    public static String randomToken() {
        byte[] bytes = new byte[32]; // 256-bit random
        random.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    public static String sha256(String token) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return Base64.getEncoder().encodeToString(md.digest(token.getBytes()));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
