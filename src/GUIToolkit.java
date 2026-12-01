/*
 * KYLIE MOREN  (Member 3)  -  FRONT END (everything the user sees)
 * Contains here: Gui (with Gui.Host), Page, Screen, Sites,
 *           and the design toolkit: UI, Round, Icons, Ico, Circle, RangeBar, MiniBar, NavItem, WrapText, SvgPath, BarChart, ToastPane
 * The four screens live in their own files: HomeScreenUI.java, LogScreen.java, AlertsScreen.java, ReportsUI.java
 * (Gui.java compiles them through the Gui.new...() methods below).
 * No report logic here - the screens call ReportService (ReportService.java), DataLogger and AlertScreen.
 */
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicComboBoxUI;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.font.TextAttribute;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * FRONT END holder class. Host (the messages screens can send to the main window) lives inside it
 * as Gui.Host, so that Java loads this whole file as soon as Main mentions "Gui".
 */
public class GUIToolkit {

    /** What a screen can ask the main window to do. */
    interface Host {
        void toast(String text, String kind);       // kind: "success", "alert" or "error"
        void entryLogged(Entry saved);              // Log screen -> main window (fires alerts, refreshes screens)
        void go(String screen);                     // "Home", "Log", "Alerts" or "Reports"
    }

    // ---- Factory methods: these reference each screen file, so compiling Gui.java compiles them all ----
    static UIHome newHome(Host host, DataLogger logger) { return new UIHome(host, logger); }
    static UILog newLog(Host host, DataLogger logger) { return new UILog(host, logger); }
    static AlertsUI newAlerts(Host host, DataLogger logger, AlertManager alerts) { return new AlertsUI(host, logger, alerts); }
    static ReportsUI newReports(Host host, DataLogger logger) { return new ReportsUI(host, logger); }
}

/** Vertical content column (390 wide, 20px padding) that follows the scroll viewport's width. */
class Page extends JPanel implements Scrollable {
    Page() {
        super(new GridBagLayout());
        setBackground(UI.BG);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 24, 20));
    }
    Page put(Component c, int gap) { UI.row(this, c, gap); return this; }
    void finish() {                                  // spacer so content stays at the top
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridy = getComponentCount(); g.weighty = 1; g.fill = GridBagConstraints.VERTICAL;
        add(Box.createGlue(), g);
    }
    public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
    public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 24; }
    public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return 200; }
    public boolean getScrollableTracksViewportWidth() { return true; }
    public boolean getScrollableTracksViewportHeight() {
        Container p = getParent();
        return p instanceof JViewport && ((JViewport) p).getHeight() > getPreferredSize().height;
    }
}

/** Base for all screens: a scroll pane (scroll bar hidden, like a phone) around a Page. */
abstract class Screen extends JScrollPane {
    final Page page;
    final GUIToolkit.Host host;
    Screen(Page p, GUIToolkit.Host host) {
        super(p, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        this.page = p; this.host = host;
        setBorder(null);
        getViewport().setBackground(UI.BG);
        getVerticalScrollBar().setPreferredSize(new Dimension(0, 0));
        getVerticalScrollBar().setUnitIncrement(16);
    }
    abstract void build();
    void refresh() { build(); }
    void done() { page.finish(); page.revalidate(); page.repaint(); }

    /** Teal gradient title card used at the top of every screen. */
    static Round hero(String title, float titleSize, String text, int textWidth, Component art) {
    Round r = UI.card(28, null, 24).gradient(UI.TEAL, UI.INK);
    r.setLayout(new BorderLayout(8, 0));
    JPanel left = UI.col();
    UI.row(left, UI.wrapped(title, titleSize, true, Color.WHITE, textWidth), 0);          // gap is 0 now
    if (text != null) UI.row(left, UI.wrapped(text, 12, false, UI.PALE, textWidth), 8);
    r.add(left, BorderLayout.CENTER);
    JPanel a = new JPanel(new GridBagLayout());
    a.setOpaque(false);
    a.add(art);
    r.add(a, BorderLayout.EAST);
    return r;
}
}

/** The three reef sites used for quick-fill and for the sea-conditions station list. */
class Sites {
    static final Map<String, double[]> ALL = new LinkedHashMap<>();
    static {
        ALL.put("Mabini Reef", new double[]{13.74, 120.90});
        ALL.put("Anilao Cove", new double[]{13.77, 120.91});
        ALL.put("Tingloy Coast", new double[]{13.65, 121.11});
    }
}

// ===================================================================
// CODE BY: KYLIE MOREN (Member 3)
// GUI toolkit: colours, fonts, rounded cards, icons and the marine illustrations (recreates the Figma look)
// ===================================================================
/** Colours, fonts and small builders shared by every screen (same values as the Figma file). */
final class UI {
    static final Color INK = new Color(0x1D4380), TEAL = new Color(0x0F7C87), AQUA = new Color(0x79a2d9),
        CORAL = new Color(0x00449a), BG = new Color(0xdfe6fe), MUTE = new Color(0x79a2d9),
        LINE = new Color(0xc2cfff), FOAM = new Color(0xD4EAFF), SOFT = new Color(0xF2F9F9),
        FIELD = new Color(0xF5FAFA), TRACK = new Color(0xD9ECEC), RED = new Color(0xE5484D),
        GREEN = new Color(0x1FB36B), DKGREEN = new Color(0x127A49), PALEGREEN = new Color(0xE3F6EC),
        AMBER = new Color(0xE0A100), AMBERBG = new Color(0xFFF4DE), AMBERLINE = new Color(0xF2D79C),
        AMBERTXT = new Color(0x8A5A00), SAND = new Color(0xFFF0D6), PALE = new Color(0xCFEFF0), PALE2 = new Color(0x9FD8DB),
        REDALERT = new Color (0xf6e6e4), REDALERTTXT = new Color (0x801515), WHITE = new Color (0xf4f6fa), BLACK = new Color (0X1f1f1f), LEMON = new Color (0xc8eb74); 

