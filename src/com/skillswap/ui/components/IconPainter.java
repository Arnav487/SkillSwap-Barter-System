package com.skillswap.ui.components;

import java.awt.*;

/**
 * High-definition vector icon drawer for cross-platform rendering without relying on OS fonts.
 */
public class IconPainter {

    /**
     * Draws a crisp two-way exchange arrow icon (⇄)
     */
    public static void drawSwapArrows(Graphics2D g2, int x, int y, int size, Color color) {
        g2.setColor(color);
        g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        int midY = y + size / 2;
        int topY = midY - size / 4;
        int bottomY = midY + size / 4;

        // Top arrow pointing right
        g2.drawLine(x + 2, topY, x + size - 2, topY);
        g2.drawLine(x + size - 6, topY - 3, x + size - 2, topY);
        g2.drawLine(x + size - 6, topY + 3, x + size - 2, topY);

        // Bottom arrow pointing left
        g2.drawLine(x + size - 2, bottomY, x + 2, bottomY);
        g2.drawLine(x + 6, bottomY - 3, x + 2, bottomY);
        g2.drawLine(x + 6, bottomY + 3, x + 2, bottomY);
    }

    /**
     * Draws a clean checkmark (✓)
     */
    public static void drawCheckmark(Graphics2D g2, int x, int y, int size, Color color) {
        g2.setColor(color);
        g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        g2.drawLine(x, y + size / 2, x + size / 3, y + size);
        g2.drawLine(x + size / 3, y + size, x + size, y);
    }
}
