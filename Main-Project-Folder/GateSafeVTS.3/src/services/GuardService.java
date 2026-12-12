package services;

import filehandlers.GuardFileHandler;
import models.Guard;
import java.util.List;

public class GuardService {
    private GuardFileHandler fileHandler;

    public GuardService() {
        this.fileHandler = new GuardFileHandler();
    }

    public boolean registerGuard(Guard guard) {
        if (guard == null) {
            return false;
        }
        if (findById(guard.getGuardId()) != null) {
            return false;
        } else {
            fileHandler.saveGuard(guard);
        }
        return true;
    }

    public List<Guard> getAllGuards() {
        return fileHandler.readAllGuards();
    }

    public Guard findById(String guardId) {
        if (guardId == null) {
            return null;
        }
        for (Guard guards : getAllGuards()) {
            if (guards.getGuardId().equalsIgnoreCase(guardId.trim())) {
                return guards;
            }
        }
        return null;
    }

    public boolean assignGate(String guardId, String newGatedId) {
        Guard guard = findById(guardId);
        if (guard == null) {
            return false;
        }
        if (newGatedId == null || newGatedId.trim().isEmpty()) return false;
        guard.setAssignedGateId(newGatedId.trim());
        fileHandler.updateGuard(guard);
        return true;
    }

}
