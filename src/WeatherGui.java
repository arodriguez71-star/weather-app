import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The window version of the weather app, built with Swing.
 *
 * This class arranges the window and reacts to the user. The pieces have their own files:
 *   SkyTheme / SkyPanel   background colors for each kind of weather
 *   WeatherIcon           the picture
 *   InfoCard              the boxes along the bottom (add new ones in addCards)
 *   TemperatureUnit       Fahrenheit / Celsius
 */
public class WeatherGui extends JFrame {

    private static final int MAX_RECENT = 4;
    private static final Color SEE_THROUGH = new Color(0, 0, 0, 60);
    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("h:mm a", Locale.US);

    private final WeatherService service;

    // What the window is showing right now
    private Weather current;                                  // null = nothing to show
    private LocalTime updatedAt;
    private TemperatureUnit unit = TemperatureUnit.FAHRENHEIT;
    private final List<String> recentCities = new ArrayList<>();

    // The parts of the window that change
    private final SkyPanel sky = new SkyPanel();
    private final JTextField cityField = new JTextField();
    private final JButton searchButton = new RoundButton("Search", Color.WHITE, new Color(0x16324A));
    private final JButton unitButton = new RoundButton("", SEE_THROUGH, Color.WHITE);
    private final JPanel recentPanel = new JPanel();
    private final WeatherIcon icon = new WeatherIcon();
    private final JLabel locationLabel = label(Font.BOLD, 22);
    private final JLabel tempLabel = label(Font.BOLD, 72);
    private final JLabel conditionLabel = label(Font.PLAIN, 18);
    private final JLabel alertLabel = label(Font.BOLD, 15);
    private final JPanel cardPanel = new JPanel(new GridLayout(0, 3, 12, 12));
    private final List<InfoCard> cards = new ArrayList<>();

