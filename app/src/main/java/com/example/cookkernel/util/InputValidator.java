package com.example.cookkernel.util;

/**
 * @author Munther Moufeed
 */
public class InputValidator {
    public static boolean isValidIngredient(String input) {
        if (input == null)
            return false;
        String trimmed = input.trim();
        // Check for empty or too short
        if (trimmed.length() < 2)
            return false;
        // Check for special characters (only letters and spaces allowed)
        return trimmed.matches("[a-zA-Z ]+");
    }
}