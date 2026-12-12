package ui;

import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.DefaultTableModel;


import java.awt.*;
import java.util.List;
import models.Resident;
import services.AuthService;
import services.ResidentService;
import ui.components.HeaderComponent;
import ui.components.FormHints;
import ui.components.SidebarComponent;

public class ResidentManagementScreen {
    private JFrame frame;
    private AuthService authService;
    private ResidentService residentService;

    public ResidentManagementScreen(JFrame frame, AuthService authservice) {
        this.frame = frame;
        this.authService = authservice;
        this.residentService = new ResidentService();
    }

    public JPanel getView() {
        JPanel layout = new JPanel(new BorderLayout());
        layout.add(HeaderComponent.createHeader(frame, authService, "Resident Management"), BorderLayout.NORTH);

        layout.add(SidebarComponent.createAdminSidebar(frame, authService, "RESIDENTS"), BorderLayout.WEST);

        JPanel center = new JPanel(new BorderLayout(0, 15));
        center.setBackground(UITheme.BG_LIGHT);
        center.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Top Card (Form + Live Search)
        JPanel topCard = UITheme.createCardPanel();
        topCard.setLayout(new BorderLayout(0, 12));

        JPanel formGrid = new JPanel(new GridLayout(2, 4, 10, 10));
        formGrid.setBackground(Color.WHITE);

        // Creating 7 text fields
        JTextField txtId = FormHints.text("e.g. RES-1001");
        JTextField txtName = FormHints.text("e.g. Ayesha Khan");
        JTextField txtUnit = FormHints.text("e.g. B-204");
        JTextField txtPhone = FormHints.text("e.g. +923001234567");
        JTextField txtEmail = FormHints.text("e.g. ayesha@example.com");
        JTextField txtUser = FormHints.text("Choose a username");
        JPasswordField txtPass = FormHints.password("Choose a password");

        // Styling text fields
        UITheme.styleTextField(txtId);
        UITheme.styleTextField(txtName);
        UITheme.styleTextField(txtUnit);
        UITheme.styleTextField(txtPhone);
        UITheme.styleTextField(txtEmail);
        UITheme.styleTextField(txtUser);
        UITheme.styleTextField(txtPass);

        // Giving each of text boxes a title border 
        txtId.setBorder(BorderFactory.createTitledBorder("ResidentID"));
        formGrid.add(txtId);

        txtName.setBorder(BorderFactory.createTitledBorder("Full Name"));
        formGrid.add(txtName);

        txtUnit.setBorder(BorderFactory.createTitledBorder("Unit No"));
        formGrid.add(txtUnit);

        txtPhone.setBorder(BorderFactory.createTitledBorder("Phone"));
        formGrid.add(txtPhone);

        txtEmail.setBorder(BorderFactory.createTitledBorder("Email"));
        formGrid.add(txtEmail);

        txtUser.setBorder(BorderFactory.createTitledBorder("Username"));
        formGrid.add(txtUser);

        txtPass.setBorder(BorderFactory.createTitledBorder("Password"));
        formGrid.add(txtPass);

        JPanel btnBox = new JPanel(new  FlowLayout(FlowLayout.LEFT, 8, 5));
        
        JButton btnAdd = UITheme.createStyledButton("Register", UITheme.BLUE_PRIMARY, UITheme.BLUE_HOVER);
        JButton btnClear = UITheme.createStyledButton("Clear", UITheme.TEXT_MUTED, UITheme.TEXT_DARK);

        btnBox.add(btnAdd);
        btnBox.add(btnClear);

        formGrid.add(btnBox);

        // Search Bar + Status Label
        JPanel searchStrip = new JPanel(new BorderLayout(10, 0));
        searchStrip.setBackground(Color.WHITE);

        JTextField txtSearch = FormHints.text("Search residents by name, ID, or phone");
        UITheme.styleTextField(txtSearch);
        txtSearch.setPreferredSize(new Dimension(260, 34));

        JLabel lblStatus = new JLabel("");

        JPanel searchLeft = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchLeft.setBackground(Color.WHITE);
        searchLeft.add(new JLabel("Live Search:"));
        searchLeft.add(txtSearch);

        searchStrip.add(searchLeft, BorderLayout.WEST);
        searchStrip.add(lblStatus, BorderLayout.CENTER);

        topCard.add(formGrid, BorderLayout.CENTER);
        topCard.add(searchStrip, BorderLayout.SOUTH);

        // Resident Table
        String[] cols = {"ID", "Name", "Unit", "Phone", "Email", "Username"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        JTable table = new JTable(model);
        UITheme.styleTable(table);

        loadTableData(model, residentService.getAllResidents());
        JScrollPane scrollPane = new JScrollPane(table);

        // Interactive Actions

        // Live Search
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) {
                loadTableData(model, residentService.search(txtSearch.getText()));
            }
            public void removeUpdate(DocumentEvent e) {
                loadTableData(model, residentService.search(txtSearch.getText()));
            }
            public void changedUpdate(DocumentEvent e) {
                loadTableData(model, residentService.search(txtSearch.getText()));
            }
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (!e.getValueIsAdjusting() && row != -1) {
                lblStatus.setForeground(UITheme.NAVY_DARK);
                lblStatus.setText("Selected: "+ model.getValueAt(row, 1) + " (Unit " + model.getValueAt(row, 2) + ")");
            }
        });
        
        btnAdd.addActionListener(e -> {
            if (txtId.getText().trim().isEmpty() || txtName.getText().trim().isEmpty()
                    || txtUnit.getText().trim().isEmpty() || txtPhone.getText().trim().isEmpty()
                    || txtEmail.getText().trim().isEmpty() || txtUser.getText().trim().isEmpty()
                    || txtPass.getPassword().length == 0) {
                lblStatus.setForeground(UITheme.RED_DANGER);
                lblStatus.setText("Complete all resident fields before registering.");
                return;
            }
            if (txtId.getText().contains(",") || txtName.getText().contains(",") || txtUnit.getText().contains(",")
                    || txtPhone.getText().contains(",") || txtEmail.getText().contains(",") || txtUser.getText().contains(",")) {
                lblStatus.setForeground(UITheme.RED_DANGER);
                lblStatus.setText("Commas are not supported in CSV fields.");
                return;
            }

            Resident r = new Resident(
                txtId.getText().trim(), 
                txtName.getText().trim(), 
                txtUnit.getText().trim(),
                txtPhone.getText().trim(),
                txtEmail.getText().trim(),
                txtUser.getText().trim(),
                new String(txtPass.getPassword()).trim());
            
            if (residentService.registerResident(r)) {
                lblStatus.setForeground(UITheme.GREEN_SUCCESS);
                lblStatus.setText("Resident Registered!");
                loadTableData(model, residentService.getAllResidents());
                txtId.setText("");
                txtName.setText("");
                txtUnit.setText("");
                txtPhone.setText("");
                txtEmail.setText("");
                txtUser.setText("");
                txtPass.setText("");
            } else {
                lblStatus.setForeground(UITheme.RED_DANGER);
                lblStatus.setText("Error: Resident ID already exists!");
            }
        });

        // Clear Button Click
        btnClear.addActionListener(e -> {
            txtId.setText("");
            txtName.setText("");
            txtUnit.setText("");
            txtPhone.setText("");
            txtEmail.setText("");
            txtUser.setText("");
            txtPass.setText("");
            lblStatus.setText(" ");
        });
        center.add(topCard, BorderLayout.NORTH);
        center.add(scrollPane, BorderLayout.CENTER);
        layout.add(center, BorderLayout.CENTER);
        return layout;
    }

    private void loadTableData(DefaultTableModel model, List<Resident> list) {
        model.setRowCount(0);
        for(Resident r : list) {
            model.addRow(new Object[]{
                r.getResidentId(), r.getname(), r.getUnitNumber(), r.getphone(), r.getemail(), r.getusername()
            });
        }
    }
}
