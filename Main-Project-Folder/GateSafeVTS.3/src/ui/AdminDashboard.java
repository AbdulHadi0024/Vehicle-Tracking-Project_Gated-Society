package ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDate;
import services.AuthService;
import services.ReportService;
import services.ResidentService;
import services.GuardService;
import services.VehicleService;
import services.GateService;
import services.AlertService;
import ui.components.HeaderComponent;
import ui.components.SidebarComponent;

public class AdminDashboard {
    private JFrame frame;
    private AuthService authService;
    private ReportService reportService;
    private ResidentService residentService;
    private final GuardService guardService = new GuardService();
    private final VehicleService vehicleService = new VehicleService();
    private final GateService gateService = new GateService();
    private final AlertService alertService = new AlertService();
    private JLabel lblEntriesCount = new JLabel("0");
    private JLabel lblExitsCount = new JLabel("0");
    private JLabel lblInsideCount = new JLabel("0");
    private JLabel lblResidentCount = new JLabel("0");
    private JLabel lblGuardCount = new JLabel("0");
    private JLabel lblVehicleCount = new JLabel("0");
    private JLabel lblGateCount = new JLabel("0");
    private JLabel lblAlertCount = new JLabel("0");

    public AdminDashboard(JFrame frame, AuthService authService) {
        this.frame = frame;
        this.authService = authService;
        this.reportService = new ReportService();
        this.residentService = new ResidentService();
    }

    public JPanel getView() {
        JPanel layout = new JPanel(new BorderLayout());
        layout.add(HeaderComponent.createHeader(frame, authService, "Admin Dashboard"), BorderLayout.NORTH);

        layout.add(SidebarComponent.createAdminSidebar(frame, authService, "DASHBOARD"), BorderLayout.WEST);

        JPanel center = new JPanel(new BorderLayout(0, 20));
        center.setBackground(UITheme.BG_LIGHT);
        
        center.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        // Top strip ( Title + Refresh button )
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(UITheme.BG_LIGHT);

        JLabel lblHeading = new JLabel("Live Society Overview (Click any card for details)");
        lblHeading.setFont(UITheme.FONT_SUBTITLE);
        lblHeading.setForeground(UITheme.TEXT_DARK);

        JButton btnRefresh = UITheme.createStyledButton("Refresh Stats", UITheme.BLUE_PRIMARY, UITheme.BLUE_HOVER);
        btnRefresh.addActionListener(e -> refreshStats());

        topBar.add(lblHeading, BorderLayout.WEST);
        topBar.add(btnRefresh, BorderLayout.EAST);
        center.add(topBar, BorderLayout.NORTH);

        // Card columns adapt to the available content width.
        JPanel grid = new JPanel(new GridLayout(0, 4, 12, 12) {
            @Override
            public void layoutContainer(Container parent) {
                int width = parent.getWidth();
                setColumns(width < 560 ? 2 : width < 1000 ? 3 : 4);
                super.layoutContainer(parent);
            }
        });
        grid.setBackground(UITheme.BG_LIGHT);

        Runnable openReports = () -> {
            frame.setContentPane(new ReportScreen(frame, authService).getView());
            frame.revalidate();
            frame.repaint();
        };

        Runnable openResidents = () -> {
            frame.setContentPane(new ResidentManagementScreen(frame, authService).getView());
            frame.revalidate();
            frame.repaint();
        };

        //Adding 4 cards to grid
        grid.add(createStatCard("Today's Entries", lblEntriesCount, UITheme.BLUE_PRIMARY, openReports));

        grid.add(createStatCard("Today's Exits", lblExitsCount, UITheme.NAVY_DARK, openReports));

        grid.add(createStatCard("Vehicles Inside Now", lblInsideCount, UITheme.GREEN_SUCCESS, openReports));

        grid.add(createStatCard("Registered Residents", lblResidentCount, UITheme.BLUE_HOVER, openResidents));
        grid.add(createStatCard("Registered Guards", lblGuardCount, UITheme.NAVY_HOVER,
                () -> navigate(new GuardManagementScreen(frame, authService).getView())));
        grid.add(createStatCard("Registered Vehicles", lblVehicleCount, UITheme.BLUE_PRIMARY,
                () -> navigate(new VehicleManagementScreen(frame, authService).getView())));
        grid.add(createStatCard("Active Gates", lblGateCount, UITheme.GREEN_SUCCESS,
                () -> navigate(new GateManagementScreen(frame, authService).getView())));
        grid.add(createStatCard("Open Alerts", lblAlertCount, UITheme.RED_DANGER,
                () -> navigate(new AlertManagementScreen(frame, authService).getView())));

        JPanel dashboardBody = new JPanel(new BorderLayout(0, 12));
        dashboardBody.setOpaque(false);
        dashboardBody.add(grid, BorderLayout.CENTER);
        JPanel shortcuts = new JPanel(new BorderLayout(0, 6));
        shortcuts.setBackground(UITheme.BG_LIGHT);
        JLabel quickActionsLabel = new JLabel("Quick actions");
        quickActionsLabel.setFont(UITheme.FONT_SMALL.deriveFont(Font.BOLD));
        quickActionsLabel.setForeground(UITheme.TEXT_MUTED);
        shortcuts.add(quickActionsLabel, BorderLayout.NORTH);
        JPanel actionButtons = new JPanel(new GridLayout(1, 5, 8, 0));
        actionButtons.setOpaque(false);
        actionButtons.add(shortcut("Add resident", () -> navigate(new ResidentManagementScreen(frame, authService).getView())));
        actionButtons.add(shortcut("Add guard", () -> navigate(new GuardManagementScreen(frame, authService).getView())));
        actionButtons.add(shortcut("Add vehicle", () -> navigate(new VehicleManagementScreen(frame, authService).getView())));
        actionButtons.add(shortcut("Manage gates", () -> navigate(new GateManagementScreen(frame, authService).getView())));
        actionButtons.add(shortcut("View reports", () -> navigate(new ReportScreen(frame, authService).getView())));
        shortcuts.add(actionButtons, BorderLayout.CENTER);
        dashboardBody.add(shortcuts, BorderLayout.SOUTH);
        center.add(dashboardBody, BorderLayout.CENTER);
        refreshStats();

        //Auto-Refresh Timer (every 5 seconds)
        Timer autoTimer = new Timer(5000, e -> {
            if (layout.isDisplayable()) {
                refreshStats();
            }
        });
        autoTimer.start();
        layout.add(center, BorderLayout.CENTER);
        return layout;
    }

