package com.praktikum.testing.otomation.utils;

import java.util.Random;

/**
 * Utility class untuk generate test data otomatis
 */
public class TestDataGenerator {

    private static final String[] FIRST_NAMES = {
            "John", "Jane", "Michael", "Sarah",
            "David", "Lisa", "Robert", "Maria"
    };

    private static final String[] LAST_NAMES = {
            "Smith", "Johnson", "Williams", "Brown",
            "Jones", "Garcia", "Miller", "Davis"
    };

    private static final Random random = new Random();

    // ================= EMAIL =================

    public static String generateRandomEmail() {
        return "testuser"
                + System.currentTimeMillis()
                + random.nextInt(1000)
                + "@test.com";
    }

    public static String generateInvalidEmail() {
        return "invalidemail";
    }

    // ================= NAME =================

    public static String generateRandomFirstName() {
        return FIRST_NAMES[random.nextInt(FIRST_NAMES.length)];
    }

    public static String generateRandomLastName() {
        return LAST_NAMES[random.nextInt(LAST_NAMES.length)];
    }

    public static String generateNameWithSpecialChars() {
        return "Test@#$%User";
    }

    public static String generateLongName() {
        return "A".repeat(100); // boundary testing (100 chars)
    }

    // ================= PASSWORD =================

    public static String generateRandomPassword() {
        return "Test@" + System.currentTimeMillis();
    }

    public static String generateWeakPassword() {
        return "123";
    }
}
