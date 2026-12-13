package com.skillswap.ui.components;

import javax.swing.*;
import java.awt.*;

/**
 * Pill-shaped badge component for skills, statuses, and tags.
 */
public class Badge extends JLabel {

    public enum Type {
        PRIMARY, SUCCESS, WARNING, INFO, DANGER, MUTED
    }

    private Type type;
    private int cornerRadius = 12;

    public Badge(String text, Type type) {
        super(text);
        this.type = type;
        init();
    }

    private void init() {
        setFont(UITheme.FONT_SMALL_BOLD);
        setHorizontalAlignment(SwingConstants.CENTER);
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        applyColors();
    }

    public void setType(Type type) {
        this.type = type;
        applyColors();
        repaint();
    }

    private void applyColors() {
        switch (type) {
            case SUCCESS:
                setForeground(UITheme.SUCCESS_TEXT);
                break;
            case WARNING:
                setForeground(UITheme.WARNING_TEXT);
                break;
            case INFO:
                setForeground(UITheme.INFO_TEXT);
                break;
            case DANGER:
                setForeground(UITheme.DANGER_TEXT);
                break;
            case MUTED:
                setForeground(UITheme.TEXT_MEDIUM);
                break;
            case PRIMARY:
            default:
                setForeground(UITheme.PRIMARY);
                break;
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        UITheme.enableAntiAliasing(g2);

        int width = getWidth();
        int height = getHeight();

        Color bgColor;
        Color borderColor = null;

        switch (type) {
            case SUCCESS:
                bgColor = UITheme.SUCCESS_LIGHT;
                borderColor = new Color(167, 243, 208);
                break;
            case WARNING:
                bgColor = UITheme.WARNING_LIGHT;
                borderColor = new Color(253, 230, 138);
                break;
            case INFO:
                bgColor = UITheme.INFO_LIGHT;
                borderColor = new Color(186, 230, 253);
                break;
            case DANGER:
                bgColor = UITheme.DANGER_LIGHT;
                borderColor = new Color(254, 202, 202);
                break;
            case MUTED:
                bgColor = UITheme.BG_SUBTLE;
                borderColor = UITheme.BORDER;
                break;
            case PRIMARY:
            default:
                bgColor = UITheme.PRIMARY_LIGHT;
                borderColor = UITheme.PRIMARY_MUTED;
                break;
        }

        g2.setColor(bgColor);
        g2.fillRoundRect(0, 0, width, height, cornerRadius, cornerRadius);

        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(1.0f));
            g2.drawRoundRect(0, 0, width - 1, height - 1, cornerRadius, cornerRadius);
        }

        g2.dispose();
        super.paintComponent(g);
    }
}