    private JPanel createStatCard(String title, JLabel countLabel, Color accentColor, Runnable onClick) {
        JPanel card = new JPanel(new BorderLayout(0, 3)) {
            @Override
            protected void paintComponent(Graphics graphics) {
                Graphics2D g2 = (Graphics2D) graphics.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.setColor(UITheme.BORDER_GRAY);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.setColor(accentColor);
                g2.fillRoundRect(0, 0, 6, getHeight(), 16, 16);
                g2.dispose();
                super.paintComponent(graphics);
            }
        };
        card.setOpaque(false);
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createEmptyBorder(12, 16, 10, 12));
        card.setPreferredSize(new Dimension(180, 112));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        card.setToolTipText("Click to view details");
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(UITheme.FONT_SMALL.deriveFont(Font.BOLD));
        lblTitle.setForeground(UITheme.TEXT_MUTED);
        countLabel.setFont(UITheme.FONT_STAT_NUM.deriveFont(28f));
        countLabel.setForeground(accentColor);
        JLabel lblHint = new JLabel("Open details");
        lblHint.setFont(UITheme.FONT_SMALL.deriveFont(11f));
        lblHint.setForeground(UITheme.TEXT_MUTED);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(countLabel, BorderLayout.CENTER);
        card.add(lblHint, BorderLayout.SOUTH);

        // Hover and Click listener
        MouseAdapter cardMouse = new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                card.setBackground(UITheme.SURFACE_HOVER);
            }

            public void mouseExited(MouseEvent e) {
                card.setBackground(Color.WHITE);
            }

            public void mouseClicked(MouseEvent e) {
                if (onClick != null) {
                    onClick.run();
                }
            }
        };
        card.addMouseListener(cardMouse);
        lblTitle.addMouseListener(cardMouse);
        countLabel.addMouseListener(cardMouse);
        lblHint.addMouseListener(cardMouse);
        return card;
    }

    private void refreshStats() {
        String today = LocalDate.now().toString();
        try {
            lblEntriesCount.setText(String.valueOf(reportService.countTotalEntriesToday(today)));

            lblExitsCount.setText(String.valueOf(reportService.countTotalExitsToday(today)));

            lblInsideCount.setText(String.valueOf(reportService.countCurrentlyInside()));
        } catch (Exception ex) {
            lblEntriesCount.setText("0");
            lblExitsCount.setText("0");
            lblInsideCount.setText("0");
            
        }
        lblResidentCount.setText(String.valueOf(residentService.getAllResidents().size()));
        lblGuardCount.setText(String.valueOf(guardService.getAllGuards().size()));
        lblVehicleCount.setText(String.valueOf(vehicleService.getAllVehicles().size()));
        int activeGates = 0;
        for (models.Gate gate : gateService.getAllGates()) if ("ACTIVE".equalsIgnoreCase(gate.getStatus())) activeGates++;
        lblGateCount.setText(String.valueOf(activeGates));
        lblAlertCount.setText(String.valueOf(alertService.getActiveAlerts().size()));
    }

    private JButton shortcut(String label, Runnable action) {
        JButton button = UITheme.createStyledButton(label, UITheme.BLUE_PRIMARY, UITheme.BLUE_HOVER);
        button.setFont(UITheme.FONT_SMALL.deriveFont(Font.BOLD));
        button.setBorder(BorderFactory.createEmptyBorder(7, 8, 7, 8));
        button.addActionListener(e -> action.run());
        return button;
    }

    private void navigate(JPanel view) {
        frame.setContentPane(view);
        frame.revalidate();
        frame.repaint();
    }
}
