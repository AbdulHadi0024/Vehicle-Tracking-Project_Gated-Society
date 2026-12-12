package filehandlers;

import models.Gate;
import utils.Constants;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public class GateFileHandler {

    private static final String FILE = Constants.GATES_FILE;
    private static final String HEADER = "gateId,gateName,location,status";

    public GateFileHandler() {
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
            System.err.println("Unable to initialize gate data file: " + e.getMessage());
        }
    }

    // Saves a new gate to the CSV file
    public void saveGate(Gate gate) {
        try {
            BufferedWriter bw = Files.newBufferedWriter(Paths.get(FILE), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            bw.newLine();
            bw.write(toCSV(gate));
            bw.close();
        } catch (IOException e) {
            System.out.println("Error saving gate: " + e.getMessage());
        }
    }

    // Reads all gates from the CSV file
    public List<Gate> getAllGates() {
        List<Gate> list = new ArrayList<>();
        try {
            BufferedReader br = Files.newBufferedReader(Paths.get(FILE), StandardCharsets.UTF_8);
            br.readLine(); // skip header
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    try {
                        Gate parsed = fromCSV(line.trim());
                        if (parsed != null) list.add(parsed);
                    } catch (RuntimeException malformedRow) {
                        System.err.println("Skipping malformed gate row: " + malformedRow.getMessage());
                    }
                }
            }
            br.close();
        } catch (IOException e) {
            System.out.println("Error reading gates: " + e.getMessage());
        }
        return list;
    }

    // Finds a gate by its unique ID
    public Gate findGateById(String gateId) {
        for (Gate g : getAllGates()) {
            if (g.getGateId().equalsIgnoreCase(gateId)) {
                return g;
            }
        }
        return null;
    }

    // Updates an existing gate by rewriting the CSV file
    public void updateGate(Gate updated) {
        List<Gate> all = getAllGates();
        try {
            BufferedWriter bw = Files.newBufferedWriter(Paths.get(FILE), StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            bw.write(HEADER);
            for (Gate g : all) {
                bw.newLine();
                if (g.getGateId().equalsIgnoreCase(updated.getGateId())) {
                    bw.write(toCSV(updated));
                } else {
                    bw.write(toCSV(g));
                }
            }
            bw.close();
        } catch (IOException e) {
            System.out.println("Error updating gate: " + e.getMessage());
        }
    }

    // Checks if a gate exists with the given ID
    public boolean gateExists(String gateId) {
        return findGateById(gateId) != null;
    }

    // Converts Gate object to CSV string
    private String toCSV(Gate g) {
        return g.getGateId() + ","
                + g.getGateName() + ","
                + g.getLocation() + ","
                + g.getStatus();
    }

    // Converts CSV string to Gate object
    private Gate fromCSV(String line) {
        String[] p = line.split(",", -1);
        if (p.length < 4) return null;
        return new Gate(p[0], p[1], p[2], p[3]);
    }
}
