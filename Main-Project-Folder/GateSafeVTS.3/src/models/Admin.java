package models;

public class Admin {
    private String adminId;
    private String name;
    private String username;
    private String password;

    public Admin(String adminId, String name, String username, String password) {
        this.adminId = adminId;
        this.name = name;
        this.username = username;
        this.password = password;
    }

    public String getadminId() {
        return adminId;
    }

    public void setadminId(String adminId) {
        this.adminId = adminId;
    }

    public String getname() {
        return name;
    }

    public void setname(String name) {
        this.name = name;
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
        return adminId + "," + name + "," + username + "," + password;
    }

    public static Admin fromCSV(String csvLine) {
        String[] parts = csvLine.split(",");
        if (parts.length >= 4) {
            return new Admin(
                    parts[0].trim(),
                    parts[1].trim(),
                    parts[2].trim(),
                    parts[3].trim());
        }
        return null;
    }
}
