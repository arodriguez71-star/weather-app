import javax.swing.*;
import java.awt.*;

/**
 * A window version of the weather app, built with Swing (included with Java, nothing to install).
 * It reuses WeatherService and Weather exactly as they are. Only the "talk to the user" part changes.
 */
public class WeatherGui extends JFrame {

    private final WeatherService service = new WeatherService();

    private final JTextField cityField = new JTextField(15);
    private final JButton searchButton = new JButton("Search");
    private final JLabel locationLabel = new JLabel(" ");
    private final JLabel tempLabel = new JLabel(" ");
    private final JLabel conditionLabel = new JLabel(" ");
    private final JLabel windLabel = new JLabel(" ");
    private final JLabel alertLabel = new JLabel(" ");

    public WeatherGui() {
        super("Weather App");

        // ---- Top row: text box + button ----
        JPanel searchPanel = new JPanel();
        searchPanel.add(new JLabel("City:"));
        searchPanel.add(cityField);
        searchPanel.add(searchButton);

        // ---- Results area: labels stacked vertically ----
        tempLabel.setFont(tempLabel.getFont().deriveFont(Font.BOLD, 40f));
        locationLabel.setFont(locationLabel.getFont().deriveFont(Font.BOLD, 18f));

        JPanel resultPanel = new JPanel(new GridLayout(5, 1));
        for (JLabel label : new JLabel[]{locationLabel, tempLabel, conditionLabel, windLabel, alertLabel}) {
            label.setHorizontalAlignment(SwingConstants.CENTER);
            resultPanel.add(label);
        }

        // ---- Put it all in the window ----
        setLayout(new BorderLayout(10, 10));
        add(searchPanel, BorderLayout.NORTH);
        add(resultPanel, BorderLayout.CENTER);

        // ---- What happens on click (or pressing Enter in the text box) ----
        searchButton.addActionListener(e -> search());
        cityField.addActionListener(e -> search());

        // ---- Rain alert (Observer pattern) ----
        // The service tells us when new weather comes in, then we update the alert label.
        // invokeLater because the service runs in the background, not on the window's thread.
        alertLabel.setForeground(new Color(0, 90, 200));
        service.addListener(w -> SwingUtilities.invokeLater(() -> alertLabel.setText(RainAlert.messageFor(w))));

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 300);
        setLocationRelativeTo(null); // center on screen
    }

    private void search() {
        String city = cityField.getText().trim();
        if (city.isEmpty()) {
            return;
        }

        searchButton.setEnabled(false);
        locationLabel.setText("Loading...");
        tempLabel.setText(" ");
        conditionLabel.setText(" ");
        windLabel.setText(" ");
        alertLabel.setText(" ");

        // Network calls are slow. If we ran them directly here, the whole window would
        // freeze until they finished. SwingWorker runs the slow part in the background.
        new SwingWorker<Weather, Void>() {
            @Override
            protected Weather doInBackground() throws Exception {
                return service.getWeatherForCity(city);   // runs in the background
            }

            @Override
            protected void done() {                        // runs back on the window's thread
                try {
                    Weather w = get();
                    locationLabel.setText(w.getLocation());
                    tempLabel.setText(Math.round(w.getTemperatureF()) + "°F");
                    conditionLabel.setText(WeatherCodes.describe(w.getWeatherCode()));
                    windLabel.setText("Wind: " + Math.round(w.getWindSpeedMph()) + " mph");
                } catch (Exception ex) {
                    Throwable cause = (ex.getCause() != null) ? ex.getCause() : ex;
                    locationLabel.setText("Error: " + cause.getMessage());
                }
                searchButton.setEnabled(true);
            }
        }.execute();
    }

    public static void main(String[] args) {
        // Swing windows should be created on Swing's own thread
        SwingUtilities.invokeLater(() -> new WeatherGui().setVisible(true));
    }
}