import javax.swing.BorderFactory;
import javax.swing.JButton;
import java.awt.*;

/** A button with rounded corners that looks the same on Windows and Mac. */
public class RoundButton extends JButton {

    private final Color background;

    public RoundButton(String text, Color background, Color textColor) {
        super(text);
        this.background = background;
        setForeground(textColor);
        setFont(WeatherGui.font(Font.BOLD, 14));
        setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
        setContentAreaFilled(false); // we paint the background ourselves
        setFocusPainted(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(background);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
        if (getModel().isRollover() || getModel().isPressed()) {
            g2.setColor(new Color(0, 0, 0, getModel().isPressed() ? 60 : 30));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
        }
        if (isFocusOwner()) { // outline for people using the Tab key
            g2.setColor(getForeground());
            g2.setStroke(new BasicStroke(2));
            g2.drawRoundRect(3, 3, getWidth() - 7, getHeight() - 7, 15, 15);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
