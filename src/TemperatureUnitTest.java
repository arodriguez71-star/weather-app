import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Tests for converting and formatting temperatures. */
class TemperatureUnitTest {

    @Test
    @DisplayName("Fahrenheit is only rounded")
    void fahrenheitIsRounded() {
        assertEquals("45\u00B0F", TemperatureUnit.FAHRENHEIT.format(44.6));
    }

    @Test
    @DisplayName("Celsius is converted from Fahrenheit")
    void celsiusIsConverted() {
        assertEquals("0\u00B0C", TemperatureUnit.CELSIUS.format(32));
        assertEquals("100\u00B0C", TemperatureUnit.CELSIUS.format(212));
        assertEquals("-40\u00B0C", TemperatureUnit.CELSIUS.format(-40));
    }
}
