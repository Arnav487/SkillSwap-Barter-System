package com.skillswap.ui.components;

import javax.swing.*;
import java.awt.*;

/**
 * Circular user avatar component displaying user initials with deterministic color styling.
 */
public class AvatarComponent extends JComponent {

    private String name = "";
    private int size = 44;

    private static final Color[] AVATAR_PALETTE = {
            new Color(99, 102, 241),  // Indigo
            new Color(16, 185, 129),  // Emerald
            new Color(236, 72, 153),  // Pink
            new Color(14, 165, 233),  // Sky
            new Color(245, 158, 11),  // Amber
            new Color(139, 92, 246),  // Violet
            new Color(20, 184, 166),  // Teal
            new Color(249, 115, 22)   // Orange
    };

    public AvatarComponent(String name, int size) {
        this.name = name != null ? name : "";
        this.size = size;
        setPreferredSize(new Dimension(size, size));
        setMinimumSize(new Dimension(size, size));
        setMaximumSize(new Dimension(size, size));
    }

    public void setName(String name) {
        this.name = name != null ? name : "";
        repaint();
    }

    private String getInitials() {
        if (name.isEmpty()) return "?";
        String[] parts = name.trim().split("\\s+");
        if (parts.length == 1) {
            return parts[0].substring(0, Math.min(2, parts[0].length())).toUpperCase();
        } else {
            return ("" + parts[0].charAt(0) + parts[parts.length - 1].charAt(0)).toUpperCase();
        }
    }

    private Color getAvatarColor() {
        if (name.isEmpty()) return AVATAR_PALETTE[0];
        int hash = Math.abs(name.hashCode());
        return AVATAR_PALETTE[hash % AVATAR_PALETTE.length];
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        UITheme.enableAntiAliasing(g2);

        int d = Math.min(getWidth(), getHeight());
        int x = (getWidth() - d) / 2;
        int y = (getHeight() - d) / 2;

        // Draw circle background
        g2.setColor(getAvatarColor());
        g2.fillOval(x, y, d, d);

        // Draw initials
        String initials = getInitials();
        g2.setColor(Color.WHITE);
        g2.setFont(new Font(UITheme.FONT_BODY.getFamily(), Font.BOLD, (int) (d * 0.42)));

        FontMetrics fm = g2.getFontMetrics();
        Rectangle bounds = fm.getStringBounds(initials, g2).getBounds();
        int textX = x + (d - bounds.width) / 2;
        int textY = y + (d - bounds.height) / 2 + fm.getAscent();

        g2.drawString(initials, textX, textY);

        g2.dispose();
    }
}
