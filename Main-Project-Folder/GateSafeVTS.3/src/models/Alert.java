package models;

public class Alert {
        private String alertId;
    private String alertType;
    private String plateNumber;
    private String message;
    private String timestamp;
    private boolean isResolved;

    public Alert(String alertId, String alertType, String plateNumber, String message, String timestamp, boolean isResolved) {
        this.alertId = alertId;
        this.alertType = alertType;
        this.plateNumber = plateNumber;
        this.message = message;
        this.timestamp = timestamp;
        this.isResolved = isResolved;
    }

    public String getAlertId() { return alertId; }
        public void setAlertId(String alertId) { this.alertId = alertId; }

    public String getAlertType() { return alertType; }
    public void setAlertType(String alertType) { this.alertType = alertType; }

    public String getPlateNumber() { return plateNumber; }
    public void setPlateNumber(String plateNumber) { this.plateNumber = plateNumber; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    public boolean isResolved() { return isResolved; }
    public void setResolved(boolean resolved) { isResolved = resolved; }
    
    public String toCSV() {
        return alertId + "," + alertType + "," + plateNumber + "," + message + "," + timestamp + "," + isResolved;
    }

    // Room 4: Convert CSV line back to Alert object
    public static Alert fromCSV(String csvLine) {
        if (csvLine == null || csvLine.trim().isEmpty()) {
            return null;
        }
        String[] parts = csvLine.split(",", -1);
        if (parts.length >= 6) {
            return new Alert(
                parts[0].trim(),
                parts[1].trim(),
                parts[2].trim(),
                parts[3].trim(),
                parts[4].trim(),
                Boolean.parseBoolean(parts[5].trim())
            );
        }
        return null;
    }
}