import java.util.HashMap;
import java.util.Map;

/**
 * The weather API returns a number code (e.g. 61). This turns it into words (e.g. "Light rain").
 */
public class WeatherCodes {

    private static final Map<Integer, String> DESCRIPTIONS = new HashMap<>();

    static {
        DESCRIPTIONS.put(0, "Clear sky");
        DESCRIPTIONS.put(1, "Mainly clear");
        DESCRIPTIONS.put(2, "Partly cloudy");
        DESCRIPTIONS.put(3, "Overcast");
        DESCRIPTIONS.put(45, "Fog");
        DESCRIPTIONS.put(48, "Fog");
        DESCRIPTIONS.put(51, "Light drizzle");
        DESCRIPTIONS.put(53, "Drizzle");
        DESCRIPTIONS.put(55, "Heavy drizzle");
        DESCRIPTIONS.put(61, "Light rain");
        DESCRIPTIONS.put(63, "Rain");
        DESCRIPTIONS.put(65, "Heavy rain");
        DESCRIPTIONS.put(71, "Light snow");
        DESCRIPTIONS.put(73, "Snow");
        DESCRIPTIONS.put(75, "Heavy snow");
        DESCRIPTIONS.put(80, "Rain showers");
        DESCRIPTIONS.put(81, "Rain showers");
        DESCRIPTIONS.put(82, "Violent rain showers");
        DESCRIPTIONS.put(95, "Thunderstorm");
        DESCRIPTIONS.put(96, "Thunderstorm with hail");
        DESCRIPTIONS.put(99, "Thunderstorm with hail");
    }

    public static String describe(int code) {
        return DESCRIPTIONS.getOrDefault(code, "Unknown (code " + code + ")");
    }
}