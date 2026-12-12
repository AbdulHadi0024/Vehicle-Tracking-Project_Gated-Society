package filehandlers;

import models.Vehicle;
import utils.Constants;

import java.util.ArrayList;
import java.util.List;

public class VehicleFileHandler extends FileHandler {

    // Room 1: Constructor passes VEHICLES_FILE to parent FileHandler
    public VehicleFileHandler() {
        super(Constants.VEHICLES_FILE);
    }

    // Room 2: Save a single vehicle to vehicles.csv
    public void saveVehicle(Vehicle vehicle) {
        appendLine(vehicle.toCSV());
    }

    // Room 3: Read all vehicles from vehicles.csv
    public List<Vehicle> readAllVehicles() {
        List<Vehicle> list = new ArrayList<>();
        List<String> lines = readAllLines();

        for (String line : lines) {
            Vehicle v = Vehicle.fromCSV(line);
            if (v != null) {
                list.add(v);
            }
        }
        return list;
    }

    // Room 4: Update an existing vehicle (e.g., toggled blacklist status)
    public void updateVehicle(Vehicle updated) {
        List<Vehicle> all = readAllVehicles();
        List<String> lines = new ArrayList<>();

        for (Vehicle v : all) {
            if (v.getPlateNumber().equalsIgnoreCase(updated.getPlateNumber())) {
                lines.add(updated.toCSV()); // replace with updated vehicle
            } else {
                lines.add(v.toCSV());       // keep existing vehicle
            }
        }
        overwriteAll(lines);
    }
}
