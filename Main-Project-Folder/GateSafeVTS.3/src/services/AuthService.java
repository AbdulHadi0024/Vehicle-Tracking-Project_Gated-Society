package services;

import filehandlers.GuardFileHandler;
import filehandlers.ResidentFileHandler;
import filehandlers.AdminFileHandler;
import models.Admin;
import models.Guard;
import models.Resident;
import utils.PasswordUtil;
import java.util.List;

public class AuthService {
    private GuardFileHandler guardFileHandler;
    private ResidentFileHandler residentFileHandler;
    private AdminFileHandler adminFileHandler;
    private Object currentUser = null;
    private String currentRole = null;

    public AuthService() {
        this.guardFileHandler = new GuardFileHandler();
        this.residentFileHandler = new ResidentFileHandler();
        this.adminFileHandler = new AdminFileHandler();
    }

    public boolean login(String username, String password, String role) {
        if (username == null || password == null || role == null) {
            return false;
        }
        username = username.trim();
        password = password.trim();
        if (role.equalsIgnoreCase("ADMIN")) {
            for (Admin admin : adminFileHandler.readAllAdmins()) {
                if (admin.getusername().equalsIgnoreCase(username)
                        && PasswordUtil.verify(password, admin.getpassword())) {
                    currentUser = admin;
                    currentRole = "ADMIN";
                    return true;
                }
            }
            return false;
        }

        if (role.equalsIgnoreCase("GUARD")) {
            List<Guard> guards = guardFileHandler.readAllGuards();
            for (Guard g : guards) {
                if (g.getUsername().equals(username) && PasswordUtil.verify(password, g.getPassword())) {
                    currentUser = g;
                    currentRole = "GUARD";
                    return true;
                }
            }
        }

        if (role.equalsIgnoreCase("RESIDENT")) {
            List<Resident> residents = residentFileHandler.readAllResidents();
            for (Resident r : residents) {
                if (r.getusername().equals(username) && PasswordUtil.verify(password, r.getpassword())) {
                    currentUser = r;
                    currentRole = "RESIDENT";
                    return true;
                }
            }
            return false;
        }
        return false;
    }

    public void logout() {
        this.currentUser = null;
        this.currentRole = null;
    }

    public Object getCurrentUser() {
        return currentUser;
    }

    public boolean needsInitialAdminSetup() {
        return adminFileHandler.readAllAdmins().isEmpty();
    }

    public boolean createInitialAdmin(String name, String username, String password) {
        if (!needsInitialAdminSetup() || name == null || username == null || password == null
                || name.trim().isEmpty() || username.trim().isEmpty() || password.trim().isEmpty()
                || name.contains(",") || username.contains(",") || password.contains(",")) return false;
        Admin admin = new Admin("ADM-" + java.util.UUID.randomUUID().toString().substring(0, 6).toUpperCase(),
                name.trim(), username.trim(), password.trim());
        return adminFileHandler.saveAdmin(admin);
    }

    public String getCurrentRole() {
        return currentRole;
    }

    public boolean updateCurrentAdminAccount(String currentPassword, String newUsername, String newPassword) {
        if (!(currentUser instanceof Admin) || currentPassword == null || newUsername == null || newPassword == null) {
            return false;
        }
        Admin currentAdmin = (Admin) currentUser;
        String username = newUsername.trim();
        String password = newPassword.trim();
        if (username.isEmpty() || username.contains(",") || password.contains(",")
                || !PasswordUtil.verify(currentPassword, currentAdmin.getpassword())) {
            return false;
        }
        for (Admin admin : adminFileHandler.readAllAdmins()) {
            if (!admin.getadminId().equals(currentAdmin.getadminId())
                    && admin.getusername().equalsIgnoreCase(username)) {
                return false;
            }
        }
        Admin updatedAdmin = new Admin(currentAdmin.getadminId(), currentAdmin.getname(), username,
                password.isEmpty() ? currentAdmin.getpassword() : password);
        if (!adminFileHandler.updateAdmin(updatedAdmin)) return false;
        currentUser = updatedAdmin;
        return true;
    }

    public boolean isLoggenIn() {
        return currentUser != null;
    }

    public boolean isUsernameTaken(String username, String role) {
        if (username == null || role == null) {
            return false;
        }
        String cleanUser = username.trim();
        if (role.equalsIgnoreCase("GUARD")) {
            for (Guard g : guardFileHandler.readAllGuards()) {
                if (g.getUsername().equalsIgnoreCase(cleanUser)) {
                    return true;
                }
            }
        } else if (role.equalsIgnoreCase("RESIDENT")) {
            for (Resident r : residentFileHandler.readAllResidents()) {
                if (r.getusername().equalsIgnoreCase(cleanUser)) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean registerGuard(String name, String username, String password, String shift, String gateId, String phone) {
        if (isUsernameTaken(username, "GUARD")) {
            return false;
        }
        String guardId = "GRD-" + java.util.UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        Guard guard = new Guard(guardId, name.trim(), username.trim(), password.trim(), shift.trim(), gateId.trim(), phone.trim());
        guardFileHandler.saveGuard(guard);
        return true;
    }

    public boolean registerResident(String name, String unitNumber, String phone, String email, String username, String password) {
        if (isUsernameTaken(username, "RESIDENT")) {
            return false;
        }
        String residentId = "RES-" + java.util.UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        Resident resident = new Resident(residentId, name.trim(), unitNumber.trim(), phone.trim(), email.trim(), username.trim(), password.trim());
        residentFileHandler.saveResident(resident);
        return true;
    }

    public boolean resetPassword(String role, String username, String phone, String newPassword) {
        if (role == null || username == null || phone == null || newPassword == null) {
            return false;
        }
        String cleanUser = username.trim();
        String cleanPhone = phone.trim();
        String cleanPass = newPassword.trim();

        if (role.equalsIgnoreCase("GUARD")) {
            for (Guard g : guardFileHandler.readAllGuards()) {
                if (g.getUsername().equalsIgnoreCase(cleanUser) && g.getPhone().equals(cleanPhone)) {
                    g.setPassword(cleanPass);
                    guardFileHandler.updateGuard(g);
                    return true;
                }
            }
        } else if (role.equalsIgnoreCase("RESIDENT")) {
            for (Resident r : residentFileHandler.readAllResidents()) {
                if (r.getusername().equalsIgnoreCase(cleanUser) && r.getphone().equals(cleanPhone)) {
                    r.setpassword(cleanPass);
                    residentFileHandler.updateResident(r);
                    return true;
                }
            }
        }
        return false;
    }
}
