package com.string.code;

import java.security.SecureRandom;

/**
 * @author Naveen K Wodeyar
 * @date 02-Dec-2026
 */

public class AsciiAlgorithmPasswordGenerator {

    private static final int CATEGORY_COUNT = 4; // 0: upper, 1: lower, 2: digit, 3: symbol
    private static final SecureRandom RANDOM = new SecureRandom();

    public static String generate(int length) {
        if (length < CATEGORY_COUNT) {
            throw new IllegalArgumentException("Length must be at least " + CATEGORY_COUNT + ".");
        }

        char[] password = new char[length];

        // 1. Guarantee one character from each category via ASCII arithmetic
        for (int c = 0; c < CATEGORY_COUNT; c++) {
            password[c] = charFromCategory(c);
        }

        // 2. Fill remaining positions by picking a random category and generating a char
        for (int i = CATEGORY_COUNT; i < length; i++) {
            int category = RANDOM.nextInt(CATEGORY_COUNT);
            password[i] = charFromCategory(category);
        }

        // 3. Fisher-Yates shuffle so category placement is not fixed
        for (int i = length - 1; i > 0; i--) {
            int j = RANDOM.nextInt(i + 1);
            char tmp = password[i];
            password[i] = password[j];
            password[j] = tmp;
        }

        return new String(password);
    }

    private static char charFromCategory(int category) {
        return switch (category) {
            case 0 -> (char) ('A' + RANDOM.nextInt(26));
            case 1 -> (char) ('a' + RANDOM.nextInt(26));
            case 2 -> (char) ('0' + RANDOM.nextInt(10));
            case 3 -> randomAsciiSymbol();
            default -> throw new IllegalArgumentException("Unknown category: " + category);
        };
    }

    // Printable ASCII punctuation ranges:
    // 33..47 (15 chars), 58..64 (7 chars), 91..96 (6 chars), 123..126 (4 chars) -> 32 total
    private static char randomAsciiSymbol() {
        int index = RANDOM.nextInt(32);
        if (index < 15) {
            return (char) (33 + index);
        } else if (index < 22) {
            return (char) (58 + (index - 15));
        } else if (index < 28) {
            return (char) (91 + (index - 22));
        } else {
            return (char) (123 + (index - 28));
        }
    }

    public static void main(String[] args) {
        System.out.println(generate(16));
    }
}