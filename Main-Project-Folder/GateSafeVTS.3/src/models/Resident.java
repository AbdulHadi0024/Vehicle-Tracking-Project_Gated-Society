package models;

public class Resident {
    private String residentId;
    private String name;
    private String unitNumber;
    private String phone;
    private String email;
    private String username;
    private String password;

    public Resident(String residentId, String name, String unitNumber, String phone, String email, String username,
            String password) {
        this.residentId = residentId;
        this.name = name;
        this.unitNumber = unitNumber;
        this.phone = phone;
        this.email = email;
        this.username = username;
        this.password = password;
    }

    public String getResidentId() {
        return residentId;
    }

    public void setResidentId(String residentId) {
        this.residentId = residentId;
    }

    public String getname() {
        return name;
    }

    public void setname(String name) {
        this.name = name;
    }

    public String getUnitNumber() {
        return unitNumber;
    }

    public void setUnitNumber(String unitNumber) {
        this.unitNumber = unitNumber;
    }

    public String getphone() {
        return phone;
    }

    public void setphone(String phone) {
        this.phone = phone;
    }

    public String getemail() {
        return email;
    }

    public void setemail(String email) {
        this.email = email;
    }

    public String getusername() {
        return username;
    }

    public void setusername(String username) {
        this.username = username;
    }

    public String getpassword() {
        return password;
    }

    public void setpassword(String password) {
        this.password = password;
    }

    public String toCSV() {
        return residentId + "," + name + "," + unitNumber + "," + phone + "," + email + "," + username + "," + password;
    }

    public static Resident fromCSV(String csvLine) {
        String[] parts = csvLine.split(",");
        if (parts.length >= 7) {
            return new Resident(
                    parts[0].trim(),
                    parts[1].trim(),
                    parts[2].trim(),
                    parts[3].trim(),
                    parts[4].trim(),
                    parts[5].trim(),
                    parts[6].trim());
        }
        return null;
    }
}
