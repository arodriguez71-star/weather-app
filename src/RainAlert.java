/**
 * Rain alert (WEAT-22). This is an observer: WeatherService calls
 * onWeatherUpdate() every time it gets new weather, and if the weather
 * code means rain, it shows an alert to bring an umbrella.
 */
public class RainAlert implements WeatherListener {

    @Override
    public void onWeatherUpdate(Weather weather) {
        String message = messageFor(weather);
        if (!message.isEmpty()) {
            System.out.println(message);
        }
    }

    /** Returns the alert text, or "" if it's not raining. */
    public static String messageFor(Weather weather) {
        if (isRain(weather.getWeatherCode())) {
            return "Rain alert: bring an umbrella!";
        }
        return "";
    }

    /** Open-Meteo codes: 51-67 drizzle/rain, 80-82 rain showers, 95-99 thunderstorms. */
    public static boolean isRain(int code) {
        return (code >= 51 && code <= 67) || (code >= 80 && code <= 82) || (code >= 95 && code <= 99);
    }
}
