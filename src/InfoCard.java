import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.*;
import java.util.function.Function;

/**
 * One rounded box with a small title and a value, like "Wind / 7 mph".
 *
 * Each card is given a function that says how to get its text from a Weather
 * object. That way the card doesn't need to know what it is showing.
 */
public class InfoCard extends JPanel {

    private static final String NO_VALUE = "--";

    private final Function<Weather, String> textFor;
    private final JLabel valueLabel = new JLabel(NO_VALUE);

    public InfoCard(String title, Function<Weather, String> textFor) {
        super(new BorderLayout(0, 4));
        this.textFor = textFor;

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(WeatherGui.font(Font.PLAIN, 13));
        titleLabel.setForeground(new Color(0xDCE6EF));
        valueLabel.setFont(WeatherGui.font(Font.BOLD, 18));
        valueLabel.setForeground(Color.WHITE);

        setOpaque(false); // let the rounded corners show the sky behind them
        setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
        add(titleLabel, BorderLayout.NORTH);
        add(valueLabel, BorderLayout.CENTER);
    }

    /** Shows the value for this weather, or "--" if there is no weather to show. */
    public void update(Weather weather) {
        valueLabel.setText(weather == null ? NO_VALUE : textFor.apply(weather));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(new Color(0, 0, 0, 60)); // 60 = mostly see-through
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
        g2.dispose();
        super.paintComponent(g);
    }
}
