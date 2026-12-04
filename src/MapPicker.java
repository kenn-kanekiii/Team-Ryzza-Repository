import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.util.function.BiConsumer;

class MapPicker extends JComponent {
    private static final int RADIUS = 18;                // corner rounding, matches the cards

    private final Image map;
    private final String path;
    private final double topLat, leftLon, bottomLat, rightLon;
    private final int prefW, prefH;
    private final BiConsumer<Double, Double> onPick;

    private double pinLat = Double.NaN, pinLon = Double.NaN;

    private final JComponent pinIcon =
        new Ico(UI.typeIcon("species"), 12, UI.TYPE_COLORS.get("species")[1]);

    MapPicker(String imagePath, double topLat, double leftLon, double bottomLat, double rightLon,
              int width, BiConsumer<Double, Double> onPick) {
        this.path = imagePath;
        this.topLat = topLat;
        this.leftLon = leftLon;
        this.bottomLat = bottomLat;
        this.rightLon = rightLon;
        this.onPick = onPick;

        java.net.URL url = getClass().getResource(imagePath);
        if (url == null) {
            System.out.println("Map image not found: " + imagePath);
            this.map = null;
            this.prefW = width;
            this.prefH = width * 3 / 4;                  // placeholder shape
        } else {
            this.map = new ImageIcon(url).getImage();
            int iw = Math.max(1, map.getWidth(null));
            int ih = Math.max(1, map.getHeight(null));
            this.prefW = width;
            this.prefH = (int) Math.round(width * (double) ih / iw);   // keep the image's shape
        }

        pinIcon.setSize(pinIcon.getPreferredSize());   // not inside a layout, so it needs a size to paint

        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { pick(e.getX(), e.getY()); }
        });
    }

    @Override public Dimension getPreferredSize() { return new Dimension(prefW, prefH); }
    @Override public Dimension getMinimumSize() { return new Dimension(0, prefH); }

    /** Puts the pin at a coordinate (ignored if it is outside the map). */
    void setPin(double lat, double lon) {
        boolean inside = lat <= topLat && lat >= bottomLat && lon >= leftLon && lon <= rightLon;
        pinLat = inside ? lat : Double.NaN;
        pinLon = inside ? lon : Double.NaN;
        repaint();
    }

    /** Same as setPin, but takes the text fields; blank or invalid text just clears the pin. */
    void setPinFromText(String latText, String lonText) {
        try {
            setPin(Double.parseDouble(latText.trim()), Double.parseDouble(lonText.trim()));
        } catch (NumberFormatException ex) {
            pinLat = Double.NaN;
            pinLon = Double.NaN;
            repaint();
        }
    }

    void clearPin() {
        pinLat = Double.NaN;
        pinLon = Double.NaN;
        repaint();
    }

    // pixel -> coordinate
    private void pick(int x, int y) {
        if (getWidth() <= 0 || getHeight() <= 0) return;
        double fx = Math.max(0, Math.min(1, x / (double) getWidth()));
        double fy = Math.max(0, Math.min(1, y / (double) getHeight()));
        double lat = topLat - fy * (topLat - bottomLat);
        double lon = leftLon + fx * (rightLon - leftLon);
        lat = Math.round(lat * 10000) / 10000.0;         // 4 decimals is about 11 m
        lon = Math.round(lon * 10000) / 10000.0;
        pinLat = lat;
        pinLon = lon;
        repaint();
        if (onPick != null) onPick.accept(lat, lon);
    }

    // coordinate -> pixel
    private Point toPixel(double lat, double lon) {
        int px = (int) Math.round((lon - leftLon) / (rightLon - leftLon) * getWidth());
        int py = (int) Math.round((topLat - lat) / (topLat - bottomLat) * getHeight());
        return new Point(px, py);
    }

    @Override protected void paintComponent(Graphics g0) {
        Graphics2D g = (Graphics2D) g0.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        int w = getWidth(), h = getHeight();

        g.setClip(new RoundRectangle2D.Double(0, 0, w, h, RADIUS, RADIUS));   // rounded corners
        if (map != null) {
            g.drawImage(map, 0, 0, w, h, this);
        } else {
            g.setColor(UI.SOFT);
            g.fillRect(0, 0, w, h);
            g.setColor(UI.MUTE);
            g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
            String msg = "Map image not found: " + path;
            g.drawString(msg, Math.max(8, (w - g.getFontMetrics().stringWidth(msg)) / 2), h / 2);
        }
        g.setClip(null);

        if (!Double.isNaN(pinLat) && !Double.isNaN(pinLon)) {
            Point p = toPixel(pinLat, pinLon);
            int d = 16;                                                              // badge size
            g.setColor(new Color(0, 0, 0, 60));
            g.fill(new Ellipse2D.Double(p.x - d / 2.0, p.y - d / 2.0 + 2, d, d));    // soft shadow
            g.setColor(Color.WHITE);
            g.fill(new Ellipse2D.Double(p.x - d / 2.0, p.y - d / 2.0, d, d));        // white badge so it stands out on the map
            Graphics2D gi = (Graphics2D) g.create();
            gi.translate(p.x - pinIcon.getWidth() / 2, p.y - pinIcon.getHeight() / 2);
            pinIcon.paint(gi);                                                       // the species icon
            gi.dispose();
        }
        g.dispose();
    }
}
