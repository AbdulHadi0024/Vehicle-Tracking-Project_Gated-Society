package utils;

public class Validator {

    // 1. Checks if text is not null and not blank
    public static boolean isNotEmpty(String text) {
        return text != null && !text.trim().isEmpty();
    }

    // 2. Checks license plate format (letters, numbers, hyphens allowed)
    public static boolean isValidPlate(String plate) {
        if (!isNotEmpty(plate)) return false;
        String clean = plate.trim();
        // Must be between 3 and 12 characters, only letters, numbers, spaces, and hyphens
        return clean.matches("^[a-zA-Z0-9 -]{3,12}$");
    }

    // 3. Checks phone number format (digits, optional +, 10-15 chars)
    public static boolean isValidPhone(String phone) {
        if (!isNotEmpty(phone)) return false;
        String clean = phone.trim();
        return clean.matches("^[0-9+]{10,15}$");
    }
}
