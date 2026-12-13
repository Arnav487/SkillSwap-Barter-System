package com.skillswap.ui.components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;

/**
 * Modern styled JPasswordField with rounded corners, focus highlights, and placeholder text.
 */
public class ModernPasswordField extends JPasswordField {

    private String placeholder = "";
    private int cornerRadius = 10;
    private boolean isFocused = false;
    private char defaultEchoChar = '•';

    public ModernPasswordField() {
        this("", "");
    }

    public ModernPasswordField(String placeholder) {
        this("", placeholder);
    }

    public ModernPasswordField(String text, String placeholder) {
        super(text);
        this.placeholder = placeholder;
        this.defaultEchoChar = getEchoChar();
        if (this.defaultEchoChar == 0) {
            this.defaultEchoChar = '•';
            setEchoChar('•');
        }
        init();
    }

    private void init() {
        setFont(UITheme.FONT_BODY);
        setForeground(UITheme.TEXT_DARK);
        setCaretColor(UITheme.PRIMARY);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                isFocused = true;
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                isFocused = false;
                repaint();
            }
        });
    }

    public void setPlaceholder(String placeholder) {
        this.placeholder = placeholder;
        repaint();
    }

    public void toggleShowPassword(boolean show) {
        setEchoChar(show ? (char) 0 : defaultEchoChar);
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        UITheme.enableAntiAliasing(g2);

        int width = getWidth();
        int height = getHeight();

        // Background
        g2.setColor(Color.WHITE);
        g2.fillRoundRect(0, 0, width, height, cornerRadius, cornerRadius);

        // Password dots & Caret
        super.paintComponent(g);

        // Placeholder
        if (getPassword().length == 0 && placeholder != null && !placeholder.isEmpty()) {
            g2.setColor(UITheme.TEXT_MUTED);
            g2.setFont(getFont());
            FontMetrics fm = g2.getFontMetrics();
            int paddingLeft = getInsets().left;
            int textY = (height - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(placeholder, paddingLeft, textY);
        }

        // Border
        if (isFocused) {
            g2.setColor(UITheme.BORDER_FOCUS);
            g2.setStroke(new BasicStroke(1.8f));
        } else {
            g2.setColor(UITheme.BORDER);
            g2.setStroke(new BasicStroke(1.2f));
        }
        g2.drawRoundRect(1, 1, width - 2, height - 2, cornerRadius, cornerRadius);

        g2.dispose();
    }
}
