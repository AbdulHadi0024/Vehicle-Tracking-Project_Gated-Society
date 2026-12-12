package ui;

import models.Alert;
import models.Entry;
import models.Gate;
import models.Vehicle;
import models.Visitor;
import services.AlertService;
import services.AuthService;
import services.EntryService;
import services.GateService;
import services.VehicleService;
import services.VisitorService;
import utils.DateTimeUtil;
import utils.IdGenerator;
import ui.components.FormHints;
import ui.components.BrandLogo;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Modern Java Swing Dashboard for GateSafe Gated Society Security Console.
 */
public class SwingDashboard extends JFrame {

    private final EntryService entryService;
    private final GateService gateService;
    private final VehicleService vehicleService;
    private final AlertService alertService;
    private final VisitorService visitorService;
    private final AuthService authService;
    private final Runnable logoutAction;
    private Timer clockTimer;

    // Stat card labels
    private JLabel lblEnteredToday;
    private JLabel lblExitedToday;
    private JLabel lblInsideNow;
    private JLabel lblOverstayCount;
    private JLabel lblLiveClock;

    // Tabs
    private JTabbedPane tabbedPane;

    // Live View components
    private DefaultTableModel liveTableModel;
    private JTable liveTable;
    private TableRowSorter<DefaultTableModel> liveSorter;
    private JTextField txtLiveSearch;
    private JCheckBox chkOverstayOnly;

    // Entry Form components
    private JTextField txtEntryVehicle;
    private JComboBox<String> cmbEntryGate;
    private JTextField txtEntryGuard;
    private JComboBox<String> cmbVisitorType;
    private JLabel lblEntryDetailsLabel;
    private JTextField txtEntryDetails;
    private JTextField txtAllowedMinutes;
    private JLabel lblEntryStatus;

    // Exit Form components
    private JTextField txtExitVehicleSearch;
    private JLabel lblExitFoundInfo;
    private JComboBox<String> cmbExitGate;
    private JButton btnConfirmExit;
    private JLabel lblExitStatus;
    private Entry currentExitEntry;

    // History components
    private DefaultTableModel historyTableModel;
    private JTable historyTable;
    private TableRowSorter<DefaultTableModel> historySorter;
    private JTextField txtHistorySearch;

    // Alerts & Visitors components
    private DefaultTableModel alertTableModel;
    private JTable alertTable;
    private DefaultTableModel visitorTableModel;

    // Colors
    private static final Color CARD_BG = Color.WHITE;

    private static final int OVERSTAY_MINUTES = 120; // 2 hours

    public SwingDashboard() {
        this(null, null);
    }

    public SwingDashboard(AuthService authService, Runnable logoutAction) {
        this.authService = authService;
        this.logoutAction = logoutAction;
        this.entryService = new EntryService();
        this.gateService = new GateService();
        this.vehicleService = new VehicleService();
        this.alertService = new AlertService();
        this.visitorService = new VisitorService();

        initUI();
        refreshAllData();
        startClockTimer();
    }

    private void initUI() {
        setTitle("GateSafe - Security Guard Management Console");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 750);
        setMinimumSize(new Dimension(950, 620));
        setLocationRelativeTo(null);
        getContentPane().setBackground(UITheme.BG_LIGHT);
        setLayout(new BorderLayout(0, 10));

        // 1. Header Panel
        add(createHeaderPanel(), BorderLayout.NORTH);

        // 2. Center Panel (Stats Cards + Tabbed Content)
        JPanel centerPanel = new JPanel(new BorderLayout(0, 12));
        centerPanel.setOpaque(false);
        centerPanel.setBorder(new EmptyBorder(0, 16, 16, 16));

