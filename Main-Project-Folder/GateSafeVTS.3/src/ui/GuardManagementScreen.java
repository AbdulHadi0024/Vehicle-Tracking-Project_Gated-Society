package ui;

import javax.swing.*;
import javax.swing.event.*;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import java.util.List;
import models.Guard;
import services.AuthService;
import services.GuardService;
import ui.components.HeaderComponent;
import ui.components.FormHints;
import ui.components.SidebarComponent;

public class GuardManagementScreen {
    private JFrame frame;
    private AuthService authService;
    private GuardService guardService;

    public GuardManagementScreen(JFrame frame, AuthService authservice) {
        this.frame = frame;
        this.authService = authservice;
        this.guardService = new GuardService();
    }

    public JPanel getView() {
        JPanel layout = new JPanel(new BorderLayout());
        layout.add(HeaderComponent.createHeader(frame, authService, "Guard Management"), BorderLayout.NORTH);
        layout.add(SidebarComponent.createAdminSidebar(frame, authService, "GUARDS"), BorderLayout.WEST);

        JPanel center = new JPanel(new BorderLayout(0, 15));
        center.setBackground(UITheme.BG_LIGHT);
        center.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        //Top Card ( Form + Action strip )
        JPanel topCard = UITheme.createCardPanel();
        topCard.setLayout(new BorderLayout(0, 12));
        
        JPanel formGrid = new JPanel(new GridLayout(2, 4, 10, 10));
        formGrid.setBackground(Color.WHITE);

        // Creating 6 Text Fields
        JTextField txtId = FormHints.text("e.g. GRD-001");
        JTextField txtName = FormHints.text("e.g. Ali Ahmed");
        JTextField txtUser = FormHints.text("Choose a username");
        JPasswordField txtPass = FormHints.password("Choose a password");
        JTextField txtGate = FormHints.text("e.g. GATE-002 (active)");
        JTextField txtPhone = FormHints.text("e.g. +923001234567");

        // Styling text fields
        UITheme.styleTextField(txtId);
        UITheme.styleTextField(txtName);
        UITheme.styleTextField(txtUser);
        UITheme.styleTextField(txtPass);
        UITheme.styleTextField(txtGate);
        UITheme.styleTextField(txtPhone);    

        // Giving each of text boxes a title border
        txtId.setBorder(BorderFactory.createTitledBorder("Guard Id"));
        formGrid.add(txtId);

        txtName.setBorder(BorderFactory.createTitledBorder("Full Name"));
        formGrid.add(txtName);

        txtUser.setBorder(BorderFactory.createTitledBorder("Username"));
        formGrid.add(txtUser);
        
        txtPass.setBorder(BorderFactory.createTitledBorder("Password"));
        formGrid.add(txtPass);

        txtGate.setBorder(BorderFactory.createTitledBorder("Assigned Gate"));
        formGrid.add(txtGate);

        txtPhone.setBorder(BorderFactory.createTitledBorder("Phone"));
        formGrid.add(txtPhone);

        JComboBox<String> cmbShift = new JComboBox<>(new String[]{
            "Morning", "Evening", "Night"
        });

        cmbShift.setBorder(BorderFactory.createTitledBorder("Shift"));
        formGrid.add(cmbShift);

        JButton btnAdd = UITheme.createStyledButton("Register Guard", UITheme.BLUE_PRIMARY, UITheme.BLUE_HOVER);
        formGrid.add(btnAdd);

        //Search and Reassign bar
        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        actionBar.setBackground(Color.WHITE);

        JTextField txtSearch = FormHints.text("Find guard by ID or name");
        UITheme.styleTextField(txtSearch);
        txtSearch.setPreferredSize(new Dimension(220, 34));

        JButton btnReassign = UITheme.createStyledButton("Reassign Gate", UITheme.NAVY_DARK, UITheme.NAVY_HOVER);

        JLabel lblStatus = new JLabel(" ");

        actionBar.add(new JLabel("Live Search"));
        actionBar.add(txtSearch);
        actionBar.add(btnReassign);
        actionBar.add(lblStatus);

        topCard.add(formGrid, BorderLayout.CENTER);
        topCard.add(actionBar, BorderLayout.SOUTH);

        // Guard Table (center)
        String[] cols = {
            "Guard ID",
            "Name",
            "Username",
            "Shift",
            "Assigned Gate",
            "Phone"
        };
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable table = new JTable(model);
        UITheme.styleTable(table);
        
        JScrollPane scrollPane = new JScrollPane(table);
        loadTableData(model, guardService.getAllGuards(), "");

        // Interactive actions

        // Live Search
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
           public void insertUpdate(DocumentEvent e) {
            loadTableData(model, guardService.getAllGuards(), txtSearch.getText());
           } 
           
           public void removeUpdate(DocumentEvent e) {
            loadTableData(model, guardService.getAllGuards(),txtSearch.getText());
           }

           public void changedUpdate(DocumentEvent e) {
            loadTableData(model, guardService.getAllGuards(), txtSearch.getText());
           }
        });

        // Register Button
        btnAdd.addActionListener(e -> {
            if (txtId.getText().trim().isEmpty() || txtName.getText().trim().isEmpty()
                    || txtUser.getText().trim().isEmpty() || txtPass.getPassword().length == 0
                    || txtGate.getText().trim().isEmpty() || txtPhone.getText().trim().isEmpty()) {
                lblStatus.setForeground(UITheme.RED_DANGER);
                lblStatus.setText("Complete the required guard fields first.");
                return; }


            Guard g = new Guard(
                txtId.getText().trim(), 
                txtName.getText().trim(), 
                txtUser.getText().trim(),
                new String(txtPass.getPassword()).trim(),
                (String) cmbShift.getSelectedItem(),
                txtGate.getText().trim(),
                txtPhone.getText().trim()
            );
            if(guardService.registerGuard(g)) {
                lblStatus.setForeground(UITheme.GREEN_SUCCESS);
                lblStatus.setText("Guard registered!");
                loadTableData(model, guardService.getAllGuards(), "");
                txtGate.setText("");
                txtId.setText("");
                txtName.setText("");
                txtPass.setText("");
                txtPhone.setText("");
                txtSearch.setText("");
                txtUser.setText("");   
            } else {
                lblStatus.setForeground(UITheme.RED_DANGER);
                lblStatus.setText("Error: Guard ID already exists!");
            }
        });

        // Reassign Gate Button
        btnReassign.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) {
                JOptionPane.showMessageDialog(frame, "Please click a guard row in the table first.");
                return;
            }
            String guardId = model.getValueAt(row, 0).toString();
            String newGate = JOptionPane.showInputDialog(frame, "Enter new Gate ID for "+ guardId +":");
            if (newGate!= null && !newGate.trim().isEmpty()) {
                guardService.assignGate(guardId, newGate.trim());
                loadTableData(model, guardService.getAllGuards(), txtSearch.getText());
                lblStatus.setForeground(UITheme.GREEN_SUCCESS);
                lblStatus.setText("Updated gate for "+ guardId);
            }
        });
        center.add(topCard, BorderLayout.NORTH);
        center.add(scrollPane, BorderLayout.CENTER);
        layout.add(center, BorderLayout.CENTER);
        return layout;
    }

    // Private Helper Method
    private void loadTableData(DefaultTableModel model, List<Guard> list, String keyword) {
        model.setRowCount(0);
        String clean = (keyword == null) ? "" : keyword.trim().toLowerCase();
        for (Guard g : list) {
            boolean match = clean.isEmpty() || g.getGuardId().toLowerCase().contains(clean) || g.getName().toLowerCase().contains(clean) || g.getAssignedGateId().toLowerCase().contains(clean) || g.getShift().toLowerCase().contains(clean);

            if (match) {
                model.addRow(new Object[]{
                g.getGuardId(), g.getName(), g.getUsername(), g.getShift(), g.getAssignedGateId(), g.getPhone()
                });
            }
        }
    }
}