    /** Inter if it is installed (the Figma font), otherwise the nearest system font. */
    static final String FAMILY = "Montserrat";

    static Font font(float size, boolean bold) {
        return new Font("Montserrat", bold ? Font.BOLD : Font.PLAIN, 12).deriveFont(size);
    }

    /** Font with letter-spacing (tracking in em) - used for the small uppercase eyebrow labels. */
    static Font font(float size, boolean bold, float tracking) {
        Map<TextAttribute, Object> m = new HashMap<>();
        m.put(TextAttribute.TRACKING, tracking);
        return font(size, bold).deriveFont(m);
    }

    static JLabel label(String text, float size, boolean bold, Color c) {
        JLabel l = new JLabel(text);
        l.setFont(font(size, bold));
        l.setForeground(c);
        return l;
    }

    static JLabel eyebrow(String text, float size, Color c) {
        JLabel l = new JLabel(text);
        l.setFont(font(size, true, 0.1f));
        l.setForeground(c);
        return l;
    }

    /** Text that wraps at a fixed pixel width (use \n for a forced line break). */
    static JComponent wrapped(String text, float size, boolean bold, Color c, int width) {
        return new WrapText(text, font(size, bold), c, width);
    }

    /** Vertical stacking helper: adds c as the next row, stretched to full width, with a gap above it. */
    static void row(Container p, Component c, int gap) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0; g.gridy = p.getComponentCount(); g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.NORTHWEST;
        g.insets = new Insets(gap, 0, 0, 0);
        p.add(c, g);
    }

    static JPanel col() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        return p;
    }

static JComponent iconBox(String name, int size, Color c) {
    JPanel p = new JPanel(new GridBagLayout());
    p.setOpaque(false);
    Dimension d = new Dimension(size, size);
    p.setPreferredSize(d); p.setMinimumSize(d); p.setMaximumSize(d);
    p.add(new Ico(name, size, c));
    return p;
}

    static Round card(int radius, Color fill, int pad) {
        Round r = new Round(radius, fill);
        r.setBorder(BorderFactory.createEmptyBorder(10, pad, pad, pad));
        return r;
    }

    static void click(JComponent c, Runnable action) {
        c.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        c.addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { action.run(); }
        });
    }

    static void onChange(JTextField f, Runnable r) {
        f.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { r.run(); }
            public void removeUpdate(DocumentEvent e) { r.run(); }
            public void changedUpdate(DocumentEvent e) { r.run(); }
        });
    }

    /** Section heading: small grey eyebrow + big title, optional pill on the right. */
    static JPanel heading(String eyebrow, String title, String pill) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        JPanel left = col();
        row(left, eyebrow(eyebrow, 12, INK), 0);
        row(left, label(title, 20, true, INK), 3);
        p.add(left, BorderLayout.WEST);
        if (pill != null) {
            Round r = new Round(15, SOFT);
            r.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
            r.add(eyebrow(pill, 12, INK));
            JPanel wrap = new JPanel(new GridBagLayout());
            wrap.setOpaque(false);
            wrap.add(r);
            p.add(wrap, BorderLayout.EAST);
        }
        return p;
    }
