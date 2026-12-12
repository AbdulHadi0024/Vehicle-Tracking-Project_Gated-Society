package ui;

import models.Gate;
import services.AuthService;
import services.GateService;
import ui.components.HeaderComponent;
import ui.components.FormHints;
import ui.components.SidebarComponent;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/** Admin screen for creating, finding, and updating society gates. */
public class GateManagementScreen {
    private final JFrame frame;
    private final AuthService authService;
    private final GateService gateService;

    public GateManagementScreen(JFrame frame, AuthService authService) {
        this.frame = frame;
        this.authService = authService;
        this.gateService = new GateService();
    }

    public JPanel getView() {
        JPanel layout = new JPanel(new BorderLayout());
        layout.add(HeaderComponent.createHeader(frame, authService, "Gate Management"), BorderLayout.NORTH);
        layout.add(SidebarComponent.createAdminSidebar(frame, authService, "GATES"), BorderLayout.WEST);

        JPanel center = new JPanel(new BorderLayout(0, 14));
        center.setBackground(UITheme.BG_LIGHT);
        center.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));

        JPanel card = UITheme.createCardPanel();
        card.setLayout(new BorderLayout(0, 12));
        JPanel form = new JPanel(new GridLayout(2, 3, 12, 8));
        form.setBackground(Color.WHITE);
        JTextField id = field("Gate ID", "e.g. GATE-004");
        JTextField name = field("Gate name", "e.g. West Entrance");
        JTextField location = field("Location", "e.g. West perimeter");
        JComboBox<String> status = new JComboBox<>(new String[]{"ACTIVE", "INACTIVE"});
        status.setFont(UITheme.FONT_BODY);
        status.setBorder(BorderFactory.createTitledBorder("Status"));
        JButton save = UITheme.createStyledButton("Add gate", UITheme.BLUE_PRIMARY, UITheme.BLUE_HOVER);
        JButton clear = UITheme.createStyledButton("Clear form", UITheme.TEXT_MUTED, UITheme.TEXT_DARK);
        form.add(id); form.add(name); form.add(location); form.add(status); form.add(save); form.add(clear);

        JPanel tools = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        tools.setBackground(Color.WHITE);
        JTextField search = FormHints.text("Search gates by ID, name, or location");
        search.setColumns(24);
        UITheme.styleTextField(search);
        JButton update = UITheme.createStyledButton("Save selected gate", UITheme.GREEN_SUCCESS, UITheme.NAVY_DARK);
        JLabel message = new JLabel("Select a row to edit it, or fill the form to add a gate.");
        tools.add(new JLabel("Search gates:")); tools.add(search); tools.add(update); tools.add(message);
        card.add(form, BorderLayout.CENTER);
        card.add(tools, BorderLayout.SOUTH);

        DefaultTableModel model = new DefaultTableModel(new String[]{"Gate ID", "Gate Name", "Location", "Status"}, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(model);
        UITheme.styleTable(table);
        JScrollPane scroll = new JScrollPane(table);
        Runnable refresh = () -> loadRows(model, search.getText());
        refresh.run();

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.convertRowIndexToModel(table.getSelectedRow());
                id.setText(String.valueOf(model.getValueAt(row, 0)));
                name.setText(String.valueOf(model.getValueAt(row, 1)));
                location.setText(String.valueOf(model.getValueAt(row, 2)));
                status.setSelectedItem(String.valueOf(model.getValueAt(row, 3)));
                id.setEditable(false);
                save.setText("Add gate");
            }
        });
        search.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { refresh.run(); }
            public void removeUpdate(DocumentEvent e) { refresh.run(); }
            public void changedUpdate(DocumentEvent e) { refresh.run(); }
        });
        save.addActionListener(e -> {
            String gateId = id.getText().trim();
            String gateName = name.getText().trim();
            String gateLocation = location.getText().trim();
            if (gateId.isEmpty() || gateName.isEmpty() || gateLocation.isEmpty()) {
                message.setForeground(UITheme.RED_DANGER);
                message.setText("Enter an ID, name, and location first.");
                return;
            }
            if (gateService.addGate(new Gate(gateId, gateName, gateLocation, String.valueOf(status.getSelectedItem())))) {
                message.setForeground(UITheme.GREEN_SUCCESS);
                message.setText("Gate added and saved.");
                clearForm(id, name, location, status);
                refresh.run();
            } else {
                message.setForeground(UITheme.RED_DANGER);
                message.setText("That Gate ID already exists.");
            }
        });
        update.addActionListener(e -> {
            if (table.getSelectedRow() < 0) {
                message.setForeground(UITheme.RED_DANGER);
                message.setText("Select a gate in the table first.");
                return;
            }
            Gate gate = new Gate(id.getText().trim(), name.getText().trim(), location.getText().trim(), String.valueOf(status.getSelectedItem()));
            if (gate.getGateName().isEmpty() || gate.getLocation().isEmpty()) {
                message.setForeground(UITheme.RED_DANGER);
                message.setText("Gate name and location are required.");
                return;
            }
            if (gateService.updateGate(gate)) {
                message.setForeground(UITheme.GREEN_SUCCESS);
                message.setText("Gate details updated.");
                refresh.run();
            }
        });
        clear.addActionListener(e -> clearForm(id, name, location, status));

        center.add(card, BorderLayout.NORTH);
        center.add(scroll, BorderLayout.CENTER);
        layout.add(center, BorderLayout.CENTER);
        return layout;
    }

    private JTextField field(String title, String hint) {
        JTextField input = FormHints.text(hint);
        UITheme.styleTextField(input);
        input.setBorder(BorderFactory.createTitledBorder(title));
        return input;
    }

    private void clearForm(JTextField id, JTextField name, JTextField location, JComboBox<String> status) {
        id.setEditable(true);
        id.setText(""); name.setText(""); location.setText("");
        status.setSelectedItem("ACTIVE");
    }

    private void loadRows(DefaultTableModel model, String query) {
        model.setRowCount(0);
        String clean = query == null ? "" : query.trim().toLowerCase();
        List<Gate> gates = gateService.getAllGates();
        for (Gate gate : gates) {
            if (gate.getGateId().toLowerCase().contains(clean)
                    || gate.getGateName().toLowerCase().contains(clean)
                    || gate.getLocation().toLowerCase().contains(clean)
                    || gate.getStatus().toLowerCase().contains(clean)) {
                model.addRow(new Object[]{gate.getGateId(), gate.getGateName(), gate.getLocation(), gate.getStatus()});
            }
        }
    }
}
