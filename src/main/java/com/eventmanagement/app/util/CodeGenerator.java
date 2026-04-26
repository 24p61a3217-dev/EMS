package com.eventmanagement.app.util;

import java.security.SecureRandom;

public final class CodeGenerator {

    private static final String CHARSET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private CodeGenerator() {
    }

    public static String registrationCode() {
        StringBuilder builder = new StringBuilder("EVT-");
        for (int index = 0; index < 8; index++) {
            builder.append(CHARSET.charAt(RANDOM.nextInt(CHARSET.length())));
        }
        return builder.toString();
    }
}
