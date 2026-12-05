import java.util.Scanner;

/**
 * Entry point. Asks the user for a city, then prints the current weather.
 * Type "quit" to exit.
 */
public class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        WeatherService service = new WeatherService();

        System.out.println("=== Weather App ===");

        while (true) {
            System.out.print("\nEnter a city (or 'quit'): ");
            String city = scanner.nextLine().trim();

            if (city.equalsIgnoreCase("quit")) {
                break;
            }
            if (city.isEmpty()) {
                continue;
            }

            try {
                Weather weather = service.getWeatherForCity(city);
                System.out.println(weather);
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }

        System.out.println("Goodbye!");
        scanner.close();
    }
}
