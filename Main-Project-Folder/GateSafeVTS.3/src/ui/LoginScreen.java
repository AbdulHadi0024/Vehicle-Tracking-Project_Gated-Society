package ui;

import javax.swing.*;
import java.awt.*;
import services.AuthService;
import ui.components.BrandLogo;

public class LoginScreen {
    private JFrame frame;
    private AuthService authService;

    public LoginScreen(JFrame frame) {
        this.frame = frame;
        this.authService = new AuthService();
    }

    public JPanel getView() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_LIGHT);
        JPanel brandPanel = new JPanel(new GridBagLayout());
        brandPanel.setBackground(UITheme.NAVY_DARK);
        brandPanel.setPreferredSize(new Dimension(350, 0));
        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        Icon logo = BrandLogo.fullIcon(176);
        if (logo != null) {
            JLabel lblLogo = new JLabel(logo);
            lblLogo.setAlignmentX(Component.CENTER_ALIGNMENT);
            brandText.add(lblLogo);
            brandText.add(Box.createVerticalStrut(16));
        }
        JLabel lblTitle = new JLabel("Welcome to GateSafe");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 32));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel lblSub = new JLabel("Vehicle Tracking System  •  Secure society access");
        lblSub.setFont(UITheme.FONT_BODY);
        lblSub.setForeground(Color.WHITE);
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);
        brandText.add(lblTitle);
        brandText.add(Box.createVerticalStrut(12));
        brandText.add(lblSub);
        brandPanel.add(brandText);
        root.add(brandPanel, BorderLayout.WEST);

        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(UITheme.BG_LIGHT);
        JPanel card = UITheme.createCardPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UITheme.BORDER_GRAY),
                BorderFactory.createEmptyBorder(42, 56, 38, 56)));
        GridBagConstraints cardConstraints = new GridBagConstraints();
        cardConstraints.gridx = 0;
        cardConstraints.gridy = 0;
        cardConstraints.weightx = 1;
        cardConstraints.weighty = 1;
        cardConstraints.fill = GridBagConstraints.BOTH;
        cardConstraints.insets = new Insets(32, 44, 32, 44);
        rightPanel.add(card, cardConstraints);
        root.add(rightPanel, BorderLayout.CENTER);


        JRadioButton rbAdmin = new JRadioButton("Admin", true);
        JRadioButton rbGuard = new JRadioButton("Guard");
        JRadioButton rbResident = new JRadioButton("Resident");
        for (JRadioButton role : new JRadioButton[]{rbAdmin, rbGuard, rbResident}) {
            role.setBackground(Color.WHITE);
            role.setFont(UITheme.FONT_BODY);
        }
        ButtonGroup group = new ButtonGroup();
        group.add(rbAdmin); group.add(rbGuard); group.add(rbResident);
        JPanel rolePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 22, 8));
        rolePanel.setBackground(Color.WHITE);
        rolePanel.add(rbAdmin); rolePanel.add(rbGuard); rolePanel.add(rbResident);

        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(UITheme.FONT_BOLD);
        lblUser.setAlignmentX(Component.LEFT_ALIGNMENT);
        JTextField txtUsername = new JTextField();
        UITheme.styleTextField(txtUsername);
        txtUsername.setPreferredSize(new Dimension(500, 48));
        txtUsername.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));

        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(UITheme.FONT_BOLD);
        lblPass.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPasswordField txtPassword = new JPasswordField();
        UITheme.styleTextField(txtPassword);
        txtPassword.setPreferredSize(new Dimension(500, 48));
        txtPassword.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        char defaultEcho = txtPassword.getEchoChar();

        JCheckBox chkShow = new JCheckBox("Show Password");
        chkShow.setBackground(Color.WHITE);
        chkShow.setAlignmentX(Component.LEFT_ALIGNMENT);
        chkShow.addActionListener(e -> txtPassword.setEchoChar(chkShow.isSelected() ? (char) 0 : defaultEcho));

        JLabel lblError = new JLabel(" ");
        lblError.setFont(UITheme.FONT_BODY);
        lblError.setForeground(UITheme.RED_DANGER);
        lblError.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton btnLogin = UITheme.createStyledButton("Sign in securely", UITheme.BLUE_PRIMARY, UITheme.BLUE_HOVER);
        btnLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

        Runnable doLogin = () -> {
            String role = rbAdmin.isSelected() ? "ADMIN" : (rbGuard.isSelected() ? "GUARD" : "RESIDENT");
            String user = txtUsername.getText().trim();
            String pass = new String(txtPassword.getPassword()).trim();
            if (user.isEmpty() || pass.isEmpty()) {
                lblError.setText("Please enter username and password.");
                return;
            }
            if (authService.login(user, pass, role)) {
                if (role.equals("ADMIN")) {
                    frame.setContentPane(new AdminDashboard(frame, authService).getView());
                    frame.revalidate(); frame.repaint();
                } else if (role.equals("GUARD")) {
                    frame.setVisible(false);
                    SwingDashboard guardConsole = new SwingDashboard(authService, () -> {
                        frame.setContentPane(new LoginScreen(frame).getView());
                        frame.setVisible(true);
                        frame.revalidate();
                        frame.repaint();
                    });
                    guardConsole.setVisible(true);
                } else {
                    frame.setContentPane(new ResidentPortal(frame, authService).getView());
                    frame.revalidate(); frame.repaint();
                }
            } else {
                lblError.setText("Invalid credentials for " + role);
                txtPassword.setText("");
            }
        };
        btnLogin.addActionListener(e -> doLogin.run());
        txtPassword.addActionListener(e -> doLogin.run());

        JLabel sectionTitle = new JLabel("Sign in to your account");
        sectionTitle.setFont(UITheme.FONT_TITLE);
        sectionTitle.setForeground(UITheme.NAVY_DARK);
        sectionTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(sectionTitle);
        card.add(Box.createVerticalStrut(22));
        rolePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(rolePanel);
        card.add(Box.createVerticalStrut(24));
        card.add(lblUser);
        card.add(Box.createVerticalStrut(7));
        card.add(txtUsername);
        card.add(Box.createVerticalStrut(18));
        card.add(lblPass);
        card.add(Box.createVerticalStrut(7));
        card.add(txtPassword);
        card.add(chkShow);
        card.add(Box.createVerticalStrut(18));
        card.add(lblError);
        card.add(Box.createVerticalStrut(8));
        card.add(btnLogin);
        card.add(Box.createVerticalStrut(18));

        JPanel linksPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        linksPanel.setBackground(Color.WHITE);
        linksPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton btnCreateAccount = createLinkButton("Create Account");
        JButton btnForgotPassword = createLinkButton("Forgot Password?");
        btnCreateAccount.addActionListener(e -> showCreateAccountDialog());
        btnForgotPassword.addActionListener(e -> showForgotPasswordDialog());
        linksPanel.add(btnCreateAccount); linksPanel.add(btnForgotPassword);
        card.add(linksPanel);
        if (authService.needsInitialAdminSetup()) {
            JButton setupAdmin = createLinkButton("First-time administrator setup");
            setupAdmin.setAlignmentX(Component.LEFT_ALIGNMENT);
            setupAdmin.addActionListener(e -> showInitialAdminSetup());
            card.add(setupAdmin);
        }
        card.add(Box.createVerticalStrut(10));
        JLabel lblHint = new JLabel("Choose your account type, then enter your sign-in details.");
        lblHint.setFont(UITheme.FONT_BODY);
        lblHint.setForeground(UITheme.TEXT_MUTED);
        lblHint.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(lblHint);
        return root;
    }

    private JButton createLinkButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(UITheme.FONT_BODY);
        btn.setForeground(UITheme.BLUE_PRIMARY);
        btn.setBackground(Color.WHITE);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void showInitialAdminSetup() {
        JTextField name = new JTextField();
        JTextField username = new JTextField();
        JPasswordField password = new JPasswordField();
        UITheme.styleTextField(name);
        UITheme.styleTextField(username);
        UITheme.styleTextField(password);
        JPanel form = new JPanel(new GridLayout(0, 1, 8, 8));
        form.add(new JLabel("Administrator name")); form.add(name);
        form.add(new JLabel("Choose a username")); form.add(username);
        form.add(new JLabel("Choose a password")); form.add(password);
        int result = JOptionPane.showConfirmDialog(frame, form, "Initial administrator setup",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;
        if (authService.createInitialAdmin(name.getText(), username.getText(), new String(password.getPassword()))) {
            JOptionPane.showMessageDialog(frame, "Administrator account created. Sign in with the username and password you chose.",
                    "Setup complete", JOptionPane.INFORMATION_MESSAGE);
            frame.setContentPane(getView());
            frame.revalidate();
            frame.repaint();
        } else {
            JOptionPane.showMessageDialog(frame, "Enter all fields. Commas are not allowed in CSV account fields.",
                    "Could not create account", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void showCreateAccountDialog() {
        JDialog dialog = new JDialog(frame, "Create Account", true);
        dialog.setSize(420, 430);
        dialog.setLocationRelativeTo(frame);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JLabel header = new JLabel("Register New Account");
        header.setFont(UITheme.FONT_SUBTITLE);
        header.setForeground(UITheme.NAVY_DARK);
        panel.add(header, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 4, 5, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JComboBox<String> cmbRole = new JComboBox<>(new String[] { "Resident", "Guard" });
        JTextField txtName = new JTextField();
        JTextField txtExtra = new JTextField(); // Unit Number for Resident, Gate ID for Guard
        JTextField txtPhone = new JTextField();
        JTextField txtEmailOrShift = new JTextField(); // Email for Resident, Shift for Guard
        JTextField txtUser = new JTextField();
        JPasswordField txtPass = new JPasswordField();

        UITheme.styleTextField(txtName);
        UITheme.styleTextField(txtExtra);
        UITheme.styleTextField(txtPhone);
        UITheme.styleTextField(txtEmailOrShift);
        UITheme.styleTextField(txtUser);
        UITheme.styleTextField(txtPass);

        JLabel lblExtra = new JLabel("Unit / House No:");
        JLabel lblEmailOrShift = new JLabel("Email:");

        cmbRole.addActionListener(e -> {
            boolean isGuard = "Guard".equals(cmbRole.getSelectedItem());
            lblExtra.setText(isGuard ? "Assigned Gate ID:" : "Unit / House No:");
            lblEmailOrShift.setText(isGuard ? "Shift (Day/Night):" : "Email:");
        });

        Object[][] rows = {
                { "Account Type:", cmbRole },
                { "Full Name:", txtName },
                { lblExtra, txtExtra },
                { "Phone:", txtPhone },
                { lblEmailOrShift, txtEmailOrShift },
                { "Username:", txtUser },
                { "Password:", txtPass }
        };

        for (int i = 0; i < rows.length; i++) {
            gbc.gridy = i;
            gbc.gridx = 0;
            gbc.weightx = 0.35;
            JComponent label = (rows[i][0] instanceof JLabel) ? (JLabel) rows[i][0] : new JLabel((String) rows[i][0]);
            form.add(label, gbc);

            gbc.gridx = 1;
            gbc.weightx = 0.65;
            form.add((Component) rows[i][1], gbc);
        }

        panel.add(form, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setBackground(Color.WHITE);
        JButton btnCancel = UITheme.createStyledButton("Cancel", UITheme.TEXT_MUTED, UITheme.TEXT_DARK);
        JButton btnRegister = UITheme.createStyledButton("Create Account", UITheme.BLUE_PRIMARY, UITheme.BLUE_HOVER);

        btnCancel.addActionListener(e -> dialog.dispose());
        btnRegister.addActionListener(e -> {
            String role = ((String) cmbRole.getSelectedItem()).toUpperCase();
            String name = txtName.getText().trim();
            String extra = txtExtra.getText().trim();
            String phone = txtPhone.getText().trim();
            String emailOrShift = txtEmailOrShift.getText().trim();
            String username = txtUser.getText().trim();
            String password = new String(txtPass.getPassword()).trim();

            if (name.isEmpty() || extra.isEmpty() || phone.isEmpty() || emailOrShift.isEmpty()
                    || username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please fill in all fields.", "Missing Info",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (name.contains(",") || extra.contains(",") || phone.contains(",")
                    || emailOrShift.contains(",") || username.contains(",") || password.contains(",")) {
                JOptionPane.showMessageDialog(dialog, "Commas (,) are not allowed in fields.", "Invalid Input",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            boolean created = role.equals("GUARD")
                    ? authService.registerGuard(name, username, password, emailOrShift, extra, phone)
                    : authService.registerResident(name, extra, phone, emailOrShift, username, password);

            if (!created) {
                JOptionPane.showMessageDialog(dialog, "Username already exists for " + role + ".", "Duplicate Username",
                        JOptionPane.ERROR_MESSAGE);
                return;
            }

            JOptionPane.showMessageDialog(dialog, role + " account created! You can now sign in.", "Success",
                    JOptionPane.INFORMATION_MESSAGE);
            dialog.dispose();
        });

        btnPanel.add(btnCancel);
        btnPanel.add(btnRegister);
        panel.add(btnPanel, BorderLayout.SOUTH);

        dialog.setContentPane(panel);
        dialog.setVisible(true);
    }

    private void showForgotPasswordDialog() {
        JDialog dialog = new JDialog(frame, "Forgot Password", true);
        dialog.setSize(400, 310);
        dialog.setLocationRelativeTo(frame);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JLabel header = new JLabel("Reset Account Password");
        header.setFont(UITheme.FONT_SUBTITLE);
        header.setForeground(UITheme.NAVY_DARK);
        panel.add(header, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JComboBox<String> cmbRole = new JComboBox<>(new String[] { "Resident", "Guard", "Admin" });
        JTextField txtUser = new JTextField();
        JTextField txtPhone = new JTextField();
        JPasswordField txtNewPass = new JPasswordField();

        UITheme.styleTextField(txtUser);
        UITheme.styleTextField(txtPhone);
        UITheme.styleTextField(txtNewPass);

        Object[][] rows = {
                { "Account Type:", cmbRole },
                { "Username:", txtUser },
                { "Registered Phone:", txtPhone },
                { "New Password:", txtNewPass }
        };

        for (int i = 0; i < rows.length; i++) {
            gbc.gridy = i;
            gbc.gridx = 0;
            gbc.weightx = 0.4;
            form.add(new JLabel((String) rows[i][0]), gbc);

            gbc.gridx = 1;
            gbc.weightx = 0.6;
            form.add((Component) rows[i][1], gbc);
        }

        panel.add(form, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnPanel.setBackground(Color.WHITE);
        JButton btnCancel = UITheme.createStyledButton("Cancel", UITheme.TEXT_MUTED, UITheme.TEXT_DARK);
        JButton btnReset = UITheme.createStyledButton("Reset Password", UITheme.BLUE_PRIMARY, UITheme.BLUE_HOVER);

        btnCancel.addActionListener(e -> dialog.dispose());
        btnReset.addActionListener(e -> {
            String role = ((String) cmbRole.getSelectedItem()).toUpperCase();
            if (role.equals("ADMIN")) {
                JOptionPane.showMessageDialog(dialog,
                        "Administrator password reset is not available from this screen. Please contact the system administrator.",
                        "Administrator Account", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            String user = txtUser.getText().trim();
            String phone = txtPhone.getText().trim();
            String newPass = new String(txtNewPass.getPassword()).trim();

            if (user.isEmpty() || phone.isEmpty() || newPass.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Please enter username, registered phone, and new password.",
                        "Missing Info", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (newPass.contains(",")) {
                JOptionPane.showMessageDialog(dialog, "Commas (,) are not allowed in password.", "Invalid Input",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (authService.resetPassword(role, user, phone, newPass)) {
                JOptionPane.showMessageDialog(dialog, "Password updated! You can now sign in with your new password.",
                        "Success", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
            } else {
                JOptionPane.showMessageDialog(dialog,
                        "No matching " + role + " account found for that username and phone.", "Not Found",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
        btnPanel.add(btnCancel);
        btnPanel.add(btnReset);
        panel.add(btnPanel, BorderLayout.SOUTH);

        dialog.setContentPane(panel);
        dialog.setVisible(true);
    }
}
