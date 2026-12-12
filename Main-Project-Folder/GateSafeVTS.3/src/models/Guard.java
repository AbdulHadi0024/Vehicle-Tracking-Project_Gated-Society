package models;

public class Guard {
    private String guardId;
    private String name;
    private String username;
    private String password;
    private String shift;
    private String assignedGateId;
    private String phone;

    public Guard(String guardId, String name, String username, String password, String shift, String assignedGateId, String phone) {
        this.guardId = guardId;
        this.name = name;
        this.username = username;
        this.password = password;
        this.shift = shift;
        this.assignedGateId = assignedGateId;
        this.phone = phone;
    }

    public String getGuardId() { return guardId; }
    public void setGuardId(String guardId) { this.guardId = guardId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getShift() { return shift; }
    public void setShift(String shift) { this.shift = shift; }

    public String getAssignedGateId() { return assignedGateId; }
    public void setAssignedGateId(String assignedGateId) { this.assignedGateId = assignedGateId; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone;}

    public String toCSV() {
        return guardId + "," + name + "," + username + "," + password + "," + shift + "," + assignedGateId + "," + phone;
    }

    public static Guard fromCSV(String csvLine) {
        String[] parts = csvLine.split(",");
        if (parts.length >= 7) {
            return new Guard(
                parts[0].trim(), 
                parts[1].trim(), 
                parts[2].trim(), 
                parts[3].trim(), 
                parts[4].trim(), 
                parts[5].trim(), 
                parts[6].trim()
            );
        }
        return null;
    }
}
