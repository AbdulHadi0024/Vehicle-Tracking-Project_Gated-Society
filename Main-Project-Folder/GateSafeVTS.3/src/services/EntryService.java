package services;

import models.Entry;
import utils.DateTimeUtil;
import filehandlers.EntryFileHandler;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class EntryService {

    private List<Entry> entries = new ArrayList<>();

    // Connect EntryService with EntryFileHandler
    private EntryFileHandler fileHandler = new EntryFileHandler();

    // Constructor: Load old records from CSV when service starts
    public EntryService() {
        entries = fileHandler.getAllEntries();
    }

    // 1. Log a new vehicle entry
    public boolean logEntry(Entry entry) {
        if (entry == null) {
            return false;
        }

        if (isVehicleInside(entry.getVehicleNumber())) {
            return false;
        }

        entries.add(entry);
        // Save new entry in CSV
        fileHandler.saveEntry(entry);

        return true;
    }

    // 2. Log vehicle exit
    public boolean logExit(String vehicleNumber, String exitGateId) {
        Entry entry = findActiveEntry(vehicleNumber);

        if (entry == null) {
            return false;
        }

        entry.setGateOutId(exitGateId);
        entry.setExitTime(LocalDateTime.now());
        entry.setStatus("EXITED");

        // Update the existing CSV record
        fileHandler.updateEntry(entry);

        return true;
    }

    // 3. Get vehicles currently inside
    public List<Entry> getVehiclesInside() {
        List<Entry> result = new ArrayList<>();
        for (Entry entry : entries) {
            if ("INSIDE".equals(entry.getStatus())) {
                result.add(entry);
            }
        }
        return result;
    }

    // 4. Get all entries
    public List<Entry> getAllEntries() {
        return new ArrayList<>(entries);
    }

    // 5. Find active entry of a vehicle
    public Entry findActiveEntry(String vehicleNumber) {
        if (vehicleNumber == null) {
            return null;
        }

        for (Entry entry : entries) {
            if (entry.getVehicleNumber().equalsIgnoreCase(vehicleNumber)
                    && "INSIDE".equals(entry.getStatus())) {
                return entry;
            }
        }
        return null;
    }

    // 6. Check whether vehicle is inside
    public boolean isVehicleInside(String vehicleNumber) {
        return findActiveEntry(vehicleNumber) != null;
    }

    // 7. Get today's entries
    public List<Entry> getTodayEntries() {
        List<Entry> result = new ArrayList<>();
        LocalDate today = LocalDate.now();

        for (Entry entry : entries) {
            if (entry.getEntryTime() != null
                    && entry.getEntryTime().toLocalDate().equals(today)) {
                result.add(entry);
            }
        }
        return result;
    }

    // 8. Check if a single entry is overstaying (Residents NEVER overstay)
    public boolean isEntryOverstay(Entry entry, int defaultAllowedMinutes) {
        if (entry == null || entry.getEntryTime() == null) {
            return false;
        }
        if ("RESIDENT".equalsIgnoreCase(entry.getVisitorType())) {
            return false;
        }
        int limit = entry.getAllowedMinutes() > 0 ? entry.getAllowedMinutes() : defaultAllowedMinutes;
        return DateTimeUtil.isOverstay(entry.getEntryTime(), limit);
    }

    // 8b. Get vehicles that have overstayed (Visitors only)
    public List<Entry> getOverstayVehicles(int allowedMinutes) {
        List<Entry> result = new ArrayList<>();
        for (Entry entry : getVehiclesInside()) {
            if (isEntryOverstay(entry, allowedMinutes)) {
                result.add(entry);
            }
        }
        return result;
    }

    // 9. Count today's entries
    public long getTodayEntryCount() {
        return getTodayEntries().size();
    }

    // 10. Count today's exits
    public long getTodayExitCount() {
        long count = 0;
        LocalDate today = LocalDate.now();

        for (Entry entry : entries) {
            if (entry.getExitTime() != null
                    && entry.getExitTime().toLocalDate().equals(today)) {
                count++;
            }
        }
        return count;
    }

    // 11. Count vehicles currently inside
    public long getCurrentInsideCount() {
        return getVehiclesInside().size();
    }
}
