package ui.components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import services.AuthService;
import ui.AdminDashboard;
import ui.ResidentManagementScreen;
import ui.GuardManagementScreen;
import ui.ReportScreen;
import ui.VehicleManagementScreen;
import ui.AlertManagementScreen;
import ui.GateManagementScreen;
import ui.UITheme;

public class SidebarComponent {
    public static JPanel createAdminSidebar(JFrame frame, AuthService authservice, String activePage) {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UITheme.NAVY_DARK);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 12, 20, 12));

        // App brand title
        Icon logo = BrandLogo.markIcon(62);
        if (logo != null) {
            JLabel lblLogo = new JLabel(logo);
            lblLogo.setAlignmentX(Component.LEFT_ALIGNMENT);
            sidebar.add(lblLogo);
            sidebar.add(Box.createRigidArea(new Dimension(0, 8)));
        }
        JLabel lblBrand = new JLabel("GateSafe VTS");
        lblBrand.setForeground(Color.WHITE);
        lblBrand.setFont(UITheme.FONT_TITLE);
        lblBrand.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(lblBrand);
        sidebar.add(Box.createRigidArea(new Dimension(0, 25)));

        // Creating Navigation buttons
        JButton btnDash = createNavButton("Dashboard", activePage.equals("DASHBOARD"));
        JButton btnRes = createNavButton("Residents", activePage.equals("RESIDENTS"));
        JButton btnGuard = createNavButton("Guards", activePage.equals("GUARDS"));
        JButton btnVehicles = createNavButton("Vehicles", activePage.equals("VEHICLES"));
        JButton btnAlerts = createNavButton("Alerts", activePage.equals("ALERTS"));
        JButton btnGates = createNavButton("Gates", activePage.equals("GATES"));
        JButton btnRep = createNavButton("Reports", activePage.equals("REPORTS"));

        // Attaching clicking actions to switch screen
        btnDash.addActionListener(e -> {
            frame.setContentPane(new AdminDashboard(frame, authservice).getView());
            frame.revalidate();
            frame.repaint();
        });

        btnRes.addActionListener(e -> {
            frame.setContentPane(new ResidentManagementScreen(frame, authservice).getView());
            frame.revalidate();
            frame.repaint();
        });

        btnGuard.addActionListener(e -> {
            frame.setContentPane(new GuardManagementScreen(frame, authservice).getView());
            frame.revalidate();
            frame.repaint();
        });

        btnVehicles.addActionListener(e -> {
            frame.setContentPane(new VehicleManagementScreen(frame, authservice).getView());
            frame.revalidate();
            frame.repaint();
        });

        btnAlerts.addActionListener(e -> {
            frame.setContentPane(new AlertManagementScreen(frame, authservice).getView());
            frame.revalidate();
            frame.repaint();
        });

        btnGates.addActionListener(e -> {
            frame.setContentPane(new GateManagementScreen(frame, authservice).getView());
            frame.revalidate();
            frame.repaint();
        });

        btnRep.addActionListener(e -> {
            frame.setContentPane(new ReportScreen(frame, authservice).getView());
            frame.revalidate();
            frame.repaint();
        });

        // Adding the buttons and spaces between them
        sidebar.add(btnDash);
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));

        sidebar.add(btnRes);
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));

        sidebar.add(btnGuard);
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));

        sidebar.add(btnVehicles);
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));

        sidebar.add(btnAlerts);
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));

        sidebar.add(btnGates);
        sidebar.add(Box.createRigidArea(new Dimension(0, 8)));

        sidebar.add(btnRep);

        return sidebar;
    }

    private static JButton createNavButton(String label, boolean isActive) {
        String display = isActive ? "> " + label : label;
        Color normalColor = isActive ? UITheme.BLUE_PRIMARY : UITheme.NAVY_DARK;
        JButton btn = new JButton(display);
        btn.setBackground(normalColor);
        btn.setForeground(Color.WHITE);
        btn.setFont(UITheme.FONT_BOLD);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        //Hover effect
        if (!isActive) {
            btn.addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) {
                    btn.setBackground(UITheme.NAVY_HOVER);
                }
                public void mouseExited(MouseEvent e) {
                    btn.setBackground(UITheme.NAVY_DARK);
                }
            });
        }
    
        return btn;
    }
}
