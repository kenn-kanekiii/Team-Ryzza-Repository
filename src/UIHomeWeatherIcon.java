import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

/** Small weather icon drawn with shapes (no image files). Give it an Open-Meteo / WMO weather code. */
class UIHomeWeatherIcon extends JComponent {
    static final int SUN = 0, PARTLY = 1, CLOUD = 2, RAIN = 3, STORM = 4;
    private static final Color SUN_C = new Color(0xF7B731), CLOUD_C = new Color(0xAFC2D6),
                               DARK_CLOUD_C = new Color(0x7F93A8), DROP_C = new Color(0x3B8ED0);
    private int kind;
    private final int size;

    UIHomeWeatherIcon(int weatherCode, int size) {
        this.size = size;
        this.kind = kindOf(weatherCode);
        setOpaque(false);
        setToolTipText(describe(weatherCode));
    }

    @Override public Dimension getPreferredSize() { return new Dimension(size, size); }
    @Override public Dimension getMinimumSize() { return getPreferredSize(); }
    @Override public Dimension getMaximumSize() { return getPreferredSize(); }

    /** WMO weather code -> which icon to draw. */
    static int kindOf(int code) {
        if (code == 0 || code == 1) return SUN;                                   // clear / mainly clear
        if (code == 2) return PARTLY;                                             // partly cloudy
        if (code >= 95) return STORM;                                             // thunderstorm
        if ((code >= 51 && code <= 67) || (code >= 80 && code <= 82)) return RAIN;   // drizzle, rain, showers
        return CLOUD;                                                             // overcast, fog, anything else
    }

    static String describe(int code) {
        if (code == 0) return "Clear sky";
        if (code == 1) return "Mainly clear";
        if (code == 2) return "Partly cloudy";
        if (code == 3) return "Overcast";
        if (code == 45 || code == 48) return "Fog";
        if (code >= 51 && code <= 57) return "Drizzle";
        if (code >= 61 && code <= 67) return "Rain";
        if (code >= 80 && code <= 82) return "Rain showers";
        if (code >= 95) return "Thunderstorm";
        return "Cloudy";
    }

    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g.translate((getWidth() - size) / 2.0, (getHeight() - size) / 2.0);
        g.scale(size / 100.0, size / 100.0);                         // draw in a 100 x 100 box
        switch (kind) {
            case SUN:    sun(g, 50, 50, 23, 1.2); break;
            case PARTLY: sun(g, 36, 36, 14, 0.8); cloud(g, 26, 38, 1.0, CLOUD_C); break;
            case CLOUD:  cloud(g, 14, 26, 1.2, CLOUD_C); break;
            case RAIN:   cloud(g, 14, 14, 1.2, CLOUD_C); drops(g); break;
            case STORM:  cloud(g, 14, 12, 1.2, DARK_CLOUD_C); bolt(g); break;
        }
        g.dispose();
    }

    private void sun(Graphics2D g, double cx, double cy, double r, double s) {
        g.setColor(SUN_C);
        g.fill(new Ellipse2D.Double(cx - r, cy - r, r * 2, r * 2));
        g.setStroke(new BasicStroke((float) (6 * s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < 8; i++) {                                // 8 rays
            double a = Math.toRadians(i * 45);
            double r1 = r + 8 * s, r2 = r + 18 * s;
            g.draw(new Line2D.Double(cx + Math.cos(a) * r1, cy + Math.sin(a) * r1, cx + Math.cos(a) * r2, cy + Math.sin(a) * r2));
        }
    }

    private void cloud(Graphics2D g, double x, double y, double s, Color c) {
        Area a = new Area(new RoundRectangle2D.Double(0, 22, 70, 28, 28, 28));
        a.add(new Area(new Ellipse2D.Double(10, 10, 28, 28)));
        a.add(new Area(new Ellipse2D.Double(28, 0, 36, 36)));
        a.transform(AffineTransform.getTranslateInstance(x / s, y / s));
        a.transform(AffineTransform.getScaleInstance(s, s));
        g.setColor(c);
        g.fill(a);
    }

    private void drops(Graphics2D g) {
        g.setColor(DROP_C);
        g.setStroke(new BasicStroke(5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        for (int i = 0; i < 3; i++) g.draw(new Line2D.Double(34 + i * 16, 68, 30 + i * 16, 82));
    }

    private void bolt(Graphics2D g) {
        Path2D p = new Path2D.Double();
        p.moveTo(54, 58); p.lineTo(40, 78); p.lineTo(50, 78); p.lineTo(44, 94); p.lineTo(64, 70); p.lineTo(53, 70); p.lineTo(60, 58); p.closePath();
        g.setColor(SUN_C);
        g.fill(p);
    }
}
