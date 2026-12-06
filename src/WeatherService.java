import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Talks to the free Open-Meteo API (no API key needed).
 *   Step 1: city name -> latitude/longitude   (geocoding API)
 *   Step 2: latitude/longitude -> weather     (forecast API)
 */
public class WeatherService {

    private final HttpClient client = HttpClient.newHttpClient();

    // Observer pattern: everyone who wants to know when new weather comes in
    private final List<WeatherListener> listeners = new ArrayList<>();

    public void addListener(WeatherListener listener) {
        listeners.add(listener);
    }

    public Weather getWeatherForCity(String city) throws IOException, InterruptedException {
        // ---- Step 1: find the city's coordinates ----
        String geoUrl = "https://geocoding-api.open-meteo.com/v1/search?count=1&name="
                + URLEncoder.encode(city, StandardCharsets.UTF_8);
        String geoJson = get(geoUrl);

        if (!geoJson.contains("\"results\"")) {
            throw new IllegalArgumentException("Couldn't find a city called \"" + city + "\".");
        }

        String name = getString(geoJson, "name");
        String region = getString(geoJson, "admin1");
        if (region == null) {
            region = getString(geoJson, "country");
        }
        double lat = getNumber(geoJson, "latitude");
        double lon = getNumber(geoJson, "longitude");

        // ---- Step 2: get the current weather at those coordinates ----
        String weatherUrl = "https://api.open-meteo.com/v1/forecast"
                + "?latitude=" + lat + "&longitude=" + lon
                + "&current=temperature_2m,weather_code,wind_speed_10m"
                + "&temperature_unit=fahrenheit&wind_speed_unit=mph";
        String weatherJson = get(weatherUrl);

        // The response has a "current_units" section AND a "current" section.
        // We only want the numbers from "current", so cut the text down to that part.
        String current = weatherJson.substring(weatherJson.indexOf("\"current\":"));

        double temp = getNumber(current, "temperature_2m");
        int code = (int) getNumber(current, "weather_code");
        double wind = getNumber(current, "wind_speed_10m");

        String location = (region == null) ? name : name + ", " + region;
        Weather weather = new Weather(location, temp, code, wind);

        // tell all the listeners (like RainAlert) about the new weather
        for (WeatherListener listener : listeners) {
            listener.onWeatherUpdate(weather);
        }
        return weather;
    }

    /** Sends a GET request and returns the response body as text. */
    private String get(String url) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(url)).GET().build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new IOException("Weather service returned HTTP " + response.statusCode());
        }
        return response.body();
    }

    // ---- Tiny JSON helpers ----
    // Real projects usually use a library like Gson or Jackson for this.
    // We keep it simple here so there's nothing extra to install.

    /** Finds the first  "key": 12.34  in the JSON and returns the number. */
    private static double getNumber(String json, String key) {
        Matcher m = Pattern.compile("\"" + key + "\"\\s*:\\s*(-?[0-9.]+)").matcher(json);
        if (!m.find()) {
            throw new IllegalStateException("Missing \"" + key + "\" in response");
        }
        return Double.parseDouble(m.group(1));
    }

    /** Finds the first  "key": "text"  in the JSON and returns the text, or null. */
    private static String getString(String json, String key) {
        Matcher m = Pattern.compile("\"" + key + "\"\\s*:\\s*\"([^\"]*)\"").matcher(json);
        return m.find() ? m.group(1) : null;
    }
}