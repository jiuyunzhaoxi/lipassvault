package com.example.lipassvault;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PasswordGenerator {
    private static final String UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String LOWER = "abcdefghijklmnopqrstuvwxyz";
    private static final String DIGITS = "0123456789";
    private static final String SYMBOLS = "!@#$%^&*";
    private static final SecureRandom random = new SecureRandom();

    public enum Strength {
        WEAK(8, false, false),
        MEDIUM(12, true, false),
        STRONG(16, true, true);

        final int length;
        final boolean includeSymbols;
        final boolean includeMixedCase;

        Strength(int length, boolean includeSymbols, boolean includeMixedCase) {
            this.length = length;
            this.includeSymbols = includeSymbols;
            this.includeMixedCase = includeMixedCase;
        }
    }

    public static String generatePassword(Strength strength) {
        StringBuilder password = new StringBuilder();
        List<Character> charList = new ArrayList<>();

        // 添加必选字符
        if (strength.includeMixedCase) {
            password.append(getRandomChar(UPPER));
            password.append(getRandomChar(LOWER));
        } else {
            password.append(getRandomChar(LOWER));
        }

        password.append(getRandomChar(DIGITS));

        if (strength.includeSymbols) {
            password.append(getRandomChar(SYMBOLS));
        }

        // 构建字符池
        charList.addAll(convertToList(LOWER));
        if (strength.includeMixedCase) {
            charList.addAll(convertToList(UPPER));
        }
        charList.addAll(convertToList(DIGITS));
        if (strength.includeSymbols) {
            charList.addAll(convertToList(SYMBOLS));
        }

        // 填充剩余长度
        int remainingLength = strength.length - password.length();
        for (int i = 0; i < remainingLength; i++) {
            password.append(charList.get(random.nextInt(charList.size())));
        }

        // 打乱顺序
        return shuffleString(password.toString());
    }

    public static String generatePassword() {
        return generatePassword(Strength.STRONG);
    }

    private static char getRandomChar(String source) {
        return source.charAt(random.nextInt(source.length()));
    }

    private static List<Character> convertToList(String str) {
        List<Character> list = new ArrayList<>();
        for (char c : str.toCharArray()) {
            list.add(c);
        }
        return list;
    }

    private static String shuffleString(String input) {
        List<Character> chars = convertToList(input);
        Collections.shuffle(chars, random);

        StringBuilder shuffled = new StringBuilder();
        for (char c : chars) {
            shuffled.append(c);
        }
        return shuffled.toString();
    }

    public static int calculateStrength(String password) {
        int score = 0;

        if (password.length() >= 8) score++;
        if (password.length() >= 12) score++;
        if (password.length() >= 16) score++;

        if (password.matches(".*[A-Z].*")) score++;
        if (password.matches(".*[a-z].*")) score++;
        if (password.matches(".*[0-9].*")) score++;
        if (password.matches(".*[!@#$%^&*].*")) score++;

        return Math.min(score, 10);
    }
}