package utils;

import java.io.File;
import java.nio.file.Paths;

public class Constants {
    /** Data paths are relative to the project folder used to launch GateSafe. */
    public static final String DATA_DIR = Paths.get("data").toString() + File.separator;
    public static final String ENTRIES_FILE = DATA_DIR + "Prepareentries.csv";
    public static final String GATES_FILE = DATA_DIR + "Preparegates.csv";
    public static final String VEHICLES_FILE = DATA_DIR + "vehicles.csv";
    public static final String VISITORS_FILE = DATA_DIR + "visitors.csv";
    public static final String ALERTS_FILE = DATA_DIR + "alerts.csv";
    public static final String GUARDS_FILE = DATA_DIR + "guards.csv";
    public static final String RESIDENTS_FILE = DATA_DIR + "residents.csv";
    public static final String ADMINS_FILE = DATA_DIR + "admins.csv";
    public static final String LOG_FILE = DATA_DIR + "system_log.txt";

    public static final int OVERSTAY_LIMIT_MINUTES = 240;

}
