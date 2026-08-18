package Classes;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.fonts.roboto.FlatRobotoFont;
import com.formdev.flatlaf.themes.FlatMacLightLaf;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.table.JTableHeader;

/**
 * Single source of truth for the application's look and feel.
 *
 * Every screen used to duplicate its own copy of the FlatLaf setup code,
 * which is how the app ended up with screens that drifted out of sync
 * (e.g. the dashboard tiles using a different gradient than the top bar).
 * Now every screen calls {@link #apply()} once at startup instead, so
 * changing the palette here updates the whole application consistently.
 */
public final class AppTheme {

    // ---- Brand palette --------------------------------------------------
    // One consistent teal/cyan gradient family is used everywhere
    // (Background panels, the top Bar, buttons, charts, etc.) instead of
    // the old mix of a blue-teal gradient on some panels and a green
    // gradient on others.
    public static final Color GRADIENT_START = new Color(0x0F2027);
    public static final Color GRADIENT_MID   = new Color(0x203A43);
    public static final Color GRADIENT_END   = new Color(0x2C5364);

    public static final Color ACCENT        = new Color(0x2BC0E4); // cyan – primary accent / charts
    public static final Color ACCENT_WARM   = new Color(0xF4A950); // amber – secondary chart series
    public static final Color SUCCESS       = new Color(0x3DDC97); // green – wins / completed
    public static final Color DANGER        = new Color(0xE8555F); // red   – losses / overdue

    public static final Color CARD_BG       = new Color(0x16222A);
    public static final Color CARD_BG_LIGHT = new Color(0x1F2F38);
    public static final Color TEXT_LIGHT    = Color.WHITE;
    public static final Color TEXT_MUTED    = new Color(0xB7C4CC);

    public static final Font FONT_TITLE = new Font(FlatRobotoFont.FAMILY, Font.BOLD, 26);
    public static final Font FONT_HEADING = new Font(FlatRobotoFont.FAMILY, Font.BOLD, 16);
    public static final Font FONT_BODY = new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 13);

    private AppTheme() {
    }

    /** Call once, first thing, in every screen's main()/constructor. */
    public static void apply() {
        FlatRobotoFont.install();
        FlatLaf.registerCustomDefaultsSource("themes");

        UIManager.put("defaultFont", new Font(FlatRobotoFont.FAMILY, Font.PLAIN, 13));
        UIManager.put("Button.arc", 999);
        UIManager.put("TextComponent.arc", 999);
        UIManager.put("Label.foreground", TEXT_LIGHT);

        UIManager.put("ScrollBar.track", CARD_BG);
        UIManager.put("ScrollBar.thumb", new Color(60, 60, 60));
        UIManager.put("ScrollBar.width", 5);
        UIManager.put("ScrollBar.thumbArc", 12);

        UIManager.put("OptionPane.messageForeground", Color.BLACK);

        // Uniform table styling so every list screen (Departments, Members,
        // Players, Teams, Tournaments, Schedules, Results) looks the same.
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.showVerticalLines", false);
        UIManager.put("Table.gridColor", new Color(0xE3E8EB));
        UIManager.put("Table.rowHeight", 28);
        UIManager.put("Table.selectionBackground", ACCENT);
        UIManager.put("Table.selectionForeground", Color.WHITE);
        UIManager.put("Table.background", Color.WHITE);
        UIManager.put("Table.foreground", new Color(0x1F2933));
        UIManager.put("TableHeader.background", GRADIENT_MID);
        UIManager.put("TableHeader.foreground", Color.WHITE);
        UIManager.put("TableHeader.height", 32);
        UIManager.put("TableHeader.font", new Font(FlatRobotoFont.FAMILY, Font.BOLD, 12));

        FlatMacLightLaf.setup();
    }

    /**
     * Applies the shared table look to a JTable instance. Safe to call even
     * though most of the styling already comes from UIManager defaults set
     * in {@link #apply()} - this only fills in the couple of properties
     * that Swing does not source from UIManager automatically.
     */
    public static void styleTable(JTable table) {
        table.setRowHeight(28);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(0xE3E8EB));
        table.setSelectionBackground(ACCENT);
        table.setSelectionForeground(Color.WHITE);
        table.setIntercellSpacing(new java.awt.Dimension(0, 1));
        JTableHeader header = table.getTableHeader();
        if (header != null) {
            header.setBackground(GRADIENT_MID);
            header.setForeground(Color.WHITE);
            header.setFont(new Font(FlatRobotoFont.FAMILY, Font.BOLD, 12));
            header.setOpaque(true);
        }
    }

    /** Paints the shared diagonal brand gradient used by Background/Bar panels. */
    public static void paintBrandGradient(java.awt.Graphics2D g2, Component c, int arc) {
        java.awt.GradientPaint gd = new java.awt.GradientPaint(0, 0, GRADIENT_START, 0, c.getHeight(), GRADIENT_END);
        g2.setPaint(gd);
        g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), arc, arc);
    }
}
