package filehandlers;

import models.Alert;
import utils.Constants;

import java.util.ArrayList;
import java.util.List;

public class AlertFileHandler extends FileHandler {

    public AlertFileHandler() {
        super(Constants.ALERTS_FILE);
    }

    public void saveAlert(Alert alert) {
        appendLine(alert.toCSV());
    }

    public List<Alert> readAllAlerts() {
        List<Alert> list = new ArrayList<>();
        List<String> lines = readAllLines();

        for (String line : lines) {
            Alert a = Alert.fromCSV(line);
            if (a != null) {
                list.add(a);
            }
        }
        return list;
    }

    public void updateAlert(Alert updated) {
        List<Alert> all = readAllAlerts();
        List<String> lines = new ArrayList<>();

        for (Alert a : all) {
            if (a.getAlertId().equalsIgnoreCase(updated.getAlertId())) {
                lines.add(updated.toCSV());
            } else {
                lines.add(a.toCSV());
            }
        }
        overwriteAll(lines);
    }
}
