package filehandlers;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public abstract class FileHandler {
    protected String filePath;

    // Constructor : Save paths and checks if file exists
    public FileHandler(String filePath) {
        this.filePath = filePath;
        ensureFileExists();

    }

    // Creates folders and files if missing
    protected void ensureFileExists() {
        try {
            File file = new File(filePath);
            File parentDir = file.getParentFile();
            if (parentDir != null) Files.createDirectories(parentDir.toPath());
            if (!file.exists()) Files.createFile(file.toPath());
        } catch (IOException e) {
            System.out.println("Error initializing files: " + e.getMessage());
        }
    }

    // Append Lines at the bottom of CSV
    public void appendLine(String line) {
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(filePath), StandardCharsets.UTF_8,
                    java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND)) {
            writer.write(line);
            writer.newLine();
        } catch (IOException e) {
            System.out.println("Error writing to file: " + e.getMessage());
        }
    }

    // Reads entire file line by line in memory
    public List<String> readAllLines() {
        List<String> lines = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(Paths.get(filePath), StandardCharsets.UTF_8)) {
            String currentLine;
            while ((currentLine = reader.readLine()) != null) {
                if(!currentLine.trim().isEmpty()){
                    lines.add(currentLine);     
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        }
        return lines;
    }

    // Over writes and updates lines of text
    public void overwriteAll(List<String> lines) {
        try (BufferedWriter writer = Files.newBufferedWriter(Paths.get(filePath), StandardCharsets.UTF_8,
                    java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.TRUNCATE_EXISTING)) {
            for(String line : lines){
                writer.write(line);
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error Overwriting file: " + e.getMessage());
        }
    }
}