public static void wrapLines(JPanel target, int size, Color color, int gap, String... lines) {
    for (String line : lines) {
        JTextArea area = new JTextArea(line);
        area.setFont(new Font("Montserrat", Font.PLAIN, size));
        area.setForeground(color);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setEditable(false);
        area.setFocusable(false);
        area.setOpaque(false);
        area.setBorder(null);
        area.setAlignmentX(Component.LEFT_ALIGNMENT);
        UI.row(target, area, gap);
    }
}

    static Round button(String text, String icon, int vpad, int radius, Runnable action) {
        Round b = new Round(radius, INK);
        b.setLayout(new FlowLayout(FlowLayout.CENTER, 8, vpad));
        b.add(label(text, 15, true, Color.WHITE));
        if (icon != null) b.add(new Ico(icon, 18, Color.WHITE));
        click(b, action);
        return b;
    }

    /** Small label above + rounded input box (the "field" style from the Figma form). */
    static JPanel field(String label, JComponent inner, String icon, Color boxFill) {
        JPanel col = col();
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        if (icon != null) head.add(new Ico(icon, 16, MUTE), BorderLayout.EAST);
        row(col, head, 0);
        Round box = new Round(14, boxFill).stroke(LINE);
        box.setLayout(new BorderLayout());
        box.setBorder(BorderFactory.createEmptyBorder(0, 14, 5, 10));
        box.add(inner, BorderLayout.CENTER);
        row(col, box, 6);
        return col;
    }

    /** Flat dropdown (no native look) that sits inside a field box. */
    static JComboBox<String> combo(List<String> items, String selected, float size, boolean bold, Consumer<String> onPick) {
        JComboBox<String> c = new JComboBox<>(items.toArray(new String[0]));
        c.setSelectedItem(selected);
        c.setFont(font(size, bold));
        c.setForeground(INK);
        c.setOpaque(false);
        c.setBorder(null);
        c.setFocusable(false);
        c.setUI(new BasicComboBoxUI() {
            @Override protected JButton createArrowButton() {
                JButton b = new JButton() {
                    @Override protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        g2.setColor(MUTE);
                        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        int cx = getWidth() / 2, cy = getHeight() / 2;
                        g2.draw(new Line2D.Double(cx - 4, cy - 2, cx, cy + 2));
                        g2.draw(new Line2D.Double(cx, cy + 2, cx + 4, cy - 2));
                        g2.dispose();
                    }
                };
                b.setPreferredSize(new Dimension(22, 20));
                b.setBorder(null); b.setContentAreaFilled(false); b.setFocusable(false);
                return b;
            }
            @Override public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) { }
        });
        c.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                                    boolean sel, boolean focus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, sel, focus);
                l.setFont(font(size, bold));
                l.setBorder(BorderFactory.createEmptyBorder(5, index < 0 ? 0 : 10, 5, 10));
                if (index < 0) { l.setOpaque(false); l.setForeground(INK); }
                else if (sel) { l.setBackground(FOAM); l.setForeground(INK); }
                return l;
            }
        });
        c.addActionListener(e -> onPick.accept((String) c.getSelectedItem()));
        return c;
    }

    static final Map<String, Color[]> TYPE_COLORS = new HashMap<>();
    static {
        TYPE_COLORS.put("coral", new Color[]{new Color(0xe6ff16), CORAL});
        TYPE_COLORS.put("species", new Color[]{new Color(0xe6ff16), CORAL});
        TYPE_COLORS.put("debris", new Color[]{new Color(0xe6ff16), CORAL});
    }

    static String typeIcon(String type) {
        return type.equals("coral") ? "coral" : type.equals("species") ? "turtle3" : "wave";
    }

    /** One logged observation: coloured badge, title + subtitle, value + unit (reads Gene's Entry objects). */
    static Round entryRow(Entry e, boolean dateFirst) {
        Round r = card(18, Color.WHITE, 14);
        r.setLayout(new BorderLayout(12, 0));
        Color[] tc = TYPE_COLORS.get(e.getType());
        Round badge = new Round(14, tc[0]);
        badge.setBorder(BorderFactory.createEmptyBorder(9, 9, 9, 9));
        badge.add(new Ico(typeIcon(e.getType()), 22, tc[1]));
        JPanel bw = new JPanel(new GridBagLayout());
        bw.setOpaque(false);
        bw.add(badge);
        r.add(bw, BorderLayout.WEST);

        JPanel mid = col();
        row(mid, label(ReportService.detailsOf(e), 14, true, INK), 0);
        String sub = dateFirst ? e.getDate() + " \u00B7 " + e.getLocation() : e.getLocation() + " \u00B7 " + e.getDate();
        row(mid, label(sub, 11, false, MUTE), 2);
        r.add(mid, BorderLayout.CENTER);

        JPanel right = new JPanel(new GridLayout(2, 1));
        right.setOpaque(false);
        JLabel val = label(ReportService.num(ReportService.valueOf(e)), 17, true, INK);
        JLabel unit = label(ReportService.unitOf(e), 10, false, MUTE);
        val.setHorizontalAlignment(SwingConstants.RIGHT);
        unit.setHorizontalAlignment(SwingConstants.RIGHT);
        right.add(val); right.add(unit);
        r.add(right, BorderLayout.EAST);
        return r;
    }

    /** Plain text input (no border) that reports every change to the callback. */
    static JTextField textField(String text, Consumer<String> cb) { return textField(text, null, cb); }

    /** Same, with a grey hint shown while the box is empty (e.g. "All dates"). */
    static JTextField textField(String text, String hint, Consumer<String> cb) {
        JTextField f = new JTextField(text) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (hint != null && getText().isEmpty()) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    g2.setColor(new Color(0xA9C0C2));
                    g2.setFont(getFont());
                    g2.drawString(hint, getInsets().left, (getHeight() - g2.getFontMetrics().getHeight()) / 2 + g2.getFontMetrics().getAscent());
                    g2.dispose();
                }
            }
        };
        f.setFont(font(14, false));
        f.setForeground(INK);
        f.setCaretColor(INK);
        f.setOpaque(false);
        f.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
        onChange(f, () -> cb.accept(f.getText()));
        return f;
    }

    /** Small pill button ("Mabini Reef", "Severe 85%", ...). */
    static Round chip(String text, boolean active, Runnable action) {
        Round c = new Round(10, active ? INK : SOFT);
        c.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        c.add(label(text, 11, true, active ? Color.WHITE : INK));
        click(c, action);
        return c;
    }

    static JPanel chipRow() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        p.setOpaque(false);
        return p;
    }
}

