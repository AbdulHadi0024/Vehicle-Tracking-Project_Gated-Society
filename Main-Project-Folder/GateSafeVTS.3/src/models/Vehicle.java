package models;

public class Vehicle {
    private String plateNumber;
    private String vehicleType;
    private String ownerName;
    private String residentId;
    private String color;
    private String brand;
    private boolean isBlacklisted;
    private String blacklistReason;

    public Vehicle(String plateNumber,String vehicleType, String ownerName,String residentId,String color,String brand,boolean isBlacklisted, String blacklistReason)
    {
       this. plateNumber =plateNumber;
       this.vehicleType =vehicleType;
       this.ownerName = ownerName;
       this.residentId = residentId;
       this.color = color;
       this.brand = brand;
       this.isBlacklisted = isBlacklisted;
       this.blacklistReason = blacklistReason;

    }

    public String getPlateNumber() {
        return plateNumber;
    }

    public void setPlateNumber(String plateNumber) { this.plateNumber = plateNumber;  }

    public String getVehicleType() {
        return vehicleType;
    }

    public void setVehicleType(String vehicleType) {
        this.vehicleType = vehicleType;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
    }

    public String getResidentId() {
        return residentId;
    }

    public void setResidentId(String residentId) {
        this.residentId = residentId;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public boolean isBlacklisted() {
        return isBlacklisted;
    }

    public void setBlacklisted(boolean blacklisted) {
        isBlacklisted = blacklisted;
    }

    public String getBlacklistReason() {
        return blacklistReason;
    }

    public void setBlacklistReason(String blacklistReason) {
        this.blacklistReason = blacklistReason;
    }

    public String toCSV() {
        String safeReason = (blacklistReason == null) ? "" : blacklistReason;
        return plateNumber + "," + vehicleType + "," + ownerName + "," + residentId + "," + color + "," + brand + ","
                + isBlacklisted + "," + safeReason;
    }

    // Room 4: Convert one CSV text line back into a Vehicle object
    public static Vehicle fromCSV(String csvLine) {
        if (csvLine == null || csvLine.trim().isEmpty()) {
            return null;
        }
        String[] parts = csvLine.split(",", -1);
        if (parts.length >= 8) {
            return new Vehicle(
                parts[0].trim(),
                parts[1].trim(),
                parts[2].trim(),
                parts[3].trim(),
                parts[4].trim(),
                parts[5].trim(),
                Boolean.parseBoolean(parts[6].trim()),
                parts[7].trim()
            );
        }
        return null;
    }
}