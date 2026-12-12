package ui;

import models.Entry;
import services.EntryService;
import services.GateService;
import utils.IdGenerator;

import java.time.LocalDateTime;
import java.util.Scanner;

public class LogEntryScreen {

    private EntryService entryService;
    private GateService gateService;
    private Scanner scanner;

    private String vehicleNumberInput;
    private String gateIdInput;
    private String guardIdInput;

    public LogEntryScreen(EntryService entryService, GateService gateService) {
        this.entryService = entryService;
        this.gateService = gateService;
        this.scanner = new Scanner(System.in);
    }

    // Displays the screen prompt
    public void show() {
        System.out.println("\n===========================================");
        System.out.println("           LOG VEHICLE ENTRY               ");
        System.out.println("===========================================");
        System.out.print("  Vehicle Number (e.g. ABC-123): ");
        vehicleNumberInput = scanner.nextLine().trim();

        System.out.print("  Gate ID (e.g. GATE-001): ");
        gateIdInput = scanner.nextLine().trim();

        System.out.print("  Guard ID (e.g. G-001): ");
        guardIdInput = scanner.nextLine().trim();

        handleSubmitEntry();
    }

    // Handles submitting the entry record
    public void handleSubmitEntry() {
        if (!validateEntryForm()) {
            showErrorMessage("All fields are required. Please fill in all details.");
            clearForm();
            return;
        }

        if (!gateService.isGateActive(gateIdInput)) {
            showErrorMessage("Gate " + gateIdInput + " is not active or does not exist.");
            clearForm();
            return;
        }

        String entryId = IdGenerator.generateEntryId();
        LocalDateTime now = LocalDateTime.now();
        Entry entry = new Entry(entryId, vehicleNumberInput, gateIdInput, guardIdInput, now);

        boolean success = entryService.logEntry(entry);

        if (success) {
            showSuccessMessage();
        } else {
            showErrorMessage("Vehicle " + vehicleNumberInput + " is already inside the premises.");
        }

        clearForm();
    }

    // Validates that inputs are not empty
    public boolean validateEntryForm() {
        return vehicleNumberInput != null && !vehicleNumberInput.isEmpty()
                && gateIdInput != null && !gateIdInput.isEmpty()
                && guardIdInput != null && !guardIdInput.isEmpty();
    }

    // Clears the inputs
    public void clearForm() {
        vehicleNumberInput = null;
        gateIdInput = null;
        guardIdInput = null;
    }

    // Shows success message
    public void showSuccessMessage() {
        System.out.println("\n  SUCCESS: Vehicle entry has been logged.");
    }

    // Shows error message
    public void showErrorMessage(String message) {
        System.out.println("\n  ERROR: " + message);
    }
}