/** Rounded panel with optional border, vertical gradient and left severity stripe. */
class Round extends JPanel {
    private final int radius;
    private Color fill, stroke, c1, c2, stripe;

    Round(int radius, Color fill) {
        this.radius = radius; this.fill = fill;
        setOpaque(false);
        setLayout(new GridBagLayout());
    }
    Round stroke(Color c) { stroke = c; return this; }
    Round gradient(Color top, Color bottom) { c1 = top; c2 = bottom; return this; }
    Round stripe(Color c) { stripe = c; return this; }
    Round fillColor(Color c) { fill = c; repaint(); return this; }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        if (c1 != null) g2.setPaint(new GradientPaint(0, 0, c1, 0, h, c2));
        else if (fill != null) g2.setColor(fill);
        if (c1 != null || fill != null) g2.fill(new RoundRectangle2D.Double(0, 0, w, h, radius * 2, radius * 2));
        if (stroke != null) {
            g2.setColor(stroke);
            g2.draw(new RoundRectangle2D.Double(0.5, 0.5, w - 1, h - 1, radius * 2, radius * 2));
        }
        if (stripe != null) {
            g2.setColor(stripe);
            g2.fill(new RoundRectangle2D.Double(16, 16, 4, h - 32, 4, 4));
        }
        g2.dispose();
    }
}

/** Component that draws an icon or illustration from Icons. */
class Ico extends JComponent {
    private final String name;
    private Color color;
    private final int w, h;

    Ico(String name, int width, Color color) {
        this.name = name; this.color = color; this.w = width;
        this.h = Icons.isArt(name) ? (int) Math.round(width * Icons.aspect(name)) : width;
        setOpaque(false);
        setPreferredSize(new Dimension(w, h));
        setMinimumSize(new Dimension(w, h));
        setMaximumSize(new Dimension(w, h));
    }
    void setColor(Color c) { color = c; repaint(); }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        if (Icons.isArt(name)) Icons.art(g2, name, w, color); else Icons.line(g2, name, w, color);
        g2.dispose();
    }
}

/** Filled circle, optionally with a centred character (the red "!" badge, the green status dot). */
class Circle extends JComponent {
    private final Color color; private final String text; private final int d;
    Circle(Color color, String text, int d) {
        this.color = color; this.text = text; this.d = d;
        setOpaque(false); setPreferredSize(new Dimension(d, d)); setMinimumSize(new Dimension(d, d));
    }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setColor(color); g2.fill(new Ellipse2D.Double(0, 0, d, d));
        if (text != null) {
            g2.setColor(Color.WHITE); g2.setFont(UI.font(d * 0.5f, true));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(text, (d - fm.stringWidth(text)) / 2f, (d - fm.getHeight()) / 2f + fm.getAscent());
        }
        g2.dispose();
    }
}

/** Gradient slider (aqua -> coral) used for bleaching level / count. */
class RangeBar extends JComponent {
    private final int min, max; private int value;
    private final Consumer<Integer> onChange;

    RangeBar(int min, int max, int value, Consumer<Integer> onChange) {
        this.min = min; this.max = max; this.value = value; this.onChange = onChange;
        setPreferredSize(new Dimension(100, 24));
        setMinimumSize(new Dimension(100, 24));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        MouseAdapter m = new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { set(e.getX()); }
            @Override public void mouseDragged(MouseEvent e) { set(e.getX()); }
        };
        addMouseListener(m); addMouseMotionListener(m);
    }
    private void set(int x) {
        double f = Math.max(0, Math.min(1, (x - 10.0) / Math.max(1, getWidth() - 20)));
        value = (int) Math.round(min + f * (max - min));
        onChange.accept(value);
        repaint();
    }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth(), cy = getHeight() / 2;
        g2.setColor(UI.TRACK);
        g2.fill(new RoundRectangle2D.Double(0, cy - 5, w, 10, 10, 10));
        double fx = 10 + (w - 20) * (value - min) / (double) (max - min);
        g2.setPaint(new GradientPaint(0, 0, UI.LEMON, w, 0, UI.INK));
        g2.fill(new RoundRectangle2D.Double(0, cy - 5, Math.max(10, fx), 10, 10, 10));
        g2.setColor(Color.WHITE); g2.fill(new Ellipse2D.Double(fx - 9, cy - 9, 18, 18));
        g2.setColor(UI.INK); g2.setStroke(new BasicStroke(2f));
        g2.draw(new Ellipse2D.Double(fx - 8, cy - 8, 16, 16));
        g2.dispose();
    }
}

