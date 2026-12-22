import javax.swing.JComponent;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;

/**
 * Draws the weather picture with shapes, so there are no image files to load.
 * The drawing uses a 120 x 120 grid.
 */
public class WeatherIcon extends JComponent {

    private static final int SIZE = 120;
    private static final Color SUN = new Color(0xFFC83D);
    private static final Color CLOUD = new Color(0xF2F6FA);
    private static final Color RAINDROP = new Color(0x8CCBFF);

    private SkyTheme theme = SkyTheme.CLEAR;

    public WeatherIcon() {
        Dimension size = new Dimension(SIZE, SIZE);
        setPreferredSize(size);
        setMinimumSize(size);
        setMaximumSize(size);
    }

    public void setTheme(SkyTheme theme) {
        this.theme = theme;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        switch (theme) {
            case CLEAR:
                drawSun(g2, 60, 60, 26);
                break;
            case PARTLY_CLOUDY:
                drawSun(g2, 80, 42, 17);
                drawCloud(g2, 12);
                break;
            case CLOUDY:
                drawCloud(g2, 12);
                break;
            case FOG:
                drawCloud(g2, -8);
                drawFog(g2);
                break;
            case RAIN:
                drawCloud(g2, -8);
                drawRain(g2);
                break;
            case SNOW:
                drawCloud(g2, -8);
                drawSnow(g2);
                break;
            case STORM:
                drawCloud(g2, -8);
                drawLightning(g2);
                break;
        }
        g2.dispose();
    }

    private void drawSun(Graphics2D g2, double x, double y, double radius) {
        g2.setColor(SUN);
        g2.fill(new Ellipse2D.Double(x - radius, y - radius, radius * 2, radius * 2));
        g2.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < 8; i++) {
            double angle = Math.PI / 4 * i;
            double from = radius + 9;
            double to = radius + 18;
            g2.draw(new Line2D.Double(
                    x + Math.cos(angle) * from, y + Math.sin(angle) * from,
                    x + Math.cos(angle) * to, y + Math.sin(angle) * to));
        }
    }

    /** moveDown shifts the cloud, to leave room for rain or snow under it. */
    private void drawCloud(Graphics2D g2, int moveDown) {
        g2.setColor(CLOUD);
        g2.fill(new Ellipse2D.Double(14, 46 + moveDown, 38, 38));
        g2.fill(new Ellipse2D.Double(34, 28 + moveDown, 48, 48));
        g2.fill(new Ellipse2D.Double(68, 44 + moveDown, 40, 40));
        g2.fillRoundRect(26, 58 + moveDown, 70, 26, 26, 26);
    }

    private void drawRain(Graphics2D g2) {
        g2.setColor(RAINDROP);
        g2.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int x = 38; x <= 86; x += 24) {
            g2.draw(new Line2D.Double(x, 88, x - 7, 106));
        }
    }

    private void drawSnow(Graphics2D g2) {
        g2.setColor(Color.WHITE);
        int[][] flakes = {{36, 90}, {60, 90}, {84, 90}, {48, 105}, {72, 105}};
        for (int[] flake : flakes) {
            g2.fillOval(flake[0] - 4, flake[1] - 4, 8, 8);
        }
    }

    private void drawFog(Graphics2D g2) {
        g2.setColor(new Color(255, 255, 255, 190));
        g2.setStroke(new BasicStroke(5, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.draw(new Line2D.Double(24, 90, 96, 90));
        g2.draw(new Line2D.Double(36, 104, 84, 104));
    }

    private void drawLightning(Graphics2D g2) {
        Path2D bolt = new Path2D.Double();
        bolt.moveTo(66, 66);
        bolt.lineTo(46, 94);
        bolt.lineTo(59, 94);
        bolt.lineTo(53, 114);
        bolt.lineTo(76, 84);
        bolt.lineTo(62, 84);
        bolt.closePath();
        g2.setColor(SUN);
        g2.fill(bolt);
    }
}