    /** The service is passed in, so a test can hand us a fake one that needs no internet. */
    public WeatherGui(WeatherService service) {
        super("Weather App");
        this.service = service;

        addCards();
        buildLayout();
        connectEvents();
        showMessage("Search for a city to see its weather");
        updateUnitButton();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(480, 600));
        setSize(540, 660);
        setLocationRelativeTo(null); // center on screen
    }

    // ---------------------------------------------------------------
    // ADD NEW CARDS HERE. One line per card: a title, and how to get
    // the text from a Weather object. The grid makes room by itself.
    // ---------------------------------------------------------------
    private void addCards() {
        addCard(new InfoCard("Wind", w -> Math.round(w.getWindSpeedMph()) + " mph"));
        addCard(new InfoCard("Umbrella", w -> RainAlert.isRain(w.getWeatherCode()) ? "Bring one" : "Not needed"));
        addCard(new InfoCard("Updated", w -> updatedAt.format(CLOCK)));
    }

    private void addCard(InfoCard card) {
        cards.add(card);
        cardPanel.add(card);
    }

    // ---- Building the window ----

    private void buildLayout() {
        cityField.setFont(font(Font.PLAIN, 16));
        cityField.setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));
        cityField.getAccessibleContext().setAccessibleName("City");

        JPanel buttons = clearPanel(new BorderLayout(8, 0));
        buttons.add(searchButton, BorderLayout.CENTER);
        buttons.add(unitButton, BorderLayout.EAST);

        JPanel searchRow = clearPanel(new BorderLayout(8, 0));
        searchRow.add(cityField, BorderLayout.CENTER);
        searchRow.add(buttons, BorderLayout.EAST);

        recentPanel.setLayout(new BoxLayout(recentPanel, BoxLayout.X_AXIS)); // left to right
        recentPanel.setOpaque(false);
        recentPanel.setPreferredSize(new Dimension(0, 38)); // keep the space so nothing jumps

        JPanel top = clearPanel(new BorderLayout(0, 12));
        top.add(searchRow, BorderLayout.NORTH);
        top.add(recentPanel, BorderLayout.CENTER);

        // BoxLayout stacks things from top to bottom. The "glue" at each end centers them.
        JPanel middle = clearPanel(null);
        middle.setLayout(new BoxLayout(middle, BoxLayout.Y_AXIS));
        middle.add(Box.createVerticalGlue());
        for (JComponent part : new JComponent[]{icon, tempLabel, conditionLabel, locationLabel, alertLabel}) {
            part.setAlignmentX(Component.CENTER_ALIGNMENT);
            middle.add(part);
            middle.add(Box.createVerticalStrut(6));
        }
        middle.add(Box.createVerticalGlue());
        alertLabel.setForeground(new Color(0xFFE08A));

        cardPanel.setOpaque(false);

        sky.setLayout(new BorderLayout(0, 12));
        sky.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        sky.add(top, BorderLayout.NORTH);
        sky.add(middle, BorderLayout.CENTER);
        sky.add(cardPanel, BorderLayout.SOUTH);
        setContentPane(sky);
    }

    private void connectEvents() {
        searchButton.addActionListener(e -> search(cityField.getText()));
        cityField.addActionListener(e -> search(cityField.getText())); // Enter key
        unitButton.addActionListener(e -> {
            unit = unit.other();
            updateUnitButton();
            if (current != null) {
                tempLabel.setText(unit.format(current.getTemperatureF()));
            }
        });

        // Rain alert (Observer pattern). The service tells us when new weather comes in.
        // invokeLater because the service runs in the background, not on the window's thread.
        service.addListener(w -> SwingUtilities.invokeLater(() -> alertLabel.setText(RainAlert.messageFor(w))));
    }

    // ---- Searching ----

    private void search(String text) {
        String city = text.trim();
        if (city.isEmpty() || !searchButton.isEnabled()) { // disabled = already searching
            return;
        }
        cityField.setText(city);
        searchButton.setEnabled(false);
        showMessage("Loading...");

        // Network calls are slow. SwingWorker runs them in the background so the
        // window doesn't freeze.
        new SwingWorker<Weather, Void>() {
            @Override
            protected Weather doInBackground() throws Exception {
                return service.getWeatherForCity(city);   // runs in the background
            }

            @Override
            protected void done() {                        // runs back on the window's thread
                searchButton.setEnabled(true);
                try {
                    showWeather(get());
                    remember(city);
                } catch (Exception ex) {
                    Throwable cause = (ex.getCause() != null) ? ex.getCause() : ex;
                    alertLabel.setText(" ");
                    showMessage(errorText(cause));
                }
            }
        }.execute();
    }

    private static String errorText(Throwable cause) {
        if (cause instanceof IOException) {
            return "Can't reach the weather service right now";
        }
        return cause.getMessage();
    }

    // ---- Showing things ----

    private void showWeather(Weather w) {
        current = w;
        updatedAt = LocalTime.now();

        SkyTheme theme = SkyTheme.forCode(w.getWeatherCode());
        sky.setTheme(theme);
        icon.setTheme(theme);
        icon.setVisible(true);

        tempLabel.setText(unit.format(w.getTemperatureF()));
        conditionLabel.setText(WeatherCodes.describe(w.getWeatherCode()));
        locationLabel.setText(w.getLocation());
        updateCards();
    }

    /** Clears the weather and shows a message instead (loading, errors, first start). */
    private void showMessage(String message) {
        current = null;
        icon.setVisible(false);
        tempLabel.setText(" ");
        locationLabel.setText(" ");
        alertLabel.setText(" ");
        conditionLabel.setText(message);
        updateCards();
    }

    private void updateCards() {
        for (InfoCard card : cards) {
            card.update(current);
        }
    }

    private void updateUnitButton() {
        unitButton.setText(unit.getSymbol());
        unitButton.setToolTipText("Switch to " + unit.other().getSymbol());
    }

    /** Puts a city first in the recent list, and rebuilds the row of buttons. */
    private void remember(String city) {
        recentCities.removeIf(old -> old.equalsIgnoreCase(city));
        recentCities.add(0, city);
        if (recentCities.size() > MAX_RECENT) {
            recentCities.remove(MAX_RECENT);
        }

        recentPanel.removeAll();
        for (String recent : recentCities) {
            JButton button = new RoundButton(recent, SEE_THROUGH, Color.WHITE);
            button.setFont(font(Font.PLAIN, 13));
            button.addActionListener(e -> search(recent));
            recentPanel.add(button);
            recentPanel.add(Box.createHorizontalStrut(8));
        }
        recentPanel.revalidate();
        recentPanel.repaint();
    }

    // ---- Small helpers ----

    /** One place to change the font for the whole app. */
    static Font font(int style, int size) {
        return new Font(Font.SANS_SERIF, style, size);
    }

    private static JLabel label(int style, int size) {
        JLabel label = new JLabel(" ");
        label.setFont(font(style, size));
        label.setForeground(Color.WHITE);
        return label;
    }

    private static JPanel clearPanel(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    public static void main(String[] args) {
        // Swing windows should be created on Swing's own thread
        SwingUtilities.invokeLater(() -> new WeatherGui(new WeatherService()).setVisible(true));
    }
}
