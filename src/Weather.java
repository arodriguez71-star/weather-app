/**
 * Holds the weather data for one location.
 * This is a plain "data class": fields, a constructor, getters, and toString().
 */
public class Weather {

    private final String location;
    private final double temperatureF;
    private final int weatherCode;
    private final double windSpeedMph;

    public Weather(String location, double temperatureF, int weatherCode, double windSpeedMph) {
        this.location = location;
        this.temperatureF = temperatureF;
        this.weatherCode = weatherCode;
        this.windSpeedMph = windSpeedMph;
    }

    public String getLocation() { return location; }
    public double getTemperatureF() { return temperatureF; }
    public int getWeatherCode() { return weatherCode; }
    public double getWindSpeedMph() { return windSpeedMph; }

    @Override
    public String toString() {
        return location + "\n"
                + "  Temperature: " + Math.round(temperatureF) + "°F\n"
                + "  Conditions:  " + WeatherCodes.describe(weatherCode) + "\n"
                + "  Wind:        " + Math.round(windSpeedMph) + " mph";
    }
}