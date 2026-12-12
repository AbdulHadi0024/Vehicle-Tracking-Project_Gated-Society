package utils;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DateTimeUtil {

    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    // Returns the current date and time
    public static LocalDateTime getCurrentDateTime() {
        return LocalDateTime.now();
    }

    // Returns how many minutes passed between entry and exit
    public static long calculateDuration(LocalDateTime entryTime, LocalDateTime exitTime) {
        return Duration.between(entryTime, exitTime).toMinutes();
    }

    // Returns true if the vehicle stayed longer than the allowed minutes
    public static boolean isOverstay(LocalDateTime entryTime, int allowedMinutes) {
        long stayed = calculateDuration(entryTime, getCurrentDateTime());
        return stayed > allowedMinutes;
    }

    // Converts a LocalDateTime to a readable string like "25-11-2026 14:30:00"
    public static String formatDateTime(LocalDateTime dateTime) {
        return dateTime.format(FORMAT);
    }

    // Returns duration as "X hours Y minutes"
    public static String formatDuration(LocalDateTime entryTime, LocalDateTime exitTime) {
        long total = calculateDuration(entryTime, exitTime);
        long hours = total / 60;
        long mins = total % 60;
        return hours + " hr " + mins + " min";
    }
}
