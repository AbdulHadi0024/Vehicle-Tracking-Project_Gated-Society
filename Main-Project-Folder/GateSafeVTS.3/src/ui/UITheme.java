package ui;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;

public class UITheme {
    
    // Declairing colors and fonts, to use in ui
    // Fixed Forest & Cream palette shared by every screen.
    public static final Color BG_LIGHT = Color.decode("#FAF8F1");
    public static final Color SURFACE = Color.decode("#FFFDF7");
    public static final Color NAVY_DARK = Color.decode("#174A3A");
    public static final Color NAVY_HOVER = Color.decode("#21624D");
    public static final Color BLUE_PRIMARY = Color.decode("#287A55");
    public static final Color BLUE_HOVER = Color.decode("#1F6546");
    public static final Color RED_DANGER = Color.decode("#B93838");
    public static final Color RED_HOVER = Color.decode("#982B2B");
    public static final Color GREEN_SUCCESS = Color.decode("#21835A");
    public static final Color GREEN_HOVER = Color.decode("#176B49");
    public static final Color AMBER_WARNING = Color.decode("#D6A84F");
    public static final Color AMBER_HOVER = Color.decode("#B78932");
    public static final Color BORDER_GRAY = Color.decode("#DED8C8");
    public static final Color ROW_SELECTED = Color.decode("#E7F1E8");
    public static final Color ALERT_SURFACE = Color.decode("#FCEBE8");
    public static final Color SURFACE_HOVER = Color.decode("#F3F0E6");
    public static final Color TEXT_DARK = Color.decode("#292D27");
    public static final Color TEXT_MUTED = Color.decode("#65675D");

    // Declairing fonts
    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 25);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FONT_STAT_NUM = new Font("Segoe UI", Font.BOLD, 32);


    public static JButton createStyledButton(String text, Color normalBg, Color hoverBg) {
        return createStyledButton(text, normalBg, Color.WHITE, hoverBg);
    }

    public static JButton createStyledButton(String text, Color normalBg, Color foreground, Color hoverBg) {
        JButton btn = new JButton(text);
        btn.setBackground(normalBg);
        btn.setForeground(foreground);
        btn.setFont(FONT_BOLD);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.putClientProperty("gatesafe.normalBackground", normalBg);
        btn.putClientProperty("gatesafe.hoverBackground", hoverBg);
        
        // on hover action
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                if (btn.isEnabled()) btn.setBackground((Color) btn.getClientProperty("gatesafe.hoverBackground"));
            }
            public void mouseExited(MouseEvent e) {
                if (btn.isEnabled()) btn.setBackground((Color) btn.getClientProperty("gatesafe.normalBackground"));
            }
        });
        return btn;
    }

    public static void styleTextField(JTextField field) {
        field.setBackground(Color.WHITE);
        field.setFont(FONT_BODY);
        Border normalBorder = BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER_GRAY, 1), BorderFactory.createEmptyBorder(6, 10, 6, 10));

        Border focusBorder = BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BLUE_PRIMARY, 2), BorderFactory.createEmptyBorder(5, 9, 5, 9));
        field.setBorder(normalBorder);
        field.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                field.setBorder(focusBorder);
            }
            public void focusLost(FocusEvent e) {
                field.setBorder(normalBorder);
            }
        });
    }

    public static void styleComboBox(JComboBox<?> comboBox) {
        comboBox.setBackground(Color.WHITE);
        comboBox.setForeground(TEXT_DARK);
        comboBox.setFont(FONT_BODY);
    }

    public static JPanel createCardPanel() {
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER_GRAY, 1), BorderFactory.createEmptyBorder(18, 18, 18, 18)));
        return card;
    }

    public static void styleTable(JTable table) {
        table.setFont(FONT_BODY);
        table.setRowHeight(32);
        table.setGridColor(BORDER_GRAY);
        table.setSelectionBackground(ROW_SELECTED);
        table.setSelectionForeground(TEXT_DARK);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setBackground(NAVY_DARK);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setFont(FONT_BOLD);
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));
        table.getTableHeader().setOpaque(true);
        table.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel headerCell = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                headerCell.setOpaque(true);
                headerCell.setBackground(NAVY_DARK);
                headerCell.setForeground(Color.WHITE);
                headerCell.setFont(FONT_BOLD);
                headerCell.setHorizontalAlignment(SwingConstants.LEFT);
                headerCell.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 1, NAVY_HOVER),
                        BorderFactory.createEmptyBorder(0, 10, 0, 8)));
                return headerCell;
            }
        });
        table.setFillsViewportHeight(true);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer(){
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? SURFACE : SURFACE_HOVER);
                }

                String val = (value == null) ? "" : value.toString();
                if (val.equalsIgnoreCase("INSIDE")) {
                    c.setForeground(GREEN_SUCCESS);
                    c.setFont(FONT_BOLD);
                }
                else if(val.equalsIgnoreCase("EXITED") || val.equalsIgnoreCase("OUTSIDE")) {
                    c.setForeground(TEXT_MUTED);
                } else {
                    c.setForeground(TEXT_DARK);
                }
                setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
                return c;
            }
        });
    }
}
