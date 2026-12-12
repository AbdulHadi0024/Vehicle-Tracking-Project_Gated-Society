package ui;

import models.Entry;
import services.EntryService;
import services.GateService;

import java.util.Scanner;

public class LogeExitScreen {

    private EntryService entryService;
    private GateService gateService;
    private Scanner scanner;

    private String vehicleNumberInput;
    private String exitGateIdInput;

    public LogeExitScreen(EntryService entryService, GateService gateService) {
        this.entryService = entryService;
        this.gateService = gateService;
        this.scanner = new Scanner(System.in);
    }

    // Displays the screen prompt
    public void show() {
        System.out.println("\n===========================================");
        System.out.println("           LOG VEHICLE EXIT                ");
        System.out.println("===========================================");
        System.out.print("  Vehicle Number to search: ");
        vehicleNumberInput = scanner.nextLine().trim();

        Entry found = searchVehicle();
        if (found == null) {
            System.out.println("\n  ERROR: Vehicle " + vehicleNumberInput + " is not currently inside.");
            clearForm();
            return;
        }

        System.out.println("\n  Vehicle found: " + found.getVehicleNumber());
        System.out.println("  Entered at: " + found.getEntryTime());
        System.out.print("\n  Exit Gate ID: ");
        exitGateIdInput = scanner.nextLine().trim();

        handleExit();
    }

    // Searches for an active entry inside
    public Entry searchVehicle() {
        return entryService.findActiveEntry(vehicleNumberInput);
    }

    // Handles processing the vehicle exit
    public void handleExit() {
        if (!validateExitForm()) {
            System.out.println("\n  ERROR: Exit gate ID cannot be empty.");
            clearForm();
            return;
        }

        if (!gateService.isGateActive(exitGateIdInput)) {
            System.out.println("\n  ERROR: Gate " + exitGateIdInput + " is not active or does not exist.");
            clearForm();
            return;
        }

        boolean success = entryService.logExit(vehicleNumberInput, exitGateIdInput);

        if (success) {
            System.out.println("\n  SUCCESS: Vehicle exit has been logged.");
        } else {
            System.out.println("\n  ERROR: Could not process exit.");
        }

        clearForm();
    }

    // Validates inputs
    public boolean validateExitForm() {
        return exitGateIdInput != null && !exitGateIdInput.isEmpty();
    }

    // Clears the inputs
    public void clearForm() {
        vehicleNumberInput = null;
        exitGateIdInput = null;
    }
}

