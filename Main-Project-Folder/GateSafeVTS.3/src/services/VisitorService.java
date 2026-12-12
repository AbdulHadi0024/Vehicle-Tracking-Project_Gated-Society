package services;

import filehandlers.VisitorFileHandler;
import models.Visitor;
import utils.SystemLogger;
import utils.Validator;

import java.time.LocalDate;
import java.util.List;

public class VisitorService {

    private VisitorFileHandler fileHandler;

    // Room 1: Constructor
    public VisitorService() {
        this.fileHandler = new VisitorFileHandler();
    }

    // Room 2: Validate and save a new visitor
    public boolean registerVisitor(String name, String plate, String hostResidentId, String purpose) {
        if (!Validator.isNotEmpty(name) || !Validator.isValidPlate(plate)) {
            return false;
        }

        String visitorId = "VIS-" + (System.currentTimeMillis() % 100000);
        String today = LocalDate.now().toString();
        String safeHost = (hostResidentId == null) ? "" : hostResidentId.trim();
        String safePurpose = (purpose == null) ? "" : purpose.trim();

        Visitor visitor = new Visitor(visitorId, name.trim(), plate.trim(), safeHost, safePurpose, today);
        fileHandler.saveVisitor(visitor);

        SystemLogger.log("VISITOR_REGISTERED", "Guard",
                "Visitor: " + name + " | Plate: " + plate + " | Host: " + safeHost);
        return true;
    }

    // Room 3: Get all visitors
    public List<Visitor> getAllVisitors() {
        return fileHandler.readAllVisitors();
    }
}
