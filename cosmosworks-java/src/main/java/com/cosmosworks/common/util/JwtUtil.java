package com.cosmosworks.common.util;

import java.security.SecureRandom;
import java.util.Base64;

public class JwtUtil {
    private static final SecureRandom RANDOM = new SecureRandom();

    public static String generateToken(String... parts) {
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            sb.append(part).append(":");
        }
        byte[] bytes = sb.toString().getBytes();
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}