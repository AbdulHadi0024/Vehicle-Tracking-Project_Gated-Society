package filehandlers;

import models.Guard;
import utils.Constants;
import java.util.ArrayList;
import java.util.List;

public class GuardFileHandler extends FileHandler {
    public GuardFileHandler() {
        super(Constants.GUARDS_FILE);
    }

    public void saveGuard(Guard guard) {
        appendLine(guard.toCSV());
    }

    public List<Guard> readAllGuards() {
        List<Guard> guards = new ArrayList<>();
        List<String> rawLines = readAllLines();
        for (String line : rawLines) {
            Guard g = Guard.fromCSV(line);
            if (g != null) {
                guards.add(g);
            }
        }
        return guards;
    }

    public void updateGuard(Guard updatedGuard) {
        List<Guard> all = readAllGuards();
        List<String> updatedLines = new ArrayList<>();
        for (Guard g : all) {
            if (g.getGuardId().equals(updatedGuard.getGuardId())) {
                updatedLines.add(updatedGuard.toCSV());
            } else {
                updatedLines.add(g.toCSV());
            }
        }
        overwriteAll(updatedLines);
    }
}
