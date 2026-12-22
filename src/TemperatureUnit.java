/**
 * The units the user can pick from. The API always gives us Fahrenheit,
 * so each unit knows how to convert from Fahrenheit and format the result.
 */
public enum TemperatureUnit {
    FAHRENHEIT("\u00B0F"),   // \u00B0 is the degree sign
    CELSIUS("\u00B0C");

    private final String symbol;

    TemperatureUnit(String symbol) {
        this.symbol = symbol;
    }

    public String getSymbol() { return symbol; }

    /** Example: CELSIUS.format(212) returns "100" plus the Celsius symbol. */
    public String format(double fahrenheit) {
        double value = (this == CELSIUS) ? (fahrenheit - 32) * 5 / 9 : fahrenheit;
        return Math.round(value) + symbol;
    }

    /** The other unit. Used by the toggle button. */
    public TemperatureUnit other() {
        return (this == FAHRENHEIT) ? CELSIUS : FAHRENHEIT;
    }
}