/** Thin coral progress bar inside the "Avg. bleaching" card. */
class MiniBar extends JComponent {
    private final double fraction;
    MiniBar(double fraction) { this.fraction = fraction; setPreferredSize(new Dimension(100, 8)); setMinimumSize(new Dimension(100, 8)); }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(UI.TRACK); g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), 8, 8, 8));
        g2.setColor(UI.CORAL); g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() * Math.min(1, fraction), 8, 8, 8));
        g2.dispose();
    }
}

/** One bottom-navigation tab: icon in a pill (active = foam), label, optional red count badge. */
class NavItem extends JComponent {
    final String key; private final String icon, label; boolean active; int badge;
    NavItem(String key, String icon, String label, Runnable onClick) {
        this.key = key; this.icon = icon; this.label = label;
        setPreferredSize(new Dimension(90, 68));
        UI.click(this, onClick);
    }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        int w = getWidth(), cx = w / 2;
        Color c = active ? UI.INK : UI.MUTE;
        if (active) { g2.setColor(UI.FOAM); g2.fill(new RoundRectangle2D.Double(cx - 28, 6, 56, 32, 32, 32)); }
        g2.translate(cx - 11, 11);
        Icons.line(g2, icon, 22, c);
        g2.translate(-(cx - 11), -11);
        g2.setFont(UI.font(11, active));
        g2.setColor(c);
        g2.drawString(label, cx - g2.getFontMetrics().stringWidth(label) / 2f, 56);
        if (badge > 0) {
            g2.setColor(UI.CORAL); g2.fill(new Ellipse2D.Double(cx + 6, 3, 16, 16));
            g2.setColor(Color.WHITE); g2.setFont(UI.font(9, true));
            String t = String.valueOf(badge);
            g2.drawString(t, cx + 14 - g2.getFontMetrics().stringWidth(t) / 2f, 15);
        }
        g2.dispose();
    }
}

/** Text that wraps at a fixed pixel width (lines are worked out once, so painting never clips). */
class WrapText extends JComponent {
    private final List<String> lines = new ArrayList<>();
    private final Font font;
    private final Color color;
    private final int lineH, ascent, width;

    WrapText(String text, Font font, Color color, int maxWidth) {
        this.font = font; this.color = color; this.width = maxWidth;
        Graphics2D g = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB).createGraphics();
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        FontMetrics fm = g.getFontMetrics(font);
        lineH = fm.getHeight() + 2;
        ascent = fm.getAscent();
        for (String para : text.split("\n")) {
            StringBuilder cur = new StringBuilder();
            for (String word : para.split(" ")) {
                if (cur.length() > 0 && fm.stringWidth(cur + " " + word) > maxWidth - 6) {
                    lines.add(cur.toString());
                    cur = new StringBuilder();
                }
                if (cur.length() > 0) cur.append(' ');
                cur.append(word);
            }
            lines.add(cur.toString());
        }
        g.dispose();
        Dimension d = new Dimension(maxWidth, lines.size() * lineH);
        setPreferredSize(d);
        setMinimumSize(d);
        setOpaque(false);
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        g2.setFont(font);
        g2.setColor(color);
        for (int i = 0; i < lines.size(); i++) g2.drawString(lines.get(i), 0, ascent + i * lineH);
        g2.dispose();
    }
}

