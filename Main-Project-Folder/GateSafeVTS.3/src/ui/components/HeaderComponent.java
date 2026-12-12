package ui.components;

import javax.swing.*;
import java.awt.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import services.AuthService;
import models.Admin;
import ui.LoginScreen;
import ui.UITheme;

public class HeaderComponent {
    public static JPanel createHeader(JFrame frame, AuthService authService, String screenTitle) {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER_GRAY), BorderFactory.createEmptyBorder(12, 24, 12, 24)));
        
        //Left side container of screen ( screen title )
        JLabel lblTitle = new JLabel(screenTitle);
        lblTitle.setFont(UITheme.FONT_TITLE);
        lblTitle.setForeground(UITheme.NAVY_DARK);
        JPanel titlePanel = new JPanel(new BorderLayout(10, 0));
        titlePanel.setBackground(Color.WHITE);
        Icon logo = BrandLogo.markIcon(42);
        if (logo != null) titlePanel.add(new JLabel(logo), BorderLayout.WEST);
        titlePanel.add(lblTitle, BorderLayout.CENTER);
        header.add(titlePanel, BorderLayout.WEST);

        //Right side container of screen
        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        rightPanel.setBackground(Color.WHITE);

        // Live CLock Label inside right container
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("hh:mm:ss a");
        JLabel lblClock = new JLabel(LocalTime.now().format(fmt));
        lblClock.setFont(UITheme.FONT_BOLD);
        lblClock.setForeground(UITheme.TEXT_MUTED);
        Timer timer = new Timer(1000, e -> lblClock.setText(LocalTime.now().format(fmt)));
        timer.start();

        //Role Badge Label e.g guard , resident etc
        String roleText = (authService.getCurrentRole() != null) ? authService.getCurrentRole() : "USER";
        JLabel lblRole = new JLabel("Role: "+ roleText);
        lblRole.setOpaque(true);
        lblRole.setBackground(UITheme.ROW_SELECTED);
        lblRole.setForeground(UITheme.BLUE_PRIMARY);
        lblRole.setFont(UITheme.FONT_BOLD);
        lblRole.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        //Log out buttons
        JButton btnLogout = UITheme.createStyledButton("Logout", UITheme.RED_DANGER, UITheme.RED_HOVER);
        btnLogout.addActionListener(e -> {
            int choice = JOptionPane.showConfirmDialog(frame, "Are you sure you want to Logout","Logout Confirmation", JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) {
                timer.stop();
                authService.logout();
                frame.setContentPane(new LoginScreen(frame).getView());
                frame.revalidate();
                frame.repaint();
            }
        });
        rightPanel.add(lblClock);
        rightPanel.add(lblRole);
        if ("ADMIN".equalsIgnoreCase(roleText) && authService.getCurrentUser() instanceof Admin) {
            JButton btnAccount = UITheme.createStyledButton("Account Settings", UITheme.BLUE_PRIMARY, UITheme.BLUE_HOVER);
            btnAccount.addActionListener(e -> showAdminAccountDialog(frame, authService));
            rightPanel.add(btnAccount);
        }
        rightPanel.add(btnLogout);
        header.add(rightPanel, BorderLayout.EAST);
        return header;
    }

    private static void showAdminAccountDialog(JFrame frame, AuthService authService) {
        Admin admin = (Admin) authService.getCurrentUser();
        JTextField username = new JTextField(admin.getusername());
        JPasswordField currentPassword = new JPasswordField();
        JPasswordField newPassword = new JPasswordField();
        JPasswordField confirmPassword = new JPasswordField();
        UITheme.styleTextField(username);
        UITheme.styleTextField(currentPassword);
        UITheme.styleTextField(newPassword);
        UITheme.styleTextField(confirmPassword);

        JPanel form = new JPanel(new GridLayout(0, 1, 6, 5));
        form.add(new JLabel("New username"));
        form.add(username);
        form.add(new JLabel("Current password (required to save)"));
        form.add(currentPassword);
        form.add(new JLabel("New password (leave blank to keep current)"));
        form.add(newPassword);
        form.add(new JLabel("Confirm new password"));
        form.add(confirmPassword);

        int choice = JOptionPane.showConfirmDialog(frame, form, "Admin Account Settings",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (choice != JOptionPane.OK_OPTION) return;

        String nextPassword = new String(newPassword.getPassword());
        if (!nextPassword.equals(new String(confirmPassword.getPassword()))) {
            JOptionPane.showMessageDialog(frame, "The new passwords do not match.",
                    "Account not updated", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (authService.updateCurrentAdminAccount(new String(currentPassword.getPassword()),
                username.getText(), nextPassword)) {
            JOptionPane.showMessageDialog(frame, "Admin account updated. Use the new sign-in details next time.",
                    "Account updated", JOptionPane.INFORMATION_MESSAGE);
        } else {
            JOptionPane.showMessageDialog(frame,
                    "The current password may be incorrect, the username may already be used, or a field may contain an unsupported comma.",
                    "Account not updated", JOptionPane.WARNING_MESSAGE);
        }
    }
}
