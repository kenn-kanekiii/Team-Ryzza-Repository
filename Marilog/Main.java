// Kylle main window
import java.awt.*;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;

public class Main extends JFrame implements Gui.Host {

    private Entry lastLogged;


    static final boolean LOAD_SAMPLE_DATA = true;
    private static final int NAV_H = 68;

    private final DataLogger logger = new DataLogger();              
    private final AlertScreen alerts = new AlertScreen();            
    private final CardLayout cards = new CardLayout();
    private final JPanel body = new JPanel(cards);
    private final ToastPane toast = new ToastPane();
    private final Map<String, NavItem> nav = new LinkedHashMap<>();
    private final Map<String, Screen> screens = new LinkedHashMap<>();
    private AlertsUI alertsScreen;

    public Main() {
        super("Marilog - Citizen Science & Biodiversity Tracker");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        if (LOAD_SAMPLE_DATA) loadSampleData();

        alertsScreen = new AlertsUI(this, logger, alerts);
        screens.put("Home", new HomeScreenUI(this, logger));
        screens.put("Log", new LogScreen(this, logger));
        screens.put("Alerts", alertsScreen);
        screens.put("Reports", new ReportsUI(this, logger));
        for (Map.Entry<String, Screen> s : screens.entrySet()) body.add(s.getValue(), s.getKey());
        body.setBackground(UI.BG);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UI.BG);
        root.add(showMenu(), BorderLayout.NORTH);
        root.add(body, BorderLayout.CENTER);
        root.add(bottomNav(), BorderLayout.SOUTH);
        root.setPreferredSize(new Dimension(390, 720));
        setContentPane(root);
        setGlassPane(toast);
        toast.setVisible(true);
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
        go("Home");
    }

    private void loadSampleData() {
        LocalDate t = LocalDate.now();
        logger.logCoralHealth("Mabini Reef", 13.74, 120.90, t.minusDays(3).toString(), 68);
        logger.logSpeciesSighting("Green sea turtle", "Anilao Cove", 13.77, 120.91, t.minusDays(4).toString(), 3);
        logger.logDebris("Tingloy Coast", 13.65, 121.11, t.minusDays(6).toString(), "Fishing line", 60);
        logger.logCoralHealth("Anilao Cove", 13.77, 120.91, t.minusDays(30).toString(), 34);
    }


    public JPanel showMenu() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brand.setOpaque(false);
        Round mark = new Round(12, UI.INK);
        mark.setBorder(BorderFactory.createEmptyBorder(7, 7, 7, 7));
        mark.add(new Ico("coral", 22, UI.AQUA));
        brand.add(mark);
        JPanel names = UI.col();
        JLabel n1 = UI.label("MARILOG", 15, true, UI.INK);
        n1.setFont(UI.font(15, true, 0.07f));
        JLabel n2 = UI.label("Citizen Science & Biodiversity Tracker", 8, false, UI.MUTE);
        UI.row(names, n1, 0);
        UI.row(names, n2, 1);
        brand.add(names);
        bar.add(brand, BorderLayout.WEST);

        Round pill = new Round(99, UI.PALEGREEN);
        pill.setLayout(new FlowLayout(FlowLayout.CENTER, 6, 6));
        pill.add(new Circle(UI.GREEN, null, 7));
        JLabel st = UI.label("STATION ONLINE", 9, true, UI.DKGREEN);
        st.setFont(UI.font(9, true, 0.06f));
        pill.add(st);
        JPanel pw = new JPanel(new GridBagLayout());
        pw.setOpaque(false);
        pw.add(pill);
        bar.add(pw, BorderLayout.EAST);
        return bar;
    }

    private JPanel bottomNav() {
        JPanel bar = new JPanel(new GridLayout(1, 4));
        bar.setBackground(Color.WHITE);
        bar.setPreferredSize(new Dimension(390, NAV_H));
        bar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UI.LINE));
        String[][] items = {{"Home", "home"}, {"Log", "log"}, {"Alerts", "alert"}, {"Reports", "report"}};
        for (String[] it : items) {
            NavItem n = new NavItem(it[0], it[1], it[0], () -> go(it[0]));
            nav.put(it[0], n);
            bar.add(n);
        }
        return bar;
    }

    @Override public void go(String screen) {
        screens.get(screen).refresh();
        cards.show(body, screen);
        for (Map.Entry<String, NavItem> n : nav.entrySet()) { n.getValue().active = n.getKey().equals(screen); n.getValue().repaint(); }
        updateBadge();
    }

    @Override public void toast(String text, String kind) { toast.show(text, kind); }

    @Override public void entryLogged(Entry saved) {
        lastLogged = saved;
        Alert a = alerts.triggerAlert(saved);                                         
        alertsScreen.checkLocation(saved.getLocation(), saved.getLatitude(), saved.getLongitude());   
        screens.get("Reports").refresh();
        screens.get("Home").refresh();
        updateBadge();
        if (a != null) toast.show("HIGH SEVERITY: " + a.getMessage(), "alert");
        else toast.show("Observation saved to the shared field log.", "success");
    }

    private void updateBadge() {
        int high = 0;
        for (Entry e : logger.getAllEntries()) if (alerts.checkSeverity(e)) high++;
        nav.get("Alerts").badge = high;
        nav.get("Alerts").repaint();
    }

    public static void main(String[] args) {
        System.out.println("Marilog Citizen Science & Biodiversity Tracker ready");
        SwingUtilities.invokeLater(() -> {
            try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); } catch (Exception ignored) { }
            new Main().setVisible(true);
        });
    }
}
