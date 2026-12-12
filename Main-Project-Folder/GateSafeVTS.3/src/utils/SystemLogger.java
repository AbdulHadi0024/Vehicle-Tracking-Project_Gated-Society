package utils;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class SystemLogger {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void log(String action, String performedBy, String details) {
        String timestamp = LocalDateTime.now().format(FORMATTER);
        String logLine = "[" + timestamp + "] ACTION: " + action + " | USER: " + performedBy + " | DETAILS: " + details;

        try {
            BufferedWriter writer = Files.newBufferedWriter(Paths.get(Constants.LOG_FILE), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            writer.write(logLine);
            writer.newLine();
            writer.close();
        } catch (IOException e) {
            System.out.println("Logging error: " + e.getMessage());
        }
    }
}
