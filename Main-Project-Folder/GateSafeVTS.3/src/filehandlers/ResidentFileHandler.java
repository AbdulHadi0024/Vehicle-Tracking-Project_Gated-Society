package filehandlers;

import models.Resident;
import utils.Constants;
import java.util.ArrayList;
import java.util.List;

public class ResidentFileHandler extends FileHandler {
    public ResidentFileHandler() {
        super(Constants.RESIDENTS_FILE);
    }

    public void saveResident(Resident resident) {
        appendLine(resident.toCSV());
    }

    public List<Resident> readAllResidents() {
        List<Resident> residents = new ArrayList<>();
        List<String> rawLines = readAllLines();
        for (String line : rawLines) {
            Resident r = Resident.fromCSV(line);
            if (r != null) {
                residents.add(r);
            }
        }
        return residents;
    }

    public void updateResident(Resident updatedResident) {
        List<Resident> all = readAllResidents();
        List<String> updatedLines = new ArrayList<>();
        for (Resident r : all) {
            if (r.getResidentId().equals(updatedResident.getResidentId())) {
                updatedLines.add(updatedResident.toCSV());
            } else {
                updatedLines.add(r.toCSV());
            }
        }
        overwriteAll(updatedLines);
    }
}
