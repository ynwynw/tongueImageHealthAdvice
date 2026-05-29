package com.tonguehealth.backend.util;

import java.util.UUID;


public final class TokenUtil {

    private TokenUtil() {
    }

    public static String generateToken() {
        return UUID.randomUUID().toString().replace("-", "") + UUID.randomUUID().toString().replace("-", "");
    }
}
