import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.awt.font.FontRenderContext;
import java.awt.font.TextLayout;
import java.awt.geom.Rectangle2D;
import java.time.LocalTime;


class UIHomeGreeting extends JComponent {
     // 0.518
    static final float GREETING_SIZE = 45f;                    // 44.9
    static final float PLACE_SIZE    = 15f;                      // 10.4
    static final float TEMP_SIZE     = 21f;                      // 20.7

    // Canva letter spacing is in 1/1000 em:  -86  ->  -0.086 em  (Swing's TextAttribute.TRACKING also uses em)
    static final float TRACKING = -0.086f;

    // Line spacing: baseline to baseline = 1.05 x the font size (measured from the wireframe)
    static final float LINE_PITCH = 1.05f;

    // ---- colours (measured from the wireframe) - swap these when you do the palette change ----           // greeting, place and temperature

    // ---- when the greeting flips ----
    static final int DAY_STARTS = 6, NIGHT_STARTS = 18;                       // 6 AM -> "Araw", 6 PM -> "Gabi"

    // ---- layout (pixels, measured from the wireframe) ----
    private static final int HEIGHT = 88, LEFT_INSET = 7, RIGHT_INSET = 6, ICON = 82;
    private static final float BASE1 = 33.0f;                                 // baseline of "Magandang"
    private static final float BASE2 = BASE1 + GREETING_SIZE * LINE_PITCH;    // baseline of "Araw!" (also the temperature)
    private static final float PLACE_BASE = 59.9f;                            // baseline of the place name

    private final String word, place, temp;
    private final Image icon;

    /** "Araw" from 6 AM to 6 PM, "Gabi" otherwise. */
    static String greetingWord() { return greetingWord(LocalTime.now().getHour()); }

    static String greetingWord(int hour) {
        return (hour >= DAY_STARTS && hour < NIGHT_STARTS) ? "Araw" : "Gabi";
    }

    /** weatherCode: WMO code from Open-Meteo, or -1 for "no icon yet". */
UIHomeGreeting(String word, String place, String temp, int weatherCode) {
    this.word = word;
    this.place = place;
    this.temp = temp;

    java.net.URL url = getClass().getResource("/images/weather icon.png");
    if (url == null) {
        System.out.println("weather icon.png not found in /images");
        this.icon = null;
    } else {
        this.icon = new ImageIcon(url).getImage()
                .getScaledInstance(ICON, ICON, Image.SCALE_SMOOTH);
    }

    setOpaque(false);
    ToolTipManager.sharedInstance().registerComponent(this);
}

    @Override public Dimension getPreferredSize() { return new Dimension(350, HEIGHT); }
    @Override public Dimension getMinimumSize() { return new Dimension(0, HEIGHT); }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        FontRenderContext frc = g2.getFontRenderContext();
        int right = getWidth() - RIGHT_INSET;

    if (icon != null) {
    int ix = right - ICON;                    // right edge
    int iy = (getHeight() - ICON) / 2;        // vertically centered
    g2.drawImage(icon, ix, iy, this);
}        

        Font big = UI.font(GREETING_SIZE, true, TRACKING);
        g2.setColor(UI.BLACK);
        new TextLayout("Magandang", big, frc).draw(g2, LEFT_INSET, BASE1);
        new TextLayout(word + "!", big, frc).draw(g2, LEFT_INSET, BASE2);

        drawRight(g2, frc, place, UI.font(PLACE_SIZE, true, TRACKING), right, PLACE_BASE);
        g2.setColor(UI.BLACK);
        drawRight(g2, frc, temp, UI.font(TEMP_SIZE, true, TRACKING), right, BASE2);
        g2.dispose();
    }

    /** Right-aligns by the visible edge of the letters (not the advance, which tracking shifts). */
    private static void drawRight(Graphics2D g2, FontRenderContext frc, String text, Font f, int right, float baseline) {
        TextLayout tl = new TextLayout(text, f, frc);
        Rectangle2D b = tl.getBounds();
        tl.draw(g2, (float) (right - b.getMaxX()), baseline);
    }
}
