package smartwatering;

import java.awt.Color;

public class ThemeManager {

    public enum Theme {
        LIGHT,
        DARK
    }

    private static Theme currentTheme = Theme.LIGHT;

    public static void setTheme(Theme theme) {
        currentTheme = theme;
    }

    public static Theme getCurrentTheme() {
        return currentTheme;
    }

    // --- Color Definitions ---

    public static Color getBackgroundColor() {
        return currentTheme == Theme.DARK ? new Color(30, 30, 40) : new Color(240, 240, 250);
    }

    public static Color getPanelColor() {
        return currentTheme == Theme.DARK ? new Color(50, 50, 60) : Color.WHITE;
    }

    public static Color getTextColor() {
        return currentTheme == Theme.DARK ? new Color(200, 200, 200) : Color.BLACK;
    }

    public static Color getTitleColor() {
        return currentTheme == Theme.DARK ? new Color(173, 216, 230) : new Color(0, 102, 204);
    }
}