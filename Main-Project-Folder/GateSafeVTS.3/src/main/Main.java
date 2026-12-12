package main;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.Dimension;
import ui.LoginScreen;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("GateSafe - Intelligent Vehicle Tracking System");

            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            frame.setSize(1100, 700);

            frame.setMinimumSize(new Dimension(950, 620));

            frame.setLocationRelativeTo(null);

            LoginScreen login = new LoginScreen(frame);
            frame.setContentPane(login.getView());

            frame.setVisible(true);
        });
    }
}