        centerPanel.add(createStatsPanel(), BorderLayout.NORTH);
        centerPanel.add(createTabbedPane(), BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);
    }

    // ==========================================
    // 1. HEADER PANEL
    // ==========================================
    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.NAVY_DARK);
        header.setBorder(new EmptyBorder(14, 20, 14, 20));

        // Title and Subtitle
        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 0, 2));
        titlePanel.setOpaque(false);

        JLabel lblTitle = new JLabel("GATESAFE VEHICLE TRACKING SYSTEM");
        lblTitle.setFont(UITheme.FONT_TITLE);
        lblTitle.setForeground(Color.WHITE);

        JLabel lblSubtitle = new JLabel("Guard Control Console | Real-Time Gate Security & Monitoring");
        lblSubtitle.setFont(UITheme.FONT_SMALL);
        lblSubtitle.setForeground(Color.WHITE);

        titlePanel.add(lblTitle);
        titlePanel.add(lblSubtitle);

        JPanel brandPanel = new JPanel(new BorderLayout(12, 0));
        brandPanel.setOpaque(false);
        Icon logo = BrandLogo.markIcon(56);
        if (logo != null) brandPanel.add(new JLabel(logo), BorderLayout.WEST);
        brandPanel.add(titlePanel, BorderLayout.CENTER);

        // Live Clock
        lblLiveClock = new JLabel();
        lblLiveClock.setFont(UITheme.FONT_BOLD);
        lblLiveClock.setForeground(Color.WHITE);
        lblLiveClock.setHorizontalAlignment(SwingConstants.RIGHT);

        JPanel headerActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        headerActions.setOpaque(false);
        JButton btnLogout = createStyledButton("Logout", UITheme.RED_DANGER, Color.WHITE);
        btnLogout.setToolTipText("Return to the sign-in screen");
        btnLogout.addActionListener(e -> logoutFromGuardConsole());
        headerActions.add(lblLiveClock);
        headerActions.add(btnLogout);

        header.add(brandPanel, BorderLayout.WEST);
        header.add(headerActions, BorderLayout.EAST);

        return header;
    }

    // ==========================================
    // 2. STATISTICS CARDS PANEL
    // ==========================================
    private JPanel createStatsPanel() {
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 14, 0));
        statsPanel.setOpaque(false);

        lblEnteredToday = new JLabel("0", SwingConstants.CENTER);
        lblExitedToday = new JLabel("0", SwingConstants.CENTER);
        lblInsideNow = new JLabel("0", SwingConstants.CENTER);
        lblOverstayCount = new JLabel("0", SwingConstants.CENTER);

        statsPanel.add(createStatCard("Vehicles Entered Today", lblEnteredToday, UITheme.BLUE_PRIMARY));
        statsPanel.add(createStatCard("Vehicles Exited Today", lblExitedToday, UITheme.GREEN_SUCCESS));
        statsPanel.add(createStatCard("Currently Inside", lblInsideNow, UITheme.BLUE_HOVER));
        statsPanel.add(createStatCard("Overstay Alerts (>2h)", lblOverstayCount, UITheme.RED_DANGER));

        return statsPanel;
    }

    private JPanel createStatCard(String title, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(8, 6));
        card.setBackground(CARD_BG);
        card.setBorder(new CompoundBorder(
                new LineBorder(UITheme.BORDER_GRAY, 1, true),
                new EmptyBorder(12, 14, 12, 14)));

        JPanel topRow = new JPanel(new BorderLayout());
        topRow.setOpaque(false);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(UITheme.FONT_SMALL.deriveFont(Font.BOLD));
        lblTitle.setForeground(UITheme.TEXT_MUTED);

        topRow.add(lblTitle, BorderLayout.WEST);

        valueLabel.setFont(UITheme.FONT_STAT_NUM.deriveFont(26f));
        valueLabel.setForeground(accentColor);

        // Bottom colored accent line
        JPanel line = new JPanel();
        line.setPreferredSize(new Dimension(100, 3));
        line.setBackground(accentColor);

        card.add(topRow, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(line, BorderLayout.SOUTH);

        return card;
    }

    // ==========================================
    // 3. TABS
    // ==========================================
    private JTabbedPane createTabbedPane() {
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(UITheme.FONT_BOLD);
        tabbedPane.setBackground(CARD_BG);
        tabbedPane.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);
        tabbedPane.setUI(new BasicTabbedPaneUI() {
            @Override
            protected Insets getTabInsets(int tabPlacement, int tabIndex) {
                return new Insets(9, 18, 9, 18);
            }

            @Override
            protected int calculateTabWidth(int tabPlacement, int tabIndex, FontMetrics metrics) {
                int naturalWidth = super.calculateTabWidth(tabPlacement, tabIndex, metrics);
                int count = tabPane.getTabCount();
                int availableWidth = Math.max(0, tabPane.getWidth() - tabPane.getInsets().left
                        - tabPane.getInsets().right - 8);
                int evenlySpacedWidth = count == 0 ? naturalWidth : availableWidth / count;
                return Math.max(naturalWidth, evenlySpacedWidth);
            }
        });

        tabbedPane.addTab("Live Vehicles Inside", createLiveViewTab());
        tabbedPane.addTab("Log Vehicle Entry", createLogEntryTab());
        tabbedPane.addTab("Log Vehicle Exit", createLogExitTab());
        tabbedPane.addTab("Visit History", createHistoryTab());
        tabbedPane.addTab("Security Alerts", createAlertsTab());
        tabbedPane.addTab("Visitors", createVisitorsTab());

        return tabbedPane;
    }

    // ------------------------------------------
    // TAB 1: LIVE VIEW SCREEN
    // ------------------------------------------
    private JPanel createLiveViewTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(CARD_BG);
        panel.setBorder(new EmptyBorder(14, 14, 14, 14));

        // Top Filter Bar
        JPanel topBar = new JPanel(new BorderLayout(10, 0));
        topBar.setOpaque(false);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchPanel.setOpaque(false);

        JLabel lblSearch = new JLabel("Search License Plate:");
        lblSearch.setFont(UITheme.FONT_SMALL.deriveFont(Font.BOLD));
        txtLiveSearch = FormHints.text("Filter by plate number");
        txtLiveSearch.setColumns(15);
        UITheme.styleTextField(txtLiveSearch);
        txtLiveSearch.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                applyLiveFilter();
            }
        });

        chkOverstayOnly = new JCheckBox("Show Overstay Vehicles Only (>120 mins)");
        chkOverstayOnly.setFont(UITheme.FONT_SMALL);
        chkOverstayOnly.setForeground(UITheme.RED_DANGER);
        chkOverstayOnly.setOpaque(false);
        chkOverstayOnly.addActionListener(e -> applyLiveFilter());

        searchPanel.add(lblSearch);
        searchPanel.add(txtLiveSearch);
        searchPanel.add(chkOverstayOnly);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionPanel.setOpaque(false);

        JButton btnQuickExit = createStyledButton("Log Exit For Selected", UITheme.AMBER_WARNING, Color.BLACK);
        btnQuickExit.addActionListener(e -> handleQuickExitSelected());

        JButton btnRefresh = createStyledButton("Refresh", UITheme.NAVY_DARK, Color.WHITE);
        btnRefresh.addActionListener(e -> refreshAllData());

        actionPanel.add(btnQuickExit);
        actionPanel.add(btnRefresh);

        topBar.add(searchPanel, BorderLayout.WEST);
        topBar.add(actionPanel, BorderLayout.EAST);

        // Table
        String[] columns = { "Visit ID", "Vehicle Plate", "Type", "Address / Purpose", "Entry Gate", "Guard ID",
                "Entry Time", "Duration", "Overstay Alert" };
        liveTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        liveTable = new JTable(liveTableModel);
        styleTable(liveTable);

        liveSorter = new TableRowSorter<>(liveTableModel);
        liveTable.setRowSorter(liveSorter);

        // Custom Cell Renderer to highlight overstay rows in light red/amber
        liveTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                int modelRow = table.convertRowIndexToModel(row);
                String overstay = (String) liveTableModel.getValueAt(modelRow, 8);

                if (isSelected) {
                    c.setBackground(UITheme.ROW_SELECTED);
                    c.setForeground(UITheme.TEXT_DARK);
                } else if ("OVERSTAY!".equals(overstay)) {
                    c.setBackground(UITheme.ALERT_SURFACE);
                    c.setForeground(UITheme.RED_DANGER);
                    if (col == 8) {
                        setFont(getFont().deriveFont(Font.BOLD));
                    }
                } else {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : UITheme.BG_LIGHT);
                    c.setForeground(UITheme.TEXT_DARK);
                }
                return c;
            }
        });

        panel.add(topBar, BorderLayout.NORTH);
        panel.add(new JScrollPane(liveTable), BorderLayout.CENTER);

        return panel;
    }

    private void applyLiveFilter() {
        String query = txtLiveSearch.getText().trim();
        boolean overstayOnly = chkOverstayOnly.isSelected();

        RowFilter<DefaultTableModel, Object> rf = new RowFilter<DefaultTableModel, Object>() {
            @Override
            public boolean include(Entry<? extends DefaultTableModel, ? extends Object> entry) {
                String plate = entry.getStringValue(1).toLowerCase();
                String overstay = entry.getStringValue(8);

                boolean matchesQuery = query.isEmpty() || plate.contains(query.toLowerCase());
                boolean matchesOverstay = !overstayOnly || "OVERSTAY!".equals(overstay);

                return matchesQuery && matchesOverstay;
            }
        };

        liveSorter.setRowFilter(rf);
    }

    private void handleQuickExitSelected() {
        int selectedRow = liveTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a vehicle from the table first.", "Selection Required",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = liveTable.convertRowIndexToModel(selectedRow);
        String plate = (String) liveTableModel.getValueAt(modelRow, 1);

        // Switch to Log Exit tab and pre-fill
        tabbedPane.setSelectedIndex(2);
        txtExitVehicleSearch.setText(plate);
        performExitSearch();
    }

    // ------------------------------------------
    // TAB 2: LOG VEHICLE ENTRY SCREEN
    // ------------------------------------------
    private JPanel createLogEntryTab() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(CARD_BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(Color.WHITE);
        formCard.setBorder(new CompoundBorder(
                new LineBorder(UITheme.BORDER_GRAY, 1, true),
                new EmptyBorder(24, 30, 24, 30)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title
        JLabel lblFormTitle = new JLabel("Log New Vehicle Arrival");
        lblFormTitle.setFont(UITheme.FONT_SUBTITLE);
        lblFormTitle.setForeground(UITheme.NAVY_DARK);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        formCard.add(lblFormTitle, gbc);

        // Subtitle
        JLabel lblFormDesc = new JLabel("Register an incoming car, verify gate security, and issue entry pass.");
        lblFormDesc.setFont(UITheme.FONT_SMALL);
        lblFormDesc.setForeground(UITheme.TEXT_MUTED);
        gbc.gridy = 1;
        formCard.add(lblFormDesc, gbc);

        // Vehicle Plate
        gbc.gridwidth = 1;
        gbc.gridy = 2;
        gbc.gridx = 0;
        JLabel lblPlate = new JLabel("Vehicle Plate Number:");
        lblPlate.setFont(UITheme.FONT_BOLD);
        formCard.add(lblPlate, gbc);

        gbc.gridx = 1;
        txtEntryVehicle = FormHints.text("e.g. ABC-1234");
        txtEntryVehicle.setColumns(18);
        UITheme.styleTextField(txtEntryVehicle);
        formCard.add(txtEntryVehicle, gbc);

        // Gate Selection
        gbc.gridy = 3;
        gbc.gridx = 0;
        JLabel lblGate = new JLabel("Entry Gate ID:");
        lblGate.setFont(UITheme.FONT_BOLD);
        formCard.add(lblGate, gbc);

        gbc.gridx = 1;
        cmbEntryGate = new JComboBox<>();
        UITheme.styleComboBox(cmbEntryGate);
        formCard.add(cmbEntryGate, gbc);

        // Guard ID
        gbc.gridy = 4;
        gbc.gridx = 0;
        JLabel lblGuard = new JLabel("Security Guard ID:");
        lblGuard.setFont(UITheme.FONT_BOLD);
        formCard.add(lblGuard, gbc);

        gbc.gridx = 1;
        txtEntryGuard = FormHints.text("Use your assigned guard ID");
        txtEntryGuard.setColumns(18);
        UITheme.styleTextField(txtEntryGuard);
        formCard.add(txtEntryGuard, gbc);

        // Visitor Type (RESIDENT vs VISITOR)
        gbc.gridy = 5;
        gbc.gridx = 0;
        JLabel lblType = new JLabel("Visitor Type:");
        lblType.setFont(UITheme.FONT_BOLD);
        formCard.add(lblType, gbc);

        gbc.gridx = 1;
        cmbVisitorType = new JComboBox<>(new String[] { "VISITOR", "RESIDENT" });
        UITheme.styleComboBox(cmbVisitorType);
        cmbVisitorType.addActionListener(e -> updateEntryTypeFields());
        formCard.add(cmbVisitorType, gbc);

        // Address (for Resident) or Category/Purpose (for Visitor)
        gbc.gridy = 6;
        gbc.gridx = 0;
        lblEntryDetailsLabel = new JLabel("Visitor Purpose (e.g. Delivery/Guest):");
        lblEntryDetailsLabel.setFont(UITheme.FONT_BOLD);
        formCard.add(lblEntryDetailsLabel, gbc);

        gbc.gridx = 1;
        txtEntryDetails = FormHints.text("e.g. Delivery or guest");
        txtEntryDetails.setColumns(18);
        UITheme.styleTextField(txtEntryDetails);
        formCard.add(txtEntryDetails, gbc);

        // Allowed Stay Minutes (Visitors only)
        gbc.gridy = 7;
        gbc.gridx = 0;
        JLabel lblAllowed = new JLabel("Allowed Time (Minutes):");
        lblAllowed.setFont(UITheme.FONT_BOLD);
        formCard.add(lblAllowed, gbc);

        gbc.gridx = 1;
        txtAllowedMinutes = FormHints.text("e.g. 120");
        txtAllowedMinutes.setColumns(18);
        UITheme.styleTextField(txtAllowedMinutes);
        formCard.add(txtAllowedMinutes, gbc);

        // Status Message Banner
        gbc.gridy = 8;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        lblEntryStatus = new JLabel(" ", SwingConstants.CENTER);
        lblEntryStatus.setFont(UITheme.FONT_BOLD);
        formCard.add(lblEntryStatus, gbc);

        // Submit Button
        gbc.gridy = 9;
        JButton btnSubmitEntry = createStyledButton("Authorize & Print Entry Slip", UITheme.BLUE_PRIMARY, Color.WHITE);
        btnSubmitEntry.setPreferredSize(new Dimension(260, 42));
        btnSubmitEntry.addActionListener(e -> handleSubmitEntry());
        formCard.add(btnSubmitEntry, gbc);

        panel.add(formCard);
        return panel;
    }

    private void updateEntryTypeFields() {
        String type = (String) cmbVisitorType.getSelectedItem();
        if ("RESIDENT".equalsIgnoreCase(type)) {
            lblEntryDetailsLabel.setText("Resident House / Address:");
            txtEntryDetails.setText("");
            txtAllowedMinutes.setText("Unlimited (Resident)");
            txtAllowedMinutes.setEnabled(false);
        } else {
            lblEntryDetailsLabel.setText("Visitor Purpose (e.g. Delivery/Guest):");
            txtEntryDetails.setText("Guest");
            txtAllowedMinutes.setText("120");
            txtAllowedMinutes.setEnabled(true);
        }
    }

    private void handleSubmitEntry() {
        String vehicleNumber = txtEntryVehicle.getText().trim();
        String guardId = txtEntryGuard.getText().trim();
        String selectedGate = (String) cmbEntryGate.getSelectedItem();
        String visitorType = (String) cmbVisitorType.getSelectedItem();
        String details = txtEntryDetails.getText().trim();

        if (vehicleNumber.isEmpty() || guardId.isEmpty() || selectedGate == null || details.isEmpty()) {
            showStatus(lblEntryStatus, "All fields (including Address/Purpose) are required.", UITheme.RED_DANGER);
            return;
        }

        int allowedMins = 0;
        if ("VISITOR".equalsIgnoreCase(visitorType)) {
            try {
                allowedMins = Integer.parseInt(txtAllowedMinutes.getText().trim());
                if (allowedMins <= 0) {
                    showStatus(lblEntryStatus, "Allowed minutes for visitors must be greater than 0.", UITheme.RED_DANGER);
                    return;
                }
            } catch (NumberFormatException ex) {
                showStatus(lblEntryStatus, "Please enter a valid number for Allowed Time (minutes).", UITheme.RED_DANGER);
                return;
            }
        }

        String gateId = selectedGate.split(" - ")[0];

        if (!gateService.isGateActive(gateId)) {
            showStatus(lblEntryStatus, "Selected Gate (" + gateId + ") is NOT ACTIVE or does not exist.", UITheme.RED_DANGER);
            return;
        }

        if (entryService.isVehicleInside(vehicleNumber)) {
            showStatus(lblEntryStatus, "Vehicle " + vehicleNumber + " is ALREADY INSIDE society premises!",
                    UITheme.RED_DANGER);
            return;
        }

        if (alertService.checkBlacklistOnEntry(vehicleNumber)) {
            Vehicle blacklisted = vehicleService.findByPlate(vehicleNumber);
            String reason = (blacklisted != null && blacklisted.getBlacklistReason() != null && !blacklisted.getBlacklistReason().isEmpty())
                    ? blacklisted.getBlacklistReason()
                    : "Security blacklist";
            showStatus(lblEntryStatus, "BLOCKED: Vehicle " + vehicleNumber + " is BLACKLISTED (" + reason + ")", UITheme.RED_DANGER);
            refreshAllData();
            JOptionPane.showMessageDialog(this,
                    "SECURITY ALERT: Vehicle " + vehicleNumber + " is BLACKLISTED!\nReason: " + reason + "\nEntry has been blocked and an alert was logged.",
                    "Blacklisted Vehicle", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String entryId = IdGenerator.generateEntryId();
        Entry entry = new Entry(entryId, vehicleNumber, gateId, guardId, LocalDateTime.now());
        entry.setVisitorType(visitorType);
        entry.setVisitorDetails(details);
        entry.setAllowedMinutes(allowedMins);

        boolean logged = entryService.logEntry(entry);
        if (logged) {
            if ("VISITOR".equalsIgnoreCase(visitorType)) {
                visitorService.registerVisitor(details, vehicleNumber, "", details);
            }
            showStatus(lblEntryStatus, "SUCCESS: Vehicle " + vehicleNumber + " logged! ID: " + entryId,
                    UITheme.GREEN_SUCCESS);
            txtEntryVehicle.setText("");
            refreshAllData();
            showEntrySlipDialog(entry);
        } else {
            showStatus(lblEntryStatus, "Failed to log entry. Please try again.", UITheme.RED_DANGER);
        }
    }

    // ------------------------------------------
    // TAB 3: LOG VEHICLE EXIT SCREEN
    // ------------------------------------------
    private JPanel createLogExitTab() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(CARD_BG);
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(Color.WHITE);
        formCard.setBorder(new CompoundBorder(
                new LineBorder(UITheme.BORDER_GRAY, 1, true),
                new EmptyBorder(24, 30, 24, 30)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title
        JLabel lblFormTitle = new JLabel("Process Vehicle Departure");
        lblFormTitle.setFont(UITheme.FONT_SUBTITLE);
        lblFormTitle.setForeground(UITheme.NAVY_DARK);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 3;
        formCard.add(lblFormTitle, gbc);

        // Subtitle
        JLabel lblFormDesc = new JLabel(
                "Search parked vehicle by license plate, compute parking stay, and log departure.");
        lblFormDesc.setFont(UITheme.FONT_SMALL);
        lblFormDesc.setForeground(UITheme.TEXT_MUTED);
        gbc.gridy = 1;
        formCard.add(lblFormDesc, gbc);

        // Search Vehicle
        gbc.gridwidth = 1;
        gbc.gridy = 2;
        gbc.gridx = 0;
        JLabel lblSearch = new JLabel("Vehicle Plate:");
        lblSearch.setFont(UITheme.FONT_BOLD);
        formCard.add(lblSearch, gbc);

        gbc.gridx = 1;
        txtExitVehicleSearch = FormHints.text("e.g. ABC-1234");
        txtExitVehicleSearch.setColumns(15);
        UITheme.styleTextField(txtExitVehicleSearch);
        txtExitVehicleSearch.addActionListener(e -> performExitSearch());
        formCard.add(txtExitVehicleSearch, gbc);

        gbc.gridx = 2;
        JButton btnFind = createStyledButton("Find Car", UITheme.NAVY_DARK, Color.WHITE);
        btnFind.addActionListener(e -> performExitSearch());
        formCard.add(btnFind, gbc);

        // Vehicle Info Card
        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.gridwidth = 3;
        lblExitFoundInfo = new JLabel("<html><i>Enter a plate number above and click 'Find Car'</i></html>");
        lblExitFoundInfo.setFont(UITheme.FONT_BODY);
        lblExitFoundInfo.setOpaque(true);
        lblExitFoundInfo.setBackground(UITheme.BG_LIGHT);
        lblExitFoundInfo.setBorder(new CompoundBorder(
                new LineBorder(UITheme.BORDER_GRAY, 1),
                new EmptyBorder(10, 14, 10, 14)));
        formCard.add(lblExitFoundInfo, gbc);

        // Exit Gate Selection
        gbc.gridy = 4;
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        JLabel lblGate = new JLabel("Exit Gate ID:");
        lblGate.setFont(UITheme.FONT_BOLD);
        formCard.add(lblGate, gbc);

        gbc.gridx = 1;
        gbc.gridwidth = 2;
        cmbExitGate = new JComboBox<>();
        UITheme.styleComboBox(cmbExitGate);
        formCard.add(cmbExitGate, gbc);

        // Status Message Banner
        gbc.gridy = 5;
        gbc.gridx = 0;
        gbc.gridwidth = 3;
        lblExitStatus = new JLabel(" ", SwingConstants.CENTER);
        lblExitStatus.setFont(UITheme.FONT_BOLD);
        formCard.add(lblExitStatus, gbc);

        // Confirm Exit Button
        gbc.gridy = 6;
        btnConfirmExit = createStyledButton("Confirm Departure & Open Gate", UITheme.GREEN_SUCCESS, Color.WHITE);
        btnConfirmExit.setPreferredSize(new Dimension(240, 42));
        setConfirmExitEnabled(false);
        btnConfirmExit.addActionListener(e -> handleConfirmExit());
        formCard.add(btnConfirmExit, gbc);

        panel.add(formCard);
        return panel;
    }

    private void performExitSearch() {
        String plate = txtExitVehicleSearch.getText().trim();
        if (plate.isEmpty()) {
            showStatus(lblExitStatus, "Please enter a vehicle license plate number.", UITheme.RED_DANGER);
            return;
        }

        currentExitEntry = entryService.findActiveEntry(plate);
        if (currentExitEntry == null) {
            lblExitFoundInfo.setText("<html><b style='color:#EF4444;'>Vehicle " + plate
                    + " is NOT currently inside the society.</b></html>");
            setConfirmExitEnabled(false);
            showStatus(lblExitStatus, "Vehicle not found inside.", UITheme.RED_DANGER);
        } else {
            String duration = DateTimeUtil.formatDuration(currentExitEntry.getEntryTime(),
                    DateTimeUtil.getCurrentDateTime());
            boolean isResident = "RESIDENT".equalsIgnoreCase(currentExitEntry.getVisitorType());
            boolean overstay = entryService.isEntryOverstay(currentExitEntry, OVERSTAY_MINUTES);

            String overstayBadge;
            if (isResident) {
                overstayBadge = "<b style='color:#2563EB;'>[RESIDENT - No Overstay Limit]</b>";
            } else if (overstay) {
                overstayBadge = "<b style='color:#DC2626;'>[OVERSTAY WARNING (> " +
                        (currentExitEntry.getAllowedMinutes() > 0 ? currentExitEntry.getAllowedMinutes() : OVERSTAY_MINUTES)
                        + " mins)]</b>";
            } else {
                overstayBadge = "<b style='color:#16A34A;'>[Visitor - Normal Stay]</b>";
            }

            String detailsLabel = isResident ? "Address" : "Purpose";
            String detailsVal = currentExitEntry.getVisitorDetails() != null && !currentExitEntry.getVisitorDetails().isEmpty()
                    ? currentExitEntry.getVisitorDetails() : "-";

            lblExitFoundInfo.setText("<html>" +
                    "<b>Vehicle:</b> " + currentExitEntry.getVehicleNumber() + " (" + currentExitEntry.getVisitorType() + ")<br>" +
                    "<b>Visit ID:</b> " + currentExitEntry.getEntryId() + "<br>" +
                    "<b>" + detailsLabel + ":</b> " + detailsVal + "<br>" +
                    "<b>Entry Gate:</b> " + currentExitEntry.getGateInId() + " &nbsp;|&nbsp; <b>Arrived:</b> " + DateTimeUtil.formatDateTime(currentExitEntry.getEntryTime()) + "<br>" +
                    "<b>Duration Inside:</b> " + duration + " &nbsp; " + overstayBadge +
                    "</html>");

            setConfirmExitEnabled(true);
            showStatus(lblExitStatus, "Vehicle found. Select exit gate to process.", UITheme.GREEN_SUCCESS);
        }
    }

    private void handleConfirmExit() {
        if (currentExitEntry == null) {
            return;
        }

        String selectedGate = (String) cmbExitGate.getSelectedItem();
        if (selectedGate == null) {
            showStatus(lblExitStatus, "Please select an exit gate.", UITheme.RED_DANGER);
            return;
        }

        String exitGateId = selectedGate.split(" - ")[0];

        if (!gateService.isGateActive(exitGateId)) {
            showStatus(lblExitStatus, "Gate " + exitGateId + " is not active.", UITheme.RED_DANGER);
            return;
        }

        Entry exitedEntry = currentExitEntry;
        boolean success = entryService.logExit(exitedEntry.getVehicleNumber(), exitGateId);
        if (success) {
            showStatus(lblExitStatus,
                    "SUCCESS: Vehicle " + exitedEntry.getVehicleNumber() + " exit has been logged!",
                    UITheme.GREEN_SUCCESS);
            lblExitFoundInfo.setText("<html><i>Exit processed successfully. Ready for next vehicle.</i></html>");
            txtExitVehicleSearch.setText("");
            setConfirmExitEnabled(false);
            currentExitEntry = null;
            refreshAllData();
        } else {
            showStatus(lblExitStatus, "Error processing exit. Please try again.", UITheme.RED_DANGER);
        }
    }

    private void showEntrySlipDialog(Entry entry) {
        boolean isResident = "RESIDENT".equalsIgnoreCase(entry.getVisitorType());
        String detailsTitle = isResident ? "Address       : " : "Purpose       : ";
        String allowedStr = isResident ? "Unlimited (Resident)" : entry.getAllowedMinutes() + " minutes";

        String slip =
                "========================================\n" +
                "        GATESAFE - ENTRY SLIP           \n" +
                "========================================\n" +
                "Entry ID      : " + entry.getEntryId() + "\n" +
                "Vehicle No.   : " + entry.getVehicleNumber() + "\n" +
                "Type          : " + entry.getVisitorType() + "\n" +
                detailsTitle + entry.getVisitorDetails() + "\n" +
                "Entry Gate    : " + entry.getGateInId() + "\n" +
                "Guard ID      : " + entry.getGuardId() + "\n" +
                "Entry Time    : " + DateTimeUtil.formatDateTime(entry.getEntryTime()) + "\n" +
                "Allowed Stay  : " + allowedStr + "\n" +
                "========================================\n" +
                "   Please keep this slip until exit.    \n" +
                "========================================";

        showSlipPopup("Vehicle Entry Slip - " + entry.getVehicleNumber(), slip);
    }

    private void showSlipPopup(String title, String slipText) {
        JTextArea textArea = new JTextArea(slipText);
        textArea.setFont(new Font("Consolas", Font.PLAIN, 13));
        textArea.setEditable(false);
        textArea.setBackground(UITheme.BG_LIGHT);
        textArea.setBorder(new EmptyBorder(10, 12, 10, 12));
        JOptionPane.showMessageDialog(this, new JScrollPane(textArea), title, JOptionPane.INFORMATION_MESSAGE);
    }

    // ------------------------------------------
    // TAB 4: VISIT HISTORY SCREEN
    // ------------------------------------------
    private JPanel createHistoryTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(CARD_BG);
        panel.setBorder(new EmptyBorder(14, 14, 14, 14));

        // Top Filter
        JPanel topBar = new JPanel(new BorderLayout(10, 0));
        topBar.setOpaque(false);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchPanel.setOpaque(false);

        JLabel lblSearch = new JLabel("Search History:");
        lblSearch.setFont(UITheme.FONT_SMALL.deriveFont(Font.BOLD));
        txtHistorySearch = FormHints.text("Search plate or visit details");
        txtHistorySearch.setColumns(18);
        txtHistorySearch.setFont(UITheme.FONT_BODY);
        UITheme.styleTextField(txtHistorySearch);
        txtHistorySearch.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                String text = txtHistorySearch.getText().trim();
                if (text.isEmpty()) {
                    historySorter.setRowFilter(null);
                } else {
                    historySorter.setRowFilter(RowFilter.regexFilter("(?i)" + text));
                }
            }
        });

        searchPanel.add(lblSearch);
        searchPanel.add(txtHistorySearch);

        JButton btnRefresh = createStyledButton("Refresh History", UITheme.NAVY_DARK, Color.WHITE);
        btnRefresh.addActionListener(e -> refreshAllData());

        topBar.add(searchPanel, BorderLayout.WEST);
        topBar.add(btnRefresh, BorderLayout.EAST);

        // Table
        String[] columns = { "Visit ID", "Vehicle Plate", "Type", "Address / Purpose", "Gate In", "Gate Out",
                "Guard ID", "Entry Time", "Exit Time", "Status" };
        historyTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        historyTable = new JTable(historyTableModel);
        styleTable(historyTable);

        historySorter = new TableRowSorter<>(historyTableModel);
        historyTable.setRowSorter(historySorter);

        panel.add(topBar, BorderLayout.NORTH);
        panel.add(new JScrollPane(historyTable), BorderLayout.CENTER);

        return panel;
    }

    // ==========================================
    // REFRESH & DATA LOADING
    // ==========================================
    public void refreshAllData() {
        // 1. Update Stats Cards
        lblEnteredToday.setText(String.valueOf(entryService.getTodayEntryCount()));
        lblExitedToday.setText(String.valueOf(entryService.getTodayExitCount()));
        lblInsideNow.setText(String.valueOf(entryService.getCurrentInsideCount()));
        lblOverstayCount.setText(String.valueOf(entryService.getOverstayVehicles(OVERSTAY_MINUTES).size()));

        // 2. Populate Gates Dropdown
        populateGateDropdowns();

        // 3. Update Live Table
        liveTableModel.setRowCount(0);
        List<Entry> insideList = entryService.getVehiclesInside();
        for (Entry e : insideList) {
            String duration = DateTimeUtil.formatDuration(e.getEntryTime(), DateTimeUtil.getCurrentDateTime());
            boolean isResident = "RESIDENT".equalsIgnoreCase(e.getVisitorType());
            boolean isOverstay = entryService.isEntryOverstay(e, OVERSTAY_MINUTES);
            String alertText = isResident ? "Resident" : (isOverstay ? "OVERSTAY!" : "Normal");

            liveTableModel.addRow(new Object[] {
                    e.getEntryId(),
                    e.getVehicleNumber(),
                    e.getVisitorType() != null ? e.getVisitorType() : "VISITOR",
                    e.getVisitorDetails() != null && !e.getVisitorDetails().isEmpty() ? e.getVisitorDetails() : "-",
                    e.getGateInId(),
                    e.getGuardId(),
                    DateTimeUtil.formatDateTime(e.getEntryTime()),
                    duration,
                    alertText
            });
        }

        // 4. Update History Table
        historyTableModel.setRowCount(0);
        List<Entry> allList = entryService.getAllEntries();
        for (Entry e : allList) {
            historyTableModel.addRow(new Object[] {
                    e.getEntryId(),
                    e.getVehicleNumber(),
                    e.getVisitorType() != null ? e.getVisitorType() : "VISITOR",
                    e.getVisitorDetails() != null && !e.getVisitorDetails().isEmpty() ? e.getVisitorDetails() : "-",
                    e.getGateInId(),
                    e.getGateOutId() != null ? e.getGateOutId() : "-",
                    e.getGuardId(),
                    e.getEntryTime() != null ? DateTimeUtil.formatDateTime(e.getEntryTime()) : "-",
                    e.getExitTime() != null ? DateTimeUtil.formatDateTime(e.getExitTime()) : "-",
                    e.getStatus()
            });
        }

        // 5. Update Alerts Table
        if (alertTableModel != null) {
            alertTableModel.setRowCount(0);
            for (Alert a : alertService.getActiveAlerts()) {
                alertTableModel.addRow(new Object[] {
                        a.getAlertId(),
                        a.getAlertType(),
                        a.getPlateNumber(),
                        a.getMessage(),
                        a.getTimestamp()
                });
            }
        }

        // 6. Update Visitors Table
        if (visitorTableModel != null) {
            visitorTableModel.setRowCount(0);
            for (Visitor v : visitorService.getAllVisitors()) {
                visitorTableModel.addRow(new Object[] {
                        v.getVisitorId(),
                        v.getName(),
                        v.getPlateNumber(),
                        v.getHostResidentId(),
                        v.getPurpose(),
                        v.getVisitDate()
                });
            }
        }
    }

    private JPanel createAlertsTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(CARD_BG);
        panel.setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        JLabel lblTitle = new JLabel("Active Security & Blacklist Alerts");
        lblTitle.setFont(UITheme.FONT_BOLD);
        lblTitle.setForeground(UITheme.NAVY_DARK);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton btnResolve = createStyledButton("Resolve Selected", UITheme.GREEN_SUCCESS, Color.WHITE);
        JButton btnRefresh = createStyledButton("Refresh", UITheme.NAVY_DARK, Color.WHITE);
        actions.add(btnResolve);
        actions.add(btnRefresh);

        topBar.add(lblTitle, BorderLayout.WEST);
        topBar.add(actions, BorderLayout.EAST);

        String[] cols = { "Alert ID", "Type", "Plate Number", "Message", "Timestamp" };
        alertTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        alertTable = new JTable(alertTableModel);
        styleTable(alertTable);

        btnRefresh.addActionListener(e -> refreshAllData());
        btnResolve.addActionListener(e -> {
            int row = alertTable.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Please select an alert to resolve.", "No Selection", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String alertId = (String) alertTableModel.getValueAt(row, 0);
            alertService.resolveAlert(alertId);
            refreshAllData();
        });

        panel.add(topBar, BorderLayout.NORTH);
        panel.add(new JScrollPane(alertTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel createVisitorsTab() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(CARD_BG);
        panel.setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        JLabel lblTitle = new JLabel("Registered Visitors Log");
        lblTitle.setFont(UITheme.FONT_BOLD);
        lblTitle.setForeground(UITheme.NAVY_DARK);

        JButton btnRefresh = createStyledButton("Refresh", UITheme.NAVY_DARK, Color.WHITE);
        btnRefresh.addActionListener(e -> refreshAllData());

        topBar.add(lblTitle, BorderLayout.WEST);
        topBar.add(btnRefresh, BorderLayout.EAST);

        String[] cols = { "Visitor ID", "Name / Details", "Plate Number", "Host Resident ID", "Purpose", "Visit Date" };
        visitorTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable visitorTable = new JTable(visitorTableModel);
        styleTable(visitorTable);

        panel.add(topBar, BorderLayout.NORTH);
        panel.add(new JScrollPane(visitorTable), BorderLayout.CENTER);
        return panel;
    }

    private void populateGateDropdowns() {
        DefaultComboBoxModel<String> entryModel = new DefaultComboBoxModel<>();
        DefaultComboBoxModel<String> exitModel = new DefaultComboBoxModel<>();

        List<Gate> gates = gateService.getAllGates();
        for (Gate g : gates) {
            String label = g.getGateId() + " - " + g.getGateName();
            if ("ACTIVE".equalsIgnoreCase(g.getStatus())) {
                entryModel.addElement(label);
                exitModel.addElement(label);
            }
        }

        cmbEntryGate.setModel(entryModel);
        cmbExitGate.setModel(exitModel);
    }

    // ==========================================
    // HELPERS & STYLING
    // ==========================================
    private void startClockTimer() {
        DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("EEEE, dd MMM yyyy | HH:mm:ss");
        clockTimer = new Timer(1000, e -> {
            lblLiveClock.setText(LocalDateTime.now().format(timeFmt));
        });
        clockTimer.start();
        lblLiveClock.setText(LocalDateTime.now().format(timeFmt));
    }

    private void logoutFromGuardConsole() {
        int choice = JOptionPane.showConfirmDialog(this,
                "Return to the main sign-in screen?", "Guard Logout", JOptionPane.YES_NO_OPTION);
        if (choice != JOptionPane.YES_OPTION) return;
        if (clockTimer != null) clockTimer.stop();
        if (authService != null) authService.logout();
        dispose();
        if (logoutAction != null) {
            logoutAction.run();
        } else {
            main.Main.main(new String[0]);
        }
    }

    private void styleTable(JTable table) {
        UITheme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    }

    private JButton createStyledButton(String text, Color bg, Color fg) {
        Color hover = bg.equals(UITheme.GREEN_SUCCESS) ? UITheme.GREEN_HOVER
                : bg.equals(UITheme.AMBER_WARNING) ? UITheme.AMBER_HOVER
                : bg.equals(UITheme.RED_DANGER) ? UITheme.RED_HOVER
                : bg.equals(UITheme.NAVY_DARK) ? UITheme.NAVY_HOVER : UITheme.BLUE_HOVER;
        return UITheme.createStyledButton(text, bg, fg, hover);
    }

    private void showStatus(JLabel label, String text, Color color) {
        label.setText(text);
        label.setForeground(color);
    }

    private void setConfirmExitEnabled(boolean enabled) {
        btnConfirmExit.setEnabled(enabled);
        btnConfirmExit.setBackground(enabled ? UITheme.GREEN_SUCCESS : UITheme.BG_LIGHT);
        btnConfirmExit.setForeground(enabled ? Color.WHITE : UITheme.TEXT_MUTED);
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            new SwingDashboard().setVisible(true);
        });
    }
}

