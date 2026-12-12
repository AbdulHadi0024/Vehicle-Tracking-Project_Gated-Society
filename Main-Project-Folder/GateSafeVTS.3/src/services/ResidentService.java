package services;

import filehandlers.ResidentFileHandler;
import models.Resident;
import java.util.ArrayList;
import java.util.List;

public class ResidentService {
    private ResidentFileHandler fileHandler;

    public ResidentService() {
        this.fileHandler = new ResidentFileHandler();
    }

    public boolean registerResident(Resident resident) {
        if (resident == null) {
            return false;
        }
        if (findById(resident.getResidentId()) != null) {
            return false;
        } else {
            fileHandler.saveResident(resident);
            return true;
        }
    }

    public List<Resident> getAllResidents() {
        return fileHandler.readAllResidents();
    }

    public Resident findById(String residentId) {
        if (residentId == null) {
            return null;
        }
        for (Resident residents : getAllResidents()) {
            if (residents.getResidentId().equals(residentId.trim())) {
                return residents;
            }
        }
        return null;
    }

    public List<Resident> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllResidents();
        }
        List<Resident> results = new ArrayList<>();
        String clean = keyword.trim().toLowerCase();
        for (Resident residents : getAllResidents()) {
            if (residents.getname().toLowerCase().contains(clean)
                    || residents.getUnitNumber().toLowerCase().contains(clean)
                    || residents.getResidentId().toLowerCase().contains(clean)
                    || residents.getusername().toLowerCase().contains(clean)
                    || residents.getphone().toLowerCase().contains(clean)) {
                results.add(residents);
            }
        }
        return results;
    }
}
