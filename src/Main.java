import java.awt.*;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.*;

import java.awt.image.BufferedImage;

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


public JPanel showMenu() {
    JPanel bar = new JPanel(new BorderLayout());
    bar.setBackground(Color.WHITE);

    ImageIcon rawIcon = new ImageIcon(
        getClass().getResource("/images/MariLog Header.png")
    );

    JLabel headerImg = new JLabel() {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);

            Graphics2D g2d = (Graphics2D) g.create();

            g2d.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BICUBIC
            );

            g2d.drawImage(
                rawIcon.getImage(),
                0, 0,
                getWidth(), getHeight(),
                this
            );

            g2d.dispose();
        }
    };

    headerImg.setPreferredSize(new Dimension(390, 64));

    bar.add(headerImg, BorderLayout.CENTER);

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
        else {
        String hint = new RevisitScheduler().getHintText(saved.getType(), ReportService.valueOf(saved));
        toast.show("Observation saved. " + hint, "success");
}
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
