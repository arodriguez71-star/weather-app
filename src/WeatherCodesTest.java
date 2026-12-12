import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;


/**
 * Tests for turning Open-Meteo numeric codes into readable descriptions.
 */
class WeatherCodesTest {

    @Test
    @DisplayName("known codes get their description")
    void knownCodesAreDescribed() {
        assertEquals("Clear sky", WeatherCodes.describe(0));
        assertEquals("Light rain", WeatherCodes.describe(61));
        assertEquals("Heavy snow", WeatherCodes.describe(75));
        assertEquals("Thunderstorm", WeatherCodes.describe(95));
    }

    @Test
    @DisplayName("an unrecognised code is labelled rather than crashing")
    void unknownCodeIsLabelled() {
        String result = WeatherCodes.describe(12345);
        assertTrue(result.startsWith("Unknown"), "should say Unknown, got: " + result);
        assertTrue(result.contains("12345"), "should include the code so we can look it up");
    }

    
}