/** Reads the SVG path data copied from the Figma illustrations (M L H V C Z, absolute + relative). */
final class SvgPath {
    static Path2D.Double parse(String d) {
        Path2D.Double p = new Path2D.Double();
        Matcher m = Pattern.compile("[MmLlHhVvCcZz]|-?\\d*\\.?\\d+").matcher(d);
        List<String> t = new ArrayList<>();
        while (m.find()) t.add(m.group());
        int i = 0;
        char cmd = 'M';
        double cx = 0, cy = 0, sx = 0, sy = 0;
        while (i < t.size()) {
            String s = t.get(i);
            if (Character.isLetter(s.charAt(0))) {
                cmd = s.charAt(0);
                i++;
                if (cmd == 'Z' || cmd == 'z') { p.closePath(); cx = sx; cy = sy; }
                continue;
            }
            boolean rel = Character.isLowerCase(cmd);
            double ox = rel ? cx : 0, oy = rel ? cy : 0;
            char c = Character.toUpperCase(cmd);
            if (c == 'M') {
                cx = ox + n(t, i++); cy = oy + n(t, i++);
                p.moveTo(cx, cy); sx = cx; sy = cy;
                cmd = rel ? 'l' : 'L';
            } else if (c == 'L') {
                cx = ox + n(t, i++); cy = oy + n(t, i++); p.lineTo(cx, cy);
            } else if (c == 'H') {
                cx = ox + n(t, i++); p.lineTo(cx, cy);
            } else if (c == 'V') {
                cy = oy + n(t, i++); p.lineTo(cx, cy);
            } else if (c == 'C') {
                double x1 = ox + n(t, i++), y1 = oy + n(t, i++), x2 = ox + n(t, i++), y2 = oy + n(t, i++);
                cx = ox + n(t, i++); cy = oy + n(t, i++);
                p.curveTo(x1, y1, x2, y2, cx, cy);
            } else {
                i++;
            }
        }
        return p;
    }
    private static double n(List<String> t, int i) { return Double.parseDouble(t.get(i)); }
}

/** All icons and marine illustrations, drawn with Java2D (same shapes as the Figma vectors). */
final class Icons {
    private static final Path2D CORAL_A = SvgPath.parse("M47 92V59c0-8-8-12-13-19-4-5-5-11-2-17 8 4 12 11 12 19l3 3V18c0-5 3-10 8-13 4 6 4 13 0 19v20l5-5c0-10 4-18 13-23 3 9 0 18-8 25l-10 12v39H47Z");
    private static final Path2D CORAL_B = SvgPath.parse("M48 67 31 55c-8-4-16-3-22 2 6 7 14 9 23 5l16 13V67Zm7 1 12-11c8-5 16-4 23 0-5 8-14 10-22 6L55 77v-9Z");
    private static final Path2D TURTLE_BODY = SvgPath.parse("M89 151c-6-1-7-2-7-4c1-2 8-7 17-11c5-3 6-5 4-8c0-1-1-1-1-2c-1-1-1-1-2-1c-9 2-25-1-38-6l-3-1l-2 2c-7 6-21 9-31 7c-7-2-3-7 10-13c4-2 5-3 5-5c0-1 0-1-3-3c-7-5-12-12-16-19c-1-3-1-3-2-3c-8 0-19-3-20-6c-1-3 1-4 18-9c2 0 3 0 3-1c2-7 9-16 16-21c5-4 5-7-1-10c-10-6-16-11-13-12c8-6 30-1 36 8c0 0 0 0 4-1c12-5 25-7 36-6c2 0 2 0 3-1c3-4 2-6-4-9c-11-6-18-11-16-13c5-4 23-4 33 1c12 6 18 21 13 33c-1 2-1 2 1 4c5 5 9 11 11 17c1 2 1 2 2 2c5 1 9 1 12 0c6-2 6-2 8-2c16-1 24 20 13 32c-5 5-12 6-19 2c-7-3-15-2-16 2c-3 6-6 12-11 16c-2 3-3 3-2 3c1 0 3 6 3 10c1 19-19 32-41 28Z");     // flippers, head, tail
    private static final Path2D TURTLE_CELLS = SvgPath.parse("M90 115c0-1 0-1 0-8l0-7l8-5c4-2 7-4 8-4c0 0 14 13 14 13c0 1-7 5-10 7c-6 3-16 5-20 4ZM81 113c-8-2-23-8-27-11c-1 0 0-1 7-6l7-5l7 4c5 3 8 5 8 5c0 0 0 3 0 7l0 7l-2-1ZM117 92l-8-7l0-9l0-10l8-5c5-4 8-6 8-6c1 0 3 3 4 6c5 11 4 25-3 36c-2 3-1 3-9-5ZM46 97c-17-13-19-25-6-38c2-2 9-7 9-7c0 0 4 4 8 7l7 7l0 10l0 9l-2 2c-1 1-5 4-8 7c-3 2-6 4-6 4c-1 0-1 0-2-1ZM79 90l-8-5l0-9l0-9l8-5c4-2 8-4 8-4c0 0 4 2 8 4l8 4l0 10l0 9l-8 5c-5 2-8 4-8 4c0 0-4-2-8-4ZM61 55c-7-7-7-6-3-8c7-3 14-6 20-8c6-1 6-2 5 6l0 7l-7 4c-4 3-8 5-8 5c0 0-3-3-7-6ZM98 56l-8-4l0-7l0-7l2-1c9 0 20 4 27 10c3 2 3 2 0 4c-2 1-5 4-8 6c-6 5-4 5-13-1Z");
    private static final Path2D FISH_A = SvgPath.parse("M24 25c18-14 40-12 54 2-14 16-36 17-54 3L9 39l2-24 13 10Z");
    private static final Path2D FISH_B = SvgPath.parse("M93 59c16-13 36-11 49 2-13 14-33 16-49 3l-13 8 2-21 11 8Z");
    private static final Path2D FISH_C = SvgPath.parse("M112 20c11-9 25-7 34 2-9 10-23 11-34 2l-9 6 1-15 8 5Z");

    
    static boolean isArt(String n) { return n.equals("coral") || n.equals("turtle") || n.equals("turtle2") || n.equals("turtle3") || n.equals("fish"); }
    static double aspect(String n) { return n.equals("turtle") ? 152.0 / 180 :  n.equals("turtle2") ?  152.0 / 180 : n.equals("turtle3") ? 145.0 / 170 : n.equals("fish") ? 90.0 / 170 : 1.0; }

