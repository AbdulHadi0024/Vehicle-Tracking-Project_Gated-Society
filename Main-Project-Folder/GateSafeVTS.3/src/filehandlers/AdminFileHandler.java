package filehandlers;

import models.Admin;
import utils.Constants;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/** Reads and writes administrator accounts in CSV storage. */
public class AdminFileHandler {
    private static final String FILE = Constants.ADMINS_FILE;
    private static final String HEADER = "adminId,name,username,password";

    public List<Admin> readAllAdmins() {
        List<Admin> admins = new ArrayList<>();
        File file = new File(FILE);
        if (!file.exists()) return admins;
        try (BufferedReader reader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty() || line.startsWith("adminId,")) continue;
                Admin admin = Admin.fromCSV(line);
                if (admin != null) admins.add(admin);
            }
        } catch (Exception ignored) { }
        return admins;
    }

    public boolean saveAdmin(Admin admin) {
        File file = new File(FILE);
        File parent = file.getParentFile();
        if (parent != null) parent.mkdirs();
        boolean needsHeader = !file.exists() || file.length() == 0;
        try (BufferedWriter writer = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8,
                java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND)) {
            if (needsHeader) writer.write(HEADER);
            writer.newLine();
            writer.write(admin.toCSV());
            return true;
        } catch (Exception ignored) {
            return false;
        }
    }

    public boolean updateAdmin(Admin updatedAdmin) {
        if (updatedAdmin == null) return false;
        List<Admin> admins = readAllAdmins();
        boolean found = false;
        for (int i = 0; i < admins.size(); i++) {
            if (admins.get(i).getadminId().equals(updatedAdmin.getadminId())) {
                admins.set(i, updatedAdmin);
                found = true;
                break;
            }
        }
        if (!found) return false;

        File file = new File(FILE);
        File parent = file.getParentFile();
        if (parent != null) parent.mkdirs();
        Path tempFile = null;
        try {
            Path directory = parent == null ? Paths.get(".") : parent.toPath();
            tempFile = Files.createTempFile(directory, "admins-", ".tmp");
            try (BufferedWriter writer = Files.newBufferedWriter(tempFile, StandardCharsets.UTF_8)) {
                writer.write(HEADER);
                writer.newLine();
                for (Admin admin : admins) {
                    writer.write(admin.toCSV());
                    writer.newLine();
                }
            }
            try {
                Files.move(tempFile, file.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (java.nio.file.AtomicMoveNotSupportedException ex) {
                Files.move(tempFile, file.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }
            return true;
        } catch (Exception ex) {
            if (tempFile != null) {
                try { Files.deleteIfExists(tempFile); } catch (Exception ignored) { }
            }
            return false;
        }
    }
}
