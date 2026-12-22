import java.awt.Color;

/**
 * The look of the window for each kind of weather: two background colors that
 * fade into each other. WeatherIcon also uses this to decide what to draw.
 *
 * To change the colors of the app, this is the only file you need to edit.
 */
public enum SkyTheme {
    CLEAR (new Color(0x0F5C9C), new Color(0x2A78B5)),
    PARTLY_CLOUDY(new Color(0x2B5F8C), new Color(0x4C7EA8)),
    CLOUDY(new Color(0x3F5468), new Color(0x5F758A)),
    FOG   (new Color(0x4A5259), new Color(0x69737B)),
    RAIN  (new Color(0x22384F), new Color(0x3F6382)),
    SNOW  (new Color(0x3B5B7E), new Color(0x5A7A9C)),
    STORM (new Color(0x231F3A), new Color(0x4B4570));

    private final Color top;
    private final Color bottom;

    SkyTheme(Color top, Color bottom) {
        this.top = top;
        this.bottom = bottom;
    }

    public Color getTop() { return top; }
    public Color getBottom() { return bottom; }

    /** Picks the theme that matches an Open-Meteo weather code. */
    public static SkyTheme forCode(int code) {
        if (code >= 95) return STORM;
        if (RainAlert.isRain(code)) return RAIN;
        if ((code >= 71 && code <= 77) || code == 85 || code == 86) return SNOW;
        if (code == 45 || code == 48) return FOG;
        if (code == 0 || code == 1) return CLEAR;
        if (code == 2) return PARTLY_CLOUDY;
        return CLOUDY; // overcast (3), and a safe choice for codes we don't know
    }
}
