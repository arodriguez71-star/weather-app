import javax.swing.JPanel;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;

/** The window's background: a panel that paints the current theme's two colors. */
public class SkyPanel extends JPanel {

    private SkyTheme theme = SkyTheme.CLEAR;

    public void setTheme(SkyTheme theme) {
        this.theme = theme;
        repaint(); // ask Swing to call paintComponent again
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setPaint(new GradientPaint(0, 0, theme.getTop(), 0, getHeight(), theme.getBottom()));
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
    }
}
