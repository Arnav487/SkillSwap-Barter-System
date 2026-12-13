package com.skillswap.ui.components;

import java.awt.*;

/**
 * Design system tokens and styling helpers for SkillSwap.
 */
public class UITheme {

    // Brand Colors
    public static final Color PRIMARY = new Color(79, 70, 229);       // #4F46E5 - Indigo 600
    public static final Color PRIMARY_HOVER = new Color(67, 56, 202); // #4338CA - Indigo 700
    public static final Color PRIMARY_LIGHT = new Color(238, 242, 255); // #EEF2FF - Indigo 50
    public static final Color PRIMARY_MUTED = new Color(199, 210, 254); // #C7D2FE - Indigo 200

    // Accent Colors
    public static final Color SUCCESS = new Color(16, 185, 129);      // #10B981 - Emerald 500
    public static final Color SUCCESS_LIGHT = new Color(236, 253, 245); // #ECFDF5 - Emerald 50
    public static final Color SUCCESS_TEXT = new Color(6, 95, 70);    // #065F46 - Emerald 800

    public static final Color WARNING = new Color(245, 158, 11);      // #F59E0B - Amber 500
    public static final Color WARNING_LIGHT = new Color(254, 243, 199); // #FEF3C7 - Amber 100
    public static final Color WARNING_TEXT = new Color(146, 64, 14);  // #92400E - Amber 800

    public static final Color DANGER = new Color(239, 68, 68);        // #EF4444 - Rose 500
    public static final Color DANGER_HOVER = new Color(220, 38, 38);  // #DC2626 - Rose 600
    public static final Color DANGER_LIGHT = new Color(254, 242, 242); // #FEF2F2 - Rose 50
    public static final Color DANGER_TEXT = new Color(153, 27, 27);   // #991B1B - Rose 800

    public static final Color INFO = new Color(14, 165, 233);         // #0EA5E9 - Sky 500
    public static final Color INFO_LIGHT = new Color(240, 249, 255);  // #F0F9FF - Sky 50
    public static final Color INFO_TEXT = new Color(3, 105, 161);     // #0369A1 - Sky 700

    // Neutral Colors
    public static final Color BG_MAIN = new Color(248, 250, 252);     // #F8FAFC - Slate 50
    public static final Color BG_SUBTLE = new Color(241, 245, 249);   // #F1F5F9 - Slate 100
    public static final Color CARD_BG = Color.WHITE;
    public static final Color TEXT_DARK = new Color(15, 23, 42);      // #0F172A - Slate 900
    public static final Color TEXT_MEDIUM = new Color(71, 85, 105);   // #475569 - Slate 600
    public static final Color TEXT_MUTED = new Color(148, 163, 184);  // #94A3B8 - Slate 400
    public static final Color BORDER = new Color(226, 232, 240);      // #E2E8F0 - Slate 200
    public static final Color BORDER_FOCUS = new Color(99, 102, 241); // #6366F1 - Indigo 500

    // Typography
    private static final String FONT_FAMILY = getSystemFontFamily();

    public static final Font FONT_HERO = new Font(FONT_FAMILY, Font.BOLD, 26);
    public static final Font FONT_TITLE = new Font(FONT_FAMILY, Font.BOLD, 20);
    public static final Font FONT_SUBTITLE = new Font(FONT_FAMILY, Font.BOLD, 15);
    public static final Font FONT_BODY = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_BODY_BOLD = new Font(FONT_FAMILY, Font.BOLD, 13);
    public static final Font FONT_SMALL = new Font(FONT_FAMILY, Font.PLAIN, 12);
    public static final Font FONT_SMALL_BOLD = new Font(FONT_FAMILY, Font.BOLD, 11);

    private static String getSystemFontFamily() {
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        String[] fontNames = ge.getAvailableFontFamilyNames();
        for (String f : fontNames) {
            if ("Segoe UI".equalsIgnoreCase(f)) return "Segoe UI";
        }
        for (String f : fontNames) {
            if ("Inter".equalsIgnoreCase(f) || "SF Pro Text".equalsIgnoreCase(f) || "Helvetica Neue".equalsIgnoreCase(f)) {
                return f;
            }
        }
        return "SansSerif";
    }

    /**
     * Enables anti-aliasing on a Graphics2D context for high quality rendering.
     */
    public static void enableAntiAliasing(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
    }
}