    /** Filled illustration scaled to the given width. */
    static void art(Graphics2D g, String name, double w, Color c) {
        AffineTransform old = g.getTransform();
        if (name.equals("coral")) {
            g.scale(w / 100, w / 100); g.setColor(c); g.fill(CORAL_A); g.fill(CORAL_B);
        } else if (name.equals("turtle")) {
            g.scale(w / 180, w / 180);
            g.setColor(new Color(0x4A, 0x82, 0xC4)); g.fill(TURTLE_BODY);
            g.setColor(new Color(0xA6, 0xD2, 0xFF)); g.fill(TURTLE_CELLS);
        } else if (name.equals("turtle2")) {
            g.scale(w / 200, w / 200);
            g.setColor(c); g.fill(TURTLE_BODY);
        }
        else if (name.equals("turtle3")) {
            g.scale(w / 190, w / 190);
           g.setColor(c); g.fill(TURTLE_BODY);
        }else {
            g.scale(w / 170, w / 170);
            g.setColor(new Color(0xf4f6fa)); g.fill(FISH_A);
            g.setColor(new Color(0xf4f6fa)); g.fill(FISH_B);
            g.setColor(new Color(0xbdd3ff)); g.fill(FISH_C);
        }
        g.setTransform(old);
    }

    /** Line icon on a 24x24 grid scaled to `size` (1.8 stroke, round caps - like the Figma icons). */
    static void line(Graphics2D g, String name, double size, Color c) {
        AffineTransform old = g.getTransform();
        Stroke oldS = g.getStroke();
        g.scale(size / 24.0, size / 24.0);
        g.setColor(c);
        g.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D.Double p = new Path2D.Double();
        switch (name) {
            case "home":
                p.moveTo(3, 11); p.lineTo(12, 3); p.lineTo(21, 11);
                p.moveTo(5, 10); p.lineTo(5, 20); p.lineTo(19, 20); p.lineTo(19, 10);
                p.moveTo(9, 20); p.lineTo(9, 14); p.lineTo(15, 14); p.lineTo(15, 20);
                g.draw(p);
                break;
            case "log":
                p.moveTo(12, 20); p.lineTo(21, 20);
                p.moveTo(5, 15); p.lineTo(16.5, 3.5); p.quadTo(18, 2, 19.5, 3.5); p.quadTo(21, 5, 19.5, 6.5);
                p.lineTo(8, 18); p.lineTo(4, 19); p.closePath();
                g.draw(p);
                break;
            case "alert":
                p.append(new Arc2D.Double(6, 2, 12, 12, 0, 180, Arc2D.OPEN), false);
                p.curveTo(6, 15, 3, 15, 3, 17); p.lineTo(21, 17); p.curveTo(21, 15, 18, 15, 18, 8);
                p.moveTo(10, 21); p.lineTo(14, 21);
                g.draw(p);
                break;
            case "report":
                p.moveTo(4, 19); p.lineTo(4, 9); p.moveTo(10, 19); p.lineTo(10, 5);
                p.moveTo(16, 19); p.lineTo(16, 12); p.moveTo(22, 19); p.lineTo(22, 3);
                g.draw(p);
                break;
            case "pin":
                p.moveTo(20, 10); p.curveTo(20, 15, 12, 21, 12, 21); p.curveTo(12, 21, 4, 15, 4, 10);
                p.append(new Arc2D.Double(4, 2, 16, 16, 180, -180, Arc2D.OPEN), true);
                g.draw(p); g.draw(new Ellipse2D.Double(9.5, 7.5, 5, 5));
                break;
            case "calendar":
                g.draw(new RoundRectangle2D.Double(3, 5, 18, 16, 4, 4));
                p.moveTo(16, 3); p.lineTo(16, 7); p.moveTo(8, 3); p.lineTo(8, 7); p.moveTo(3, 10); p.lineTo(21, 10);
                g.draw(p);
                break;
            case "wave":
                for (double base : new double[]{7, 14}) {
                    Path2D.Double w = new Path2D.Double();
                    for (double x = 3; x <= 21.01; x += 0.5) {
                        double y = base + Math.sin((x - 3) * Math.PI / 4);
                        if (x == 3) w.moveTo(x, y); else w.lineTo(x, y);
                    }
                    g.draw(w);
                }
                break;
            case "arrow":
                p.moveTo(9, 18); p.lineTo(15, 12); p.lineTo(9, 6); g.draw(p);
                break;
            case "check":
                p.moveTo(5, 12); p.lineTo(9, 16); p.lineTo(19, 6); g.draw(p);
                break;
            case "download":
                p.moveTo(12, 3); p.lineTo(12, 15); p.moveTo(7, 10); p.lineTo(12, 15); p.lineTo(17, 10);
                p.moveTo(5, 21); p.lineTo(19, 21);
                g.draw(p);
                break;
            case "refresh":
                g.draw(new Arc2D.Double(4, 4, 16, 16, 30, 300, Arc2D.OPEN));
                p.moveTo(19, 3.5); p.lineTo(19, 8); p.lineTo(14.5, 8);
                g.draw(p);
                break;
            default:
                break;
        }
        g.setStroke(oldS);
        g.setTransform(old);
    }
}

