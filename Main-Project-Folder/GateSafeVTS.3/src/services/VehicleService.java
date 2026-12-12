package services;

import filehandlers.VehicleFileHandler;
import interfaces.Searchable;
import models.Vehicle;
import utils.SystemLogger;
import utils.Validator;

import java.util.ArrayList;
import java.util.List;

public class VehicleService implements Searchable<Vehicle> {

    private VehicleFileHandler fileHandler;

    // Room 1: Constructor
    public VehicleService() {
        this.fileHandler = new VehicleFileHandler();
    }

    // Room 2: Register a new vehicle (checks valid & non-duplicate plate)
    public boolean registerVehicle(Vehicle vehicle) {
        if (vehicle == null) {
            return false;
        }
        if (!Validator.isValidPlate(vehicle.getPlateNumber())) {
            return false;
        }
        if (findByPlate(vehicle.getPlateNumber()) != null) {
            return false;
        }

        fileHandler.saveVehicle(vehicle);
        SystemLogger.log("REGISTER_VEHICLE", "System",
                "Plate: " + vehicle.getPlateNumber() + " registered to " + vehicle.getOwnerName());
        return true;
    }

    // Room 3: Fetch all vehicles
    public List<Vehicle> getAllVehicles() {
        return fileHandler.readAllVehicles();
    }

    // Room 4: Find a single vehicle by plate number
    public Vehicle findByPlate(String plate) {
        if (!Validator.isNotEmpty(plate)) {
            return null;
        }
        for (Vehicle v : getAllVehicles()) {
            if (v.getPlateNumber().equalsIgnoreCase(plate.trim())) {
                return v;
            }
        }
        return null;
    }

    // Room 5: Find all vehicles owned by a specific resident (Bridge for Member 3!)
    public List<Vehicle> getVehiclesByResident(String residentId) {
        List<Vehicle> residentVehicles = new ArrayList<>();
        if (!Validator.isNotEmpty(residentId)) {
            return residentVehicles;
        }

        for (Vehicle v : getAllVehicles()) {
            if (v.getResidentId() != null && v.getResidentId().equalsIgnoreCase(residentId.trim())) {
                residentVehicles.add(v);
            }
        }
        return residentVehicles;
    }

    // Room 6: Turn Blacklist ON or OFF for a vehicle
    public boolean toggleBlacklist(String plate, boolean blacklistStatus, String reason) {
        Vehicle v = findByPlate(plate);
        if (v == null) {
            return false;
        }

        v.setBlacklisted(blacklistStatus);
        v.setBlacklistReason(blacklistStatus && reason != null ? reason : "");
        fileHandler.updateVehicle(v);

        String action = blacklistStatus ? "BLACKLIST_ADDED" : "BLACKLIST_REMOVED";
        SystemLogger.log(action, "Admin", "Plate: " + plate + " | Reason: " + reason);
        return true;
    }

    // Room 7: Search vehicles by keyword (Required by Searchable interface)
    @Override
    public List<Vehicle> search(String keyword) {
        if (!Validator.isNotEmpty(keyword)) {
            return getAllVehicles();
        }

        List<Vehicle> matches = new ArrayList<>();
        String clean = keyword.trim().toLowerCase();

        for (Vehicle v : getAllVehicles()) {
            boolean plateMatch = v.getPlateNumber() != null && v.getPlateNumber().toLowerCase().contains(clean);
            boolean ownerMatch = v.getOwnerName() != null && v.getOwnerName().toLowerCase().contains(clean);
            boolean resMatch = v.getResidentId() != null && v.getResidentId().toLowerCase().contains(clean);
            boolean brandMatch = v.getBrand() != null && v.getBrand().toLowerCase().contains(clean);

            if (plateMatch || ownerMatch || resMatch || brandMatch) {
                matches.add(v);
            }
        }
        return matches;
    }
}
