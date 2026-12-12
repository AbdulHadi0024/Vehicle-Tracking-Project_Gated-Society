package services;

import filehandlers.AlertFileHandler;
import models.Alert;
import models.Vehicle;
import utils.SystemLogger;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class AlertService {

    private AlertFileHandler fileHandler;
    private VehicleService vehicleService;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // Room 1: Constructor
    public AlertService() {
        this.fileHandler = new AlertFileHandler();
        this.vehicleService = new VehicleService();
    }

    // Room 2: Create and save a new alert
    public void triggerAlert(String alertType, String plate, String message) {
        String alertId = "ALT-" + (System.currentTimeMillis() % 100000);
        String timestamp = LocalDateTime.now().format(FORMATTER);
        Alert alert = new Alert(alertId, alertType, plate, message, timestamp, false);

        fileHandler.saveAlert(alert);
        SystemLogger.log("ALERT_TRIGGERED", "SecuritySystem", "Type: " + alertType + " | Plate: " + plate);
    }

    // Room 3: Check if an entering car is blacklisted (Bridge for Member 1!)
    public boolean checkBlacklistOnEntry(String plate) {
        Vehicle v = vehicleService.findByPlate(plate);
        if (v != null && v.isBlacklisted()) {
            triggerAlert("BLACKLIST", plate, "Blacklisted vehicle attempted entry! Reason: " + v.getBlacklistReason());
            return true;
        }
        return false;
    }

    // Room 4: Get all active (unresolved) alerts
    public List<Alert> getActiveAlerts() {
        List<Alert> active = new ArrayList<>();
        for (Alert a : fileHandler.readAllAlerts()) {
            if (!a.isResolved()) {
                active.add(a);
            }
        }
        return active;
    }

    // Room 5: Mark an alert as resolved
    public void resolveAlert(String alertId) {
        if (alertId == null) {
            return;
        }
        for (Alert a : fileHandler.readAllAlerts()) {
            if (a.getAlertId().equalsIgnoreCase(alertId.trim())) {
                a.setResolved(true);
                fileHandler.updateAlert(a);
                SystemLogger.log("ALERT_RESOLVED", "Admin", "AlertId: " + alertId);
                break;
            }
        }
    }

}
