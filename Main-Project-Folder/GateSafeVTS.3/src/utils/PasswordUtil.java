package utils;

public class PasswordUtil {

    // Compares two passwords safely
    public static boolean verify(String enteredPassword, String storedPassword) {
        if (enteredPassword == null || storedPassword == null) {
            return false;
        }
        return enteredPassword.trim().equals(storedPassword.trim());
    }
}
