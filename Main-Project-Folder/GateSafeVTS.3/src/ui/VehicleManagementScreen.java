package ui;

import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import models.Vehicle;
import services.AuthService;
import services.VehicleService;
import ui.components.HeaderComponent;
import ui.components.FormHints;
import ui.components.SidebarComponent;

public class VehicleManagementScreen {
    private JFrame frame;
    private AuthService authService;
    private VehicleService vehicleService;

    public VehicleManagementScreen(JFrame frame, AuthService authService) {
        this.frame = frame;
        this.authService = authService;
        this.vehicleService = new VehicleService();
    }

    public JPanel getView() {
        JPanel layout = new JPanel(new BorderLayout());
        layout.add(HeaderComponent.createHeader(frame, authService, "Vehicle & Blacklist Management"), BorderLayout.NORTH);
        layout.add(SidebarComponent.createAdminSidebar(frame, authService, "VEHICLES"), BorderLayout.WEST);

        JPanel center = new JPanel(new BorderLayout(0, 15));
        center.setBackground(UITheme.BG_LIGHT);
        center.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Top Card: Register Vehicle Form + Search/Blacklist Actions
        JPanel topCard = UITheme.createCardPanel();
        topCard.setLayout(new BorderLayout(0, 12));

        JPanel formGrid = new JPanel(new GridLayout(2, 3, 10, 10));
        formGrid.setBackground(Color.WHITE);

        JTextField txtPlate = FormHints.text("e.g. ABC-1234");
        JTextField txtType = FormHints.text("e.g. Car or Bike");
        JTextField txtOwner = FormHints.text("e.g. Ali Ahmed");
        JTextField txtResidentId = FormHints.text("e.g. RES-1001");
        JTextField txtColor = FormHints.text("e.g. Silver");
        JTextField txtBrand = FormHints.text("e.g. Honda City");

        UITheme.styleTextField(txtPlate);
        UITheme.styleTextField(txtType);
        UITheme.styleTextField(txtOwner);
        UITheme.styleTextField(txtResidentId);
        UITheme.styleTextField(txtColor);
        UITheme.styleTextField(txtBrand);

        txtPlate.setBorder(BorderFactory.createTitledBorder("Plate Number"));
        txtType.setBorder(BorderFactory.createTitledBorder("Type (Car/Bike/etc.)"));
        txtOwner.setBorder(BorderFactory.createTitledBorder("Owner Name"));
        txtResidentId.setBorder(BorderFactory.createTitledBorder("Resident ID"));
        txtColor.setBorder(BorderFactory.createTitledBorder("Color"));
        txtBrand.setBorder(BorderFactory.createTitledBorder("Brand / Model"));

        formGrid.add(txtPlate);
        formGrid.add(txtType);
        formGrid.add(txtOwner);
        formGrid.add(txtResidentId);
        formGrid.add(txtColor);
        formGrid.add(txtBrand);

        JPanel actionStrip = new JPanel(new BorderLayout(10, 0));
        actionStrip.setBackground(Color.WHITE);

        JPanel leftActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftActions.setBackground(Color.WHITE);
        JButton btnAdd = UITheme.createStyledButton("Register Vehicle", UITheme.BLUE_PRIMARY, UITheme.BLUE_HOVER);
        JButton btnToggleBlacklist = UITheme.createStyledButton("Toggle Blacklist", UITheme.RED_DANGER, UITheme.RED_HOVER);
        leftActions.add(btnAdd);
        leftActions.add(btnToggleBlacklist);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchPanel.setBackground(Color.WHITE);
        JTextField txtSearch = FormHints.text("Search plate, owner, or resident");
        txtSearch.setColumns(16);
        UITheme.styleTextField(txtSearch);
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(txtSearch);

        actionStrip.add(leftActions, BorderLayout.WEST);
        actionStrip.add(searchPanel, BorderLayout.EAST);

        topCard.add(formGrid, BorderLayout.CENTER);
        topCard.add(actionStrip, BorderLayout.SOUTH);

        // Table
        String[] cols = {"Plate", "Type", "Owner", "Resident ID", "Color", "Brand", "Blacklisted", "Reason"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable table = new JTable(model);
        UITheme.styleTable(table);
        JScrollPane scrollPane = new JScrollPane(table);

        loadVehicles(model, "");

        btnAdd.addActionListener(e -> {
            String plate = txtPlate.getText().trim();
            String type = txtType.getText().trim();
            String owner = txtOwner.getText().trim();
            String resId = txtResidentId.getText().trim();
            String color = txtColor.getText().trim();
            String brand = txtBrand.getText().trim();

            if (plate.isEmpty() || type.isEmpty() || owner.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Plate, Type, and Owner are required.", "Missing Info", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Vehicle v = new Vehicle(plate, type, owner, resId, color, brand, false, "");
            if (vehicleService.registerVehicle(v)) {
                JOptionPane.showMessageDialog(frame, "Vehicle registered successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                txtPlate.setText("");
                txtType.setText("");
                txtOwner.setText("");
                txtResidentId.setText("");
                txtColor.setText("");
                txtBrand.setText("");
                loadVehicles(model, txtSearch.getText());
            } else {
                JOptionPane.showMessageDialog(frame, "Invalid plate format or vehicle already exists.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        btnToggleBlacklist.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(frame, "Please select a vehicle from the table first.", "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String plate = (String) model.getValueAt(row, 0);
            boolean currentlyBlacklisted = "YES".equals(model.getValueAt(row, 6));
            String reason = "";
            if (!currentlyBlacklisted) {
                reason = JOptionPane.showInputDialog(frame, "Enter blacklist reason for " + plate + ":");
                if (reason == null || reason.trim().isEmpty()) {
                    return;
                }
            }
            if (vehicleService.toggleBlacklist(plate, !currentlyBlacklisted, reason)) {
                loadVehicles(model, txtSearch.getText());
            }
        });

        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { loadVehicles(model, txtSearch.getText()); }
            public void removeUpdate(DocumentEvent e) { loadVehicles(model, txtSearch.getText()); }
            public void changedUpdate(DocumentEvent e) { loadVehicles(model, txtSearch.getText()); }
        });

        center.add(topCard, BorderLayout.NORTH);
        center.add(scrollPane, BorderLayout.CENTER);
        layout.add(center, BorderLayout.CENTER);
        return layout;
    }

    private void loadVehicles(DefaultTableModel model, String keyword) {
        model.setRowCount(0);
        for (Vehicle v : vehicleService.search(keyword)) {
            model.addRow(new Object[]{
                v.getPlateNumber(),
                v.getVehicleType(),
                v.getOwnerName(),
                v.getResidentId(),
                v.getColor(),
                v.getBrand(),
                v.isBlacklisted() ? "YES" : "NO",
                v.getBlacklistReason()
            });
        }
    }
}
