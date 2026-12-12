package filehandlers;

import models.Visitor;
import utils.Constants;

import java.util.ArrayList;
import java.util.List;

public class VisitorFileHandler extends FileHandler {

    public VisitorFileHandler() {
        super(Constants.VISITORS_FILE);
    }

    public void saveVisitor(Visitor visitor) {
        appendLine(visitor.toCSV());
    }

    public List<Visitor> readAllVisitors() {
        List<Visitor> list = new ArrayList<>();
        List<String> lines = readAllLines();

        for (String line : lines) {
            Visitor v = Visitor.fromCSV(line);
            if (v != null) {
                list.add(v);
            }
        }
        return list;
    }
}
