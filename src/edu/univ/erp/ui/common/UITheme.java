package edu.univ.erp.ui.common;

import com.formdev.flatlaf.FlatDarkLaf;

import javax.swing.*;
import java.awt.*;

/**
 * Centralized theme manager for the application.
 * Fixed to Aurora Dark palette for consistency across the app.
 */
public final class UITheme {

    public static final class Palette {
        public final Color bgStart;
        public final Color bgEnd;
        public final Color cardBg;
        public final Color cardBorder;
        public final Color textPrimary;
        public final Color textMuted;
        public final Color accent;
        public final Color accentSoft;
        public final Color chipBg;
        public final Color chipText;
        public final Color tableHeader;
        public final Color tableStripe;
        public final Color ghostBorder;

        public Palette(Color bgStart, Color bgEnd, Color cardBg, Color cardBorder,
                       Color textPrimary, Color textMuted, Color accent, Color accentSoft,
                       Color chipBg, Color chipText, Color tableHeader, Color tableStripe,
                       Color ghostBorder) {
            this.bgStart = bgStart;
            this.bgEnd = bgEnd;
            this.cardBg = cardBg;
            this.cardBorder = cardBorder;
            this.textPrimary = textPrimary;
            this.textMuted = textMuted;
            this.accent = accent;
            this.accentSoft = accentSoft;
            this.chipBg = chipBg;
            this.chipText = chipText;
            this.tableHeader = tableHeader;
            this.tableStripe = tableStripe;
            this.ghostBorder = ghostBorder;
        }
    }

    private static boolean lafApplied = false;

    private static final Palette AURORA_DARK = new Palette(
            new Color(20, 30, 48),
            new Color(30, 44, 61),
            new Color(255, 255, 255, 32),
            new Color(255, 255, 255, 36),
            new Color(234, 244, 255),
            new Color(200, 214, 230),
            new Color(33, 212, 253),
            new Color(76, 198, 243),
            new Color(33, 212, 253, 28),
            new Color(139, 229, 255),
            new Color(255, 255, 255, 22),
            new Color(255, 255, 255, 10),
            new Color(255, 255, 255, 60)
    );

    private UITheme() {}

    public static Palette palette() {
        return AURORA_DARK;
    }

    public static void initIfNeeded() {
        if (!lafApplied) {
            FlatDarkLaf.setup();
            UIManager.put("Component.arc", 15);
            UIManager.put("Button.arc", 20);
            UIManager.put("TextField.arc", 10);
            lafApplied = true;
        }
    }
}
