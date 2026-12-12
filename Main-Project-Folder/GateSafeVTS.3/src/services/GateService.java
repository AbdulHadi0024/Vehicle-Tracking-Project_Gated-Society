package services;

import models.Gate;
import filehandlers.GateFileHandler;
import java.util.ArrayList;
import java.util.List;

public class GateService {

    private List<Gate> gates = new ArrayList<>();
    // Connect GateService with GateFileHandler
    private GateFileHandler fileHandler = new GateFileHandler();

    // Load existing gates when GateService starts
    public GateService() {
        gates = fileHandler.getAllGates();
    }

    // 1. Add a new gate
    public boolean addGate(Gate gate) {
        if (gate == null) {
            return false;
        }

        if (findGate(gate.getGateId()) != null) {
            return false;
        }

        gates.add(gate);
        // Save new gate in CSV
        fileHandler.saveGate(gate);

        return true;
    }

    // 2. Update an existing gate
    public boolean updateGate(Gate gate) {
        if (gate == null) {
            return false;
        }

        for (int i = 0; i < gates.size(); i++) {
            if (gates.get(i).getGateId().equalsIgnoreCase(gate.getGateId())) {
                gates.set(i, gate);
                // Update gate in CSV
                fileHandler.updateGate(gate);

                return true;
            }
        }

        return false;
    }

    // 3. Get all gates
    public List<Gate> getAllGates() {
        return new ArrayList<>(gates);
    }

    // 4. Find gate by ID
    public Gate findGate(String gateId) {
        if (gateId == null) {
            return null;
        }

        for (Gate gate : gates) {
            if (gate.getGateId().equalsIgnoreCase(gateId)) {
                return gate;
            }
        }

        return null;
    }

    // 5. Check whether a gate is active
    public boolean isGateActive(String gateId) {
        Gate gate = findGate(gateId);
        return gate != null && "ACTIVE".equalsIgnoreCase(gate.getStatus());
    }
}
