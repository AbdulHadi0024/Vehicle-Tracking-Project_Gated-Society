package ui;

import models.Entry;
import models.Gate;
import models.Guard;
import models.Resident;
import models.Vehicle;
import services.AuthService;
import services.GateService;
import services.GuardService;
import services.ReportService;
import services.ResidentService;
import services.VehicleService;
import ui.components.HeaderComponent;
import ui.components.SidebarComponent;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.BufferedWriter;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Searchable traffic report with readable people and account identifiers. */
public class ReportScreen {
    private final JFrame frame;
    private final AuthService authService;
    private final ReportService reportService;
    private final VehicleService vehicleService = new VehicleService();
    private final ResidentService residentService = new ResidentService();
    private final GuardService guardService = new GuardService();
    private final GateService gateService = new GateService();
    private final Map<String, Gate> gatesById = new HashMap<>();
    private final Map<String, Guard> guardsById = new HashMap<>();
    private final Map<String, Resident> residentsById = new HashMap<>();

    public ReportScreen(JFrame frame, AuthService authService) {
        this.frame = frame;
        this.authService = authService;
        this.reportService = new ReportService();
        refreshLookups();
    }

    public JPanel getView() {
        JPanel layout = new JPanel(new BorderLayout());
        layout.add(HeaderComponent.createHeader(frame, authService, "Traffic Reports"), BorderLayout.NORTH);
        layout.add(SidebarComponent.createAdminSidebar(frame, authService, "REPORTS"), BorderLayout.WEST);

        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setBackground(UITheme.BG_LIGHT);
        center.setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));
        JPanel filters = UITheme.createCardPanel();
        filters.setLayout(new FlowLayout(FlowLayout.LEFT, 12, 4));
        JTextField date = new JTextField(LocalDate.now().toString(), 12);
        UITheme.styleTextField(date);
        JComboBox<String> gateFilter = new JComboBox<>();
        gateFilter.addItem("All gates");
        for (Gate gate : gateService.getAllGates()) {
            String label = gate.getGateName() + " (" + gate.getGateId() + ")";
            gateFilter.addItem(label);
        }
        gateFilter.setFont(UITheme.FONT_BODY);
        JTextField search = new JTextField(15);
        UITheme.styleTextField(search);
        JButton apply = UITheme.createStyledButton("Apply filters", UITheme.BLUE_PRIMARY, UITheme.BLUE_HOVER);
        JButton today = UITheme.createStyledButton("Today", UITheme.NAVY_DARK, UITheme.NAVY_HOVER);
        JButton all = UITheme.createStyledButton("Show all", UITheme.TEXT_MUTED, UITheme.TEXT_DARK);
        JButton export = UITheme.createStyledButton("Export CSV", UITheme.GREEN_SUCCESS, UITheme.NAVY_DARK);
        JLabel summary = new JLabel(" ");
        filters.add(new JLabel("Entry date (YYYY-MM-DD):")); filters.add(date);
        filters.add(new JLabel("Gate:")); filters.add(gateFilter);
        filters.add(new JLabel("Find:")); filters.add(search);
        filters.add(apply); filters.add(today); filters.add(all); filters.add(export);

        String[] columns = {"Entry ID", "Vehicle Plate", "Owner Name", "Resident ID", "Guard Name", "Guard ID",
                "Entry Gate", "Entry Time", "Exit Time", "Status", "Visit Type", "Purpose / Details"};
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(model);
        UITheme.styleTable(table);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        int[] widths = {120, 120, 150, 110, 150, 110, 150, 170, 170, 100, 110, 220};
        for (int i = 0; i < widths.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        JScrollPane scroll = new JScrollPane(table);
        JPanel tablePanel = new JPanel(new BorderLayout(0, 8));
        tablePanel.setOpaque(false);
        tablePanel.add(summary, BorderLayout.NORTH);
        tablePanel.add(scroll, BorderLayout.CENTER);

        Runnable load = () -> {
            refreshLookups();
            String gateId = selectedGateId(gateFilter);
            List<Entry> rows = reportService.filterEntriesByDateAndGate(date.getText().trim(), gateId);
            String query = search.getText().trim().toLowerCase();
            model.setRowCount(0);
            for (Entry entry : rows) {
                Object[] row = describe(entry);
                StringBuilder searchable = new StringBuilder();
                for (Object value : row) searchable.append(value).append(' ');
                if (query.isEmpty() || searchable.toString().toLowerCase().contains(query)) model.addRow(row);
            }
            summary.setText("Showing " + model.getRowCount() + " matching vehicle movements");
        };
        apply.addActionListener(e -> load.run());
        today.addActionListener(e -> { date.setText(LocalDate.now().toString()); load.run(); });
        all.addActionListener(e -> { date.setText(""); gateFilter.setSelectedIndex(0); search.setText(""); load.run(); });
        gateFilter.addActionListener(e -> load.run());
        search.addActionListener(e -> load.run());
        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { load.run(); }
            public void removeUpdate(DocumentEvent e) { load.run(); }
            public void changedUpdate(DocumentEvent e) { load.run(); }
        });
        export.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Save traffic report");
            chooser.setSelectedFile(new File("GateSafe-Traffic-Report.csv"));
            if (chooser.showSaveDialog(frame) == JFileChooser.APPROVE_OPTION) {
                File destination = chooser.getSelectedFile();
                try (BufferedWriter writer = Files.newBufferedWriter(destination.toPath(), StandardCharsets.UTF_8,
                        StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
                    for (int c = 0; c < model.getColumnCount(); c++) {
                        if (c > 0) writer.write(',');
                        writer.write(csv(model.getColumnName(c)));
                    }
                    for (int r = 0; r < model.getRowCount(); r++) {
                        writer.newLine();
                        for (int c = 0; c < model.getColumnCount(); c++) {
                            if (c > 0) writer.write(',');
                            writer.write(csv(String.valueOf(model.getValueAt(r, c))));
                        }
                    }
                    JOptionPane.showMessageDialog(frame, "Report exported successfully.", "Export complete", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(frame, "Could not export the report: " + ex.getMessage(), "Export failed", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2 && table.getSelectedRow() >= 0) {
                    int row = table.convertRowIndexToModel(table.getSelectedRow());
                    StringBuilder details = new StringBuilder();
                    for (int c = 0; c < model.getColumnCount(); c++)
                        details.append(model.getColumnName(c)).append(": ").append(model.getValueAt(row, c)).append('\n');
                    JOptionPane.showMessageDialog(frame, details.toString(), "Vehicle Movement Details", JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });
        load.run();
        center.add(filters, BorderLayout.NORTH);
        center.add(tablePanel, BorderLayout.CENTER);
        layout.add(center, BorderLayout.CENTER);
        return layout;
    }

    private String selectedGateId(JComboBox<String> filter) {
        Object selected = filter.getSelectedItem();
        if (selected == null || filter.getSelectedIndex() == 0) return "ALL";
        String label = selected.toString();
        int start = label.lastIndexOf('(');
        int end = label.lastIndexOf(')');
        return start >= 0 && end > start ? label.substring(start + 1, end) : "ALL";
    }

    private Object[] describe(Entry entry) {
        Vehicle vehicle = vehicleService.findByPlate(entry.getVehicleNumber());
        Guard guard = guardsById.get(entry.getGuardId());
        Gate gate = gatesById.get(entry.getGateInId());
        String residentId = vehicle == null ? "-" : safe(vehicle.getResidentId());
        Resident resident = residentsById.get(residentId);
        return new Object[]{safe(entry.getEntryId()), safe(entry.getVehicleNumber()),
                resident != null ? safe(resident.getname()) : (vehicle == null ? "Unknown vehicle" : safe(vehicle.getOwnerName())), residentId,
                guard == null ? "Unknown guard" : safe(guard.getName()), safe(entry.getGuardId()),
                gate == null ? safe(entry.getGateInId()) : gate.getGateName() + " (" + gate.getGateId() + ")",
                entry.getEntryTime() == null ? "-" : entry.getEntryTime().toString(),
                entry.getExitTime() == null ? "Still inside" : entry.getExitTime().toString(), safe(entry.getStatus()),
                safe(entry.getVisitorType()), safe(entry.getVisitorDetails())};
    }

    private void refreshLookups() {
        gatesById.clear();
        for (Gate gate : gateService.getAllGates()) gatesById.put(gate.getGateId(), gate);
        guardsById.clear();
        for (Guard guard : guardService.getAllGuards()) guardsById.put(guard.getGuardId(), guard);
        residentsById.clear();
        for (Resident resident : residentService.getAllResidents()) residentsById.put(resident.getResidentId(), resident);
    }

    private String safe(String value) { return value == null || value.trim().isEmpty() ? "-" : value; }

    private String csv(String value) {
        String clean = value == null ? "" : value;
        return "\"" + clean.replace("\"", "\"\"") + "\"";
    }
}
