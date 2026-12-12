package models;

public class Visitor {
    private String visitorId;
    private String name;
    private String plateNumber;
    private String hostResidentId;
    private String purpose;
    private String visitDate;

    // Room 1: Constructor
    public Visitor(String visitorId, String name, String plateNumber, String hostResidentId, String purpose,
            String visitDate) {
        this.visitorId = visitorId;
        this.name = name;
        this.plateNumber = plateNumber;
        this.hostResidentId = hostResidentId;
        this.purpose = purpose;
        this.visitDate = visitDate;
    }

    public String getVisitorId() {
        return visitorId;
    }

    public void setVisitorId(String visitorId) {
        this.visitorId = visitorId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPlateNumber() {
        return plateNumber;
    }

    public void setPlateNumber(String plateNumber) {
        this.plateNumber = plateNumber;
    }

    public String getHostResidentId() {
        return hostResidentId;
    }

    public void setHostResidentId(String hostResidentId) {
        this.hostResidentId = hostResidentId;
    }

    public String getPurpose() {
        return purpose;
    }

    public void setPurpose(String purpose) {
        this.purpose = purpose;
    }

    public String getVisitDate() {
        return visitDate;
    }

    public void setVisitDate(String visitDate) {
        this.visitDate = visitDate;
    }

    public String toCSV() {
        return visitorId + "," + name + "," + plateNumber + "," + hostResidentId + "," + purpose + "," + visitDate;
    }

    public static Visitor fromCSV(String csvLine) {
        String[] parts = csvLine.split(",");       
        if (parts.length >= 6) {
            return new Visitor(
                parts[0].trim(),
                parts[1].trim(),
                parts[2].trim(),
                parts[3].trim(),
                parts[4].trim(),
                parts[5].trim()
            );
        }
        return null;
    }
}