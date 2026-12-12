package utils;

import java.util.UUID;

public class IdGenerator {

    // Generates a unique entry ID like "ENT-AB12CD34"
    public static String generateEntryId() {
        return "ENT-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    // Generates a unique gate ID like "GATE-AB12CD34"
    public static String generateGateId() {
        return "GATE-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
