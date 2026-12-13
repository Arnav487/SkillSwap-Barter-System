package com.skillswap.ui.components;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Modern styled JButton with rounded corners, hover transitions, and flat design styles.
 */
public class ModernButton extends JButton {

    public enum Style {
        PRIMARY, SECONDARY, DANGER, SUCCESS, OUTLINE
    }

    private Style style = Style.PRIMARY;
    private int cornerRadius = 10;
    private boolean isHovered = false;
    private boolean isPressed = false;

    public ModernButton(String text) {
        this(text, Style.PRIMARY);
    }

    public ModernButton(String text, Style style) {
        super(text);
        this.style = style;
        init();
    }

    private void init() {
        setFont(UITheme.FONT_BODY_BOLD);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
        setMargin(new Insets(10, 20, 10, 20));

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                isHovered = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                isHovered = false;
                repaint();
            }

            @Override
            public void mousePressed(MouseEvent e) {
                isPressed = true;
                repaint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                isPressed = false;
                repaint();
            }
        });
    }

    public void setStyle(Style style) {
        this.style = style;
        repaint();
    }

    public void setCornerRadius(int radius) {
        this.cornerRadius = radius;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        UITheme.enableAntiAliasing(g2);

        int width = getWidth();
        int height = getHeight();

        Color bgColor;
        Color fgColor;
        Color borderColor = null;

        switch (style) {
            case PRIMARY:
                bgColor = isPressed ? UITheme.PRIMARY_HOVER.darker() : (isHovered ? UITheme.PRIMARY_HOVER : UITheme.PRIMARY);
                fgColor = Color.WHITE;
                break;
            case SECONDARY:
                bgColor = isPressed ? UITheme.BG_SUBTLE.darker() : (isHovered ? UITheme.BG_SUBTLE : Color.WHITE);
                fgColor = UITheme.TEXT_DARK;
                borderColor = UITheme.BORDER;
                break;
            case DANGER:
                bgColor = isPressed ? UITheme.DANGER_HOVER.darker() : (isHovered ? UITheme.DANGER_HOVER : UITheme.DANGER);
                fgColor = Color.WHITE;
                break;
            case SUCCESS:
                bgColor = isPressed ? UITheme.SUCCESS.darker() : (isHovered ? new Color(5, 150, 105) : UITheme.SUCCESS);
                fgColor = Color.WHITE;
                break;
            case OUTLINE:
                bgColor = isHovered ? UITheme.PRIMARY_LIGHT : new Color(255, 255, 255, 0);
                fgColor = UITheme.PRIMARY;
                borderColor = UITheme.PRIMARY;
                break;
            default:
                bgColor = UITheme.PRIMARY;
                fgColor = Color.WHITE;
        }

        // Draw background
        g2.setColor(bgColor);
        g2.fillRoundRect(0, 0, width, height, cornerRadius, cornerRadius);

        // Draw border if needed
        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(0, 0, width - 1, height - 1, cornerRadius, cornerRadius);
        }

        // Draw text
        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        Rectangle stringBounds = fm.getStringBounds(this.getText(), g2).getBounds();
        int textX = (width - stringBounds.width) / 2;
        int textY = (height - stringBounds.height) / 2 + fm.getAscent();

        g2.setColor(fgColor);
        g2.drawString(getText(), textX, textY);

        g2.dispose();
    }
}
