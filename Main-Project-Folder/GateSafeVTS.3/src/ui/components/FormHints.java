package ui.components;

import javax.swing.*;
import javax.swing.text.JTextComponent;
import java.awt.*;
import ui.UITheme;

/** Input examples that appear only while a field is empty. */
public final class FormHints {
    private FormHints() { }

    public static JTextField text(String hint) {
        return new HintTextField(hint);
    }

    public static JPasswordField password(String hint) {
        return new HintPasswordField(hint);
    }

    private static void paintHint(JTextComponent field, String hint, Graphics graphics) {
        if (hint == null || hint.isEmpty() || !field.isEnabled() || field.hasFocus()) return;
        Graphics2D g2 = (Graphics2D) graphics.create();
        Insets insets = field.getInsets();
        g2.setFont(field.getFont());
        g2.setColor(UITheme.TEXT_MUTED);
        FontMetrics metrics = g2.getFontMetrics();
        int baseline = insets.top + (field.getHeight() - insets.top - insets.bottom - metrics.getHeight()) / 2
                + metrics.getAscent();
        g2.drawString(hint, insets.left + 6, baseline);
        g2.dispose();
    }

    private static final class HintTextField extends JTextField {
        private final String hint;

        private HintTextField(String hint) {
            this.hint = hint;
            setToolTipText(hint);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (getDocument().getLength() == 0) paintHint(this, hint, graphics);
        }
    }

    private static final class HintPasswordField extends JPasswordField {
        private final String hint;

        private HintPasswordField(String hint) {
            this.hint = hint;
            setToolTipText(hint);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (getDocument().getLength() == 0) paintHint(this, hint, graphics);
        }
    }
}
