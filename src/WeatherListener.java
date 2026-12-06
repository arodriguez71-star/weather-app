/**
 * Observer pattern: anything that wants to know when new weather comes in
 * implements this interface and gets added to WeatherService with addListener().
 */
public interface WeatherListener {
    void onWeatherUpdate(Weather weather);
}