/** "Bleaching over time" bars: one bar per coral entry (Gene's CoralEntry), coral colour when high severity. */
class BarChart extends JComponent {
    private final List<CoralEntry> coral = new ArrayList<>();
    BarChart(List<Entry> entries) {
        for (Entry e : entries) if (e instanceof CoralEntry) coral.add((CoralEntry) e);
        Collections.sort(coral, new Comparator<CoralEntry>() {
            public int compare(CoralEntry a, CoralEntry b) { return a.getDate().compareTo(b.getDate()); }
        });
        setPreferredSize(new Dimension(100, 150));
        setMinimumSize(new Dimension(100, 150));
    }
    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth(), h = getHeight();
        g2.setFont(UI.font(10, false));
        g2.setColor(UI.MUTE);
        if (coral.isEmpty()) { g2.drawString("No coral data for this filter", 0, h / 2); g2.dispose(); return; }
        int bw = 24, n = coral.size(), base = h - 22, maxH = h - 30;
        for (int i = 0; i < n; i++) {
            CoralEntry e = coral.get(i);
            int x = n == 1 ? (w - bw) / 2 : (int) Math.round(i * (w - bw) / (double) (n - 1));
            int bh = Math.max(6, (int) (maxH * Math.min(100, e.getBleachingPercent()) / 100.0));
            g2.setColor(e.isHighSeverity() ? UI.CORAL : UI.AQUA);
            g2.fill(new RoundRectangle2D.Double(x, base - bh, bw, bh, 16, 16));
            g2.setColor(UI.MUTE);
            String lbl = e.getDate().substring(5);
            g2.drawString(lbl, x + (bw - g2.getFontMetrics().stringWidth(lbl)) / 2, h - 6);
        }
        g2.dispose();
    }
}

/** Floating message at the bottom (success / critical alert / error) - drawn on the window's glass pane. */
class ToastPane extends JComponent {
    private String text;
    private Color bg = UI.INK;
    private String mark = "\u2713";
    private final javax.swing.Timer hide = new javax.swing.Timer(4200, e -> { text = null; repaint(); });
    ToastPane() { hide.setRepeats(false); setOpaque(false); }

    void show(String message, String kind) {
        text = message;
        if (kind.equals("alert")) { bg = UI.RED; mark = "!"; }
        else if (kind.equals("error")) { bg = new Color(0xB42318); mark = "\u00D7"; }
        else { bg = UI.INK; mark = "\u2713"; }
        hide.restart();
        repaint();
    }
    @Override public boolean contains(int x, int y) { return false; }      // clicks pass through

    @Override protected void paintComponent(Graphics g) {
        if (text == null) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setFont(UI.font(13, false));
        FontMetrics fm = g2.getFontMetrics();
        int w = getWidth() - 32, textW = w - 64;
        List<String> lines = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        for (String word : text.split(" ")) {
            if (cur.length() > 0 && fm.stringWidth(cur + " " + word) > textW) { lines.add(cur.toString()); cur = new StringBuilder(); }
            if (cur.length() > 0) cur.append(' ');
            cur.append(word);
        }
        lines.add(cur.toString());
        int h = 28 + lines.size() * 18, x = 16, y = getHeight() - 68 - h - 12;
        g2.setColor(new Color(0, 0, 0, 40)); g2.fill(new RoundRectangle2D.Double(x, y + 3, w, h, 36, 36));
        g2.setColor(bg); g2.fill(new RoundRectangle2D.Double(x, y, w, h, 36, 36));
        g2.setColor(Color.WHITE); g2.setFont(UI.font(14, true));
        g2.setFont(UI.font(13, true));
        for (int i = 0; i < lines.size(); i++) g2.drawString(lines.get(i), x + 22, y + 28 + i * 18);
        g2.dispose();
    }
}
