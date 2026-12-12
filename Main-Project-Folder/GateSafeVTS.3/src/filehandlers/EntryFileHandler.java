package filehandlers;

import models.Entry;
import utils.Constants;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class EntryFileHandler {

    private static final String FILE = Constants.ENTRIES_FILE;
    private static final String HEADER = "entryId,vehicleNumber,gateInId,gateOutId,guardId,entryTime,exitTime,status,visitorType,visitorDetails,allowedMinutes";

    public EntryFileHandler() {
        ensureFileExists();
    }

    private void ensureFileExists() {
        Path path = Paths.get(FILE);
        try {
            Files.createDirectories(path.getParent());
            if (!Files.exists(path) || Files.size(path) == 0) {
                Files.write(path, (HEADER + System.lineSeparator()).getBytes(StandardCharsets.UTF_8),
                        StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            }
        } catch (IOException e) {
            System.err.println("Unable to initialize entry data file: " + e.getMessage());
        }
    }

    // Appends one new entry record to the CSV file
    public void saveEntry(Entry entry) {
        try {
            BufferedWriter bw = Files.newBufferedWriter(Paths.get(FILE), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            bw.newLine();
            bw.write(toCSV(entry));
            bw.close();
        } catch (IOException e) {
            System.out.println("Error saving entry: " + e.getMessage());
        }
    }

    // Reads all entry records from the CSV file
    public List<Entry> getAllEntries() {
        List<Entry> list = new ArrayList<>();
        try {
            BufferedReader br = Files.newBufferedReader(Paths.get(FILE), StandardCharsets.UTF_8);
            br.readLine(); // skip header line
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    try {
                        Entry parsed = fromCSV(line.trim());
                        if (parsed != null) list.add(parsed);
                    } catch (RuntimeException malformedRow) {
                        System.err.println("Skipping malformed entry row: " + malformedRow.getMessage());
                    }
                }
            }
            br.close();
        } catch (IOException e) {
            System.out.println("Error reading entries: " + e.getMessage());
        }
        return list;
    }

    // Finds one entry by its ID
    public Entry findById(String entryId) {
        for (Entry e : getAllEntries()) {
            if (e.getEntryId().equalsIgnoreCase(entryId)) {
                return e;
            }
        }
        return null;
    }

    // Finds all entries for a specific vehicle number
    public List<Entry> findByVehicleNumber(String vehicleNumber) {
        List<Entry> result = new ArrayList<>();
        for (Entry e : getAllEntries()) {
            if (e.getVehicleNumber().equalsIgnoreCase(vehicleNumber)) {
                result.add(e);
            }
        }
        return result;
    }

    // Updates an existing entry by rewriting the whole file
    public void updateEntry(Entry updated) {
        List<Entry> all = getAllEntries();
        try {
            BufferedWriter bw = Files.newBufferedWriter(Paths.get(FILE), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            bw.write(HEADER);
            for (Entry e : all) {
                bw.newLine();
                if (e.getEntryId().equalsIgnoreCase(updated.getEntryId())) {
                    bw.write(toCSV(updated));
                } else {
                    bw.write(toCSV(e));
                }
            }
            bw.close();
        } catch (IOException e) {
            System.out.println("Error updating entry: " + e.getMessage());
        }
    }

    // Returns only vehicles that are currently inside (status = INSIDE)
    public List<Entry> getVehiclesInside() {
        List<Entry> result = new ArrayList<>();
        for (Entry e : getAllEntries()) {
            if ("INSIDE".equals(e.getStatus())) {
                result.add(e);
            }
        }
        return result;
    }

    // Returns entries where the entry time is today
    public List<Entry> getTodayEntries() {
        List<Entry> result = new ArrayList<>();
        java.time.LocalDate today = java.time.LocalDate.now();
        for (Entry e : getAllEntries()) {
            if (e.getEntryTime() != null && e.getEntryTime().toLocalDate().equals(today)) {
                result.add(e);
            }
        }
        return result;
    }

    // Converts an Entry object into a CSV line
    private String toCSV(Entry e) {
        String safeDetails = e.getVisitorDetails() != null ? e.getVisitorDetails().replace(",", ";") : "";
        return e.getEntryId() + ","
                + e.getVehicleNumber() + ","
                + e.getGateInId() + ","
                + (e.getGateOutId() != null ? e.getGateOutId() : "") + ","
                + e.getGuardId() + ","
                + (e.getEntryTime() != null ? e.getEntryTime().toString() : "") + ","
                + (e.getExitTime() != null ? e.getExitTime().toString() : "") + ","
                + e.getStatus() + ","
                + (e.getVisitorType() != null ? e.getVisitorType() : "VISITOR") + ","
                + safeDetails + ","
                + e.getAllowedMinutes();
    }

    // Converts a CSV line back into an Entry object
    private Entry fromCSV(String line) {
        String[] p = line.split(",", -1);
        if (p.length < 5) return null;
        LocalDateTime entryTime = (p.length > 5 && !p[5].isEmpty()) ? LocalDateTime.parse(p[5]) : null;
        Entry e = new Entry(p[0], p[1], p[2], p[4], entryTime);
        if (p.length > 3 && !p[3].isEmpty()) e.setGateOutId(p[3]);
        if (p.length > 6 && !p[6].isEmpty()) e.setExitTime(LocalDateTime.parse(p[6]));
        if (p.length > 7) e.setStatus(p[7]);
        if (p.length > 8 && !p[8].isEmpty()) e.setVisitorType(p[8]);
        if (p.length > 9) e.setVisitorDetails(p[9]);
        if (p.length > 10 && !p[10].isEmpty()) {
            try {
                e.setAllowedMinutes(Integer.parseInt(p[10]));
            } catch (NumberFormatException ignored) {
            }
        }
        return e;
    }
}
