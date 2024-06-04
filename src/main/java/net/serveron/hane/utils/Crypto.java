package net.serveron.hane.utils;

import java.util.Base64;

public class Crypto {
    private static final byte[] KEY = {0x12, 0x34, 0x56, 0x78};

    public static String encrypt(String ipAddress) {
        byte[] bytes = ipAddress.getBytes();
        for (int i = 0; i < bytes.length; i++) {
            bytes[i] ^= KEY[i % KEY.length];
        }
        byte[] encryptedBytes = Base64.getEncoder().encode(bytes);
        return new String(encryptedBytes);
    }

    public static String decrypt(String encryptedIpAddress) {
        byte[] encryptedBytes = encryptedIpAddress.getBytes();
        byte[] bytes = Base64.getDecoder().decode(encryptedBytes);
        for (int i = 0; i < bytes.length; i++) {
            bytes[i] ^= KEY[i % KEY.length];
        }
        return new String(bytes);
    }
}
