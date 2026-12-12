package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import models.Alert;
import services.AlertService;
import services.AuthService;
import ui.components.HeaderComponent;
import ui.components.SidebarComponent;

public class AlertManagementScreen {
    private JFrame frame;
    private AuthService authService;
    private AlertService alertService;

    public AlertManagementScreen(JFrame frame, AuthService authService) {
        this.frame = frame;
        this.authService = authService;
        this.alertService = new AlertService();
    }

    public JPanel getView() {
        JPanel layout = new JPanel(new BorderLayout());
        layout.add(HeaderComponent.createHeader(frame, authService, "Security Alerts"), BorderLayout.NORTH);
        layout.add(SidebarComponent.createAdminSidebar(frame, authService, "ALERTS"), BorderLayout.WEST);

        JPanel center = new JPanel(new BorderLayout(0, 15));
        center.setBackground(UITheme.BG_LIGHT);
        center.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(UITheme.BG_LIGHT);
        JLabel lblTitle = new JLabel("Active Security & Blacklist Alerts");
        lblTitle.setFont(UITheme.FONT_SUBTITLE);
        lblTitle.setForeground(UITheme.TEXT_DARK);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setBackground(UITheme.BG_LIGHT);
        JButton btnResolve = UITheme.createStyledButton("Resolve Selected Alert", UITheme.GREEN_SUCCESS, UITheme.NAVY_DARK);
        JButton btnRefresh = UITheme.createStyledButton("Refresh", UITheme.BLUE_PRIMARY, UITheme.BLUE_HOVER);
        btnPanel.add(btnResolve);
        btnPanel.add(btnRefresh);

        topBar.add(lblTitle, BorderLayout.WEST);
        topBar.add(btnPanel, BorderLayout.EAST);

        String[] cols = {"Alert ID", "Type", "Plate Number", "Message", "Timestamp"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        JTable table = new JTable(model);
        UITheme.styleTable(table);
        JScrollPane scrollPane = new JScrollPane(table);

        loadAlerts(model);

        btnRefresh.addActionListener(e -> loadAlerts(model));
        btnResolve.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(frame, "Please select an alert to resolve.", "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String alertId = (String) model.getValueAt(row, 0);
            alertService.resolveAlert(alertId);
            loadAlerts(model);
            JOptionPane.showMessageDialog(frame, "Alert " + alertId + " marked as resolved.", "Resolved", JOptionPane.INFORMATION_MESSAGE);
        });

        center.add(topBar, BorderLayout.NORTH);
        center.add(scrollPane, BorderLayout.CENTER);
        layout.add(center, BorderLayout.CENTER);
        return layout;
    }

    private void loadAlerts(DefaultTableModel model) {
        model.setRowCount(0);
        for (Alert a : alertService.getActiveAlerts()) {
            model.addRow(new Object[]{
                a.getAlertId(),
                a.getAlertType(),
                a.getPlateNumber(),
                a.getMessage(),
                a.getTimestamp()
            });
        }
    }
}
