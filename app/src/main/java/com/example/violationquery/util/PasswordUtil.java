package com.example.violationquery.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;

/**
 * 密码工具：演示环境下的本地账号使用「随机盐 + MD5」存储，
 * 存储格式为 "盐:摘要"。真实项目应替换为服务端加盐哈希（如 bcrypt/argon2）。
 */
public final class PasswordUtil {

    private static final char[] HEX = "0123456789abcdef".toCharArray();

    private PasswordUtil() {
    }

    /** 生成随机盐并通过 MD5 摘要，返回 "盐:摘要" */
    public static String hash(String raw) {
        byte[] saltBytes = new byte[8];
        new SecureRandom().nextBytes(saltBytes);
        String salt = toHex(saltBytes);
        return salt + ":" + md5(salt + raw);
    }

    /** 校验明文与已存储的 "盐:摘要" */
    public static boolean verify(String raw, String stored) {
        if (raw == null || stored == null) {
            return false;
        }
        int idx = stored.indexOf(':');
        if (idx <= 0 || idx >= stored.length() - 1) {
            return false;
        }
        String salt = stored.substring(0, idx);
        String digest = stored.substring(idx + 1);
        return digest.equalsIgnoreCase(md5(salt + raw));
    }

    private static String md5(String text) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            return toHex(md.digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            return toHex(text.getBytes(StandardCharsets.UTF_8));
        }
    }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(HEX[(b >> 4) & 0x0F]).append(HEX[b & 0x0F]);
        }
        return sb.toString();
    }
}
