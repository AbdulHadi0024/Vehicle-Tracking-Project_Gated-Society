package services;

import filehandlers.EntryFileHandler;
import models.Entry;
import java.util.ArrayList;
import java.util.List;

public class ReportService {
    private EntryFileHandler entryFileHandler;

    public ReportService() {
        this.entryFileHandler = new EntryFileHandler();
    }

    public List<Entry> getAllEntries() {
        return entryFileHandler.getAllEntries();
    }

    public int countTotalEntriesToday(String dateStr) {
        int count = 0;
        for (Entry entry : getAllEntries()) {
            if (entry.getEntryTime() != null && entry.getEntryTime().toString().startsWith(dateStr)) {
                count++;
            }
        }
        return count;
    }

    public int countTotalExitsToday(String datStr) {
        int count = 0;
        for (Entry entry : getAllEntries()) {
            if (entry.getExitTime() != null && entry.getExitTime().toString().startsWith(datStr)) {
                count++;
            }
        }
        return count;
    }

    public int countCurrentlyInside() {
        int count = 0;
        for(Entry entry : getAllEntries()) {
            if (entry.getStatus().equals("INSIDE")) {
                count++;
            }
        }
        return count;
    }

    public List<Entry> filterEntriesByDateAndGate(String dateStr, String gateId) {
        List<Entry> filtered = new ArrayList<>();
        for(Entry entry : getAllEntries()) { 
            boolean datematches = false;
            if (dateStr == null || dateStr.trim().isEmpty()) {
                datematches = true;
            } else {
                if (entry.getEntryTime() != null && entry.getEntryTime().toString().startsWith(dateStr.trim())) {
                    datematches = true;
                }
            }

            boolean getMatches = false;
            if (gateId == null || gateId.trim().isEmpty() || gateId.equals("ALL")) {
                getMatches = true;
            } else {
                if (entry.getGateInId() != null && entry.getGateInId().equalsIgnoreCase(gateId.trim())) {
                    getMatches = true;
                }
            }

            if (datematches && getMatches) {
                filtered.add(entry);
            }
        }
        return filtered;
    }
}
