package ui;

import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import models.Entry;
import models.Resident;
import models.Vehicle;
import services.AuthService;
import services.ReportService;
import services.VehicleService;
import ui.components.HeaderComponent;

public class ResidentPortal {
    private JFrame frame;
    private AuthService authService;
    private ReportService reportService;
    private VehicleService vehicleService;

    public ResidentPortal(JFrame frame, AuthService authService) {
        this.frame = frame;
        this.authService = authService;
        this.reportService = new ReportService();
        this.vehicleService = new VehicleService();
    }

    public JPanel getView() {
        JPanel layout = new JPanel(new BorderLayout());
        layout.add(HeaderComponent.createHeader(frame, authService, "Resident Portal"), BorderLayout.NORTH);

        JPanel center = new JPanel(new BorderLayout(0, 15));
        center.setBackground(UITheme.BG_LIGHT);
        center.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        //Welcome Card
        JPanel welcomeCard = UITheme.createCardPanel();
        welcomeCard.setLayout(new BorderLayout(10, 0));
        Resident current = (Resident) authService.getCurrentUser();
        JPanel infoPanel = new JPanel(new GridLayout(3, 1, 0, 4));
        infoPanel.setBackground(Color.WHITE);

        JLabel lblWelcome = new JLabel("Welcome, "+ current.getname());
        lblWelcome.setFont(UITheme.FONT_TITLE);

        lblWelcome.setForeground(UITheme.NAVY_DARK);
        JLabel lblInfo = new JLabel("Unit: "+ current.getUnitNumber() +" | Phone: "+ current.getphone());
        lblInfo.setFont(UITheme.FONT_BODY);
        lblInfo.setForeground(UITheme.TEXT_MUTED);

        java.util.List<Vehicle> myVehicles = vehicleService.getVehiclesByResident(current.getResidentId());
        StringBuilder plates = new StringBuilder();
        for (int i = 0; i < myVehicles.size(); i++) {
            if (i > 0) plates.append(", ");
            plates.append(myVehicles.get(i).getPlateNumber());
        }
        String vehicleText = myVehicles.isEmpty() ? "No registered vehicles yet" : plates.toString();
        JLabel lblVehicles = new JLabel("Registered Vehicles: " + vehicleText);
        lblVehicles.setFont(UITheme.FONT_BOLD);
        lblVehicles.setForeground(UITheme.BLUE_PRIMARY);
        
        // Adding the labels to the information panel
        infoPanel.add(lblWelcome);
        infoPanel.add(lblInfo);
        infoPanel.add(lblVehicles);

        // Adding the information panel to the welcome card
        welcomeCard.add(infoPanel, BorderLayout.WEST);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        searchPanel.setBackground(Color.WHITE);
        JTextField txtSearch = new JTextField(18);
        UITheme.styleTextField(txtSearch);

        searchPanel.add(new JLabel("Filter Trips:"));
        searchPanel.add(txtSearch);

        welcomeCard.add(searchPanel, BorderLayout.EAST);

        //History Table
        String[] cols = {"Vehicle Number", "Gate ID", "Entry Time", "Exit Time","Status"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable table = new JTable(model);
        UITheme.styleTable(table);
        JScrollPane scrollPane = new JScrollPane(table);
        loadEntries(model, "");
        
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                loadEntries(model, txtSearch.getText());
            }
            public void removeUpdate(DocumentEvent e) {
                loadEntries(model, txtSearch.getText());
            }
            public void changedUpdate(DocumentEvent e) {
                loadEntries(model, txtSearch.getText());
            }
        });
        center.add(welcomeCard, BorderLayout.NORTH);
        center.add(scrollPane, BorderLayout.CENTER);
        layout.add(center, BorderLayout.CENTER);
        return layout;
    }

    private void loadEntries(DefaultTableModel model, String keyword) {
        model.setRowCount(0);
        String clean = (keyword == null) ? "" : keyword.trim().toLowerCase();
        try {
            for( Entry en : reportService.getAllEntries()) {
                String inTime = (en.getEntryTime() != null) ? en.getEntryTime().toString() : "-";

                String outTime = (en.getExitTime() != null) ? en.getExitTime().toString() : "-";

                if (clean.isEmpty() || en.getVehicleNumber().toLowerCase().contains(clean) || inTime.toLowerCase().contains(clean)) {
                    model.addRow(new Object[]{
                        en.getVehicleNumber(),
                        en.getGateInId(), inTime, outTime, en.getStatus()
                    });
                }
            }
        } catch (Exception ex) { }
    }
}
