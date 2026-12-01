import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

//HOME
class UIHome extends Screen {
    private final DataLogger logger;
    
    private static final String DEFAULT_PLACE = Sites.ALL.keySet().iterator().next();   // used until something is logged
    private static final long TEMP_STALE_MS = 10 * 60 * 1000;                          // re-fetch after 10 minutes
    private final WeatherService weather = new WeatherService();
    private double seaTemp = Double.NaN;
    private int weatherCode = -1;                                                       // WMO code, -1 = unknown
    private boolean tempLoading = false;
    private long tempFetchedAt = 0;
    private String fetchedKey = "";                                                     
    private int fetchId = 0;                                                            
    private String shownWord = UIHomeGreeting.greetingWord();

    UIHome(GUIToolkit.Host host, DataLogger logger) {
        super(new Page(), host);
        this.logger = logger;
        build();
        // flips "Araw" <-> "Gabi" while the app is open (checks once a minute)
        new javax.swing.Timer(60_000, e -> { if (!shownWord.equals(UIHomeGreeting.greetingWord())) build(); }).start();
    }

    @Override void build() {
        page.removeAll();

        // weather for the last logged place (Main calls Home.refresh() after every log), or the default station
        ArrayList<Entry> all = logger.getAllEntries();
        String place = DEFAULT_PLACE;
        double[] pos = Sites.ALL.get(DEFAULT_PLACE);
        if (!all.isEmpty()) {
            Entry last = all.get(all.size() - 1);
            place = last.getLocation();
            pos = new double[]{last.getLatitude(), last.getLongitude()};
        }
        String key = place + "|" + pos[0] + "|" + pos[1];
        if (!key.equals(fetchedKey)) {                         
            seaTemp = Double.NaN; weatherCode = -1; tempFetchedAt = 0; tempLoading = false; fetchedKey = key;
        }
        boolean fetch = !tempLoading && System.currentTimeMillis() - tempFetchedAt > TEMP_STALE_MS;
        if (fetch) tempLoading = true;

        shownWord = UIHomeGreeting.greetingWord();
        String tempText = !Double.isNaN(seaTemp) ? String.format("%.1f \u00B0C", seaTemp) : tempLoading ? "--.- \u00B0C" : "No data";
        page.put(new UIHomeGreeting(shownWord, place, tempText, weatherCode), 10);
        
        Set<String> sites = new HashSet<>();
        for (Entry e : all) sites.add(e.getLocation().toLowerCase());

        Round strip = UI.card(15, Color.WHITE, 0);
        strip.setLayout(new BorderLayout());
        strip.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        JPanel l = UI.col();
        UI.row(l, UI.eyebrow("TOTAL LOGGED", 9, UI.MUTE), 0);
        UI.row(l, UI.label(all.size() + " field observations", 15, true, UI.INK), 3);
        strip.add(l, BorderLayout.WEST);
        strip.add(UI.label(sites.size() + " coastal sites", 12, false, UI.TEAL), BorderLayout.EAST);

        //WARNING NOTIFICATIONS HERE
        /*Round alert = UI.card(15, Color.WHITE, 0);
        alert.setLayout(new BorderLayout());
        alert.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        JPanel o = UI.col();
        UI.row(o, UI.eyebrow("TOTAL LOGGED", 9, UI.MUTE), 0);
        UI.row(o, UI.label(all.size() + " field observations", 15, true, UI.INK), 3);
        alert.add(l, BorderLayout.WEST);
        alert.add(UI.label(sites.size() + " coastal sites", 12, false, UI.TEAL), BorderLayout.EAST);*/
        page.put(strip, 31);


        String[][] mods = {
            {null, "Record marine life", "Species, coral health, and coastal debris.", "coral", "Log"},
            {null, "Review alerts", "Seasonal events and sea conditions.", "turtle2", "Alerts"},
            {null, "Reports", "Filter trends and export field data.", "fish", "Reports"}};
        Color[] bgs = {new Color(0xe6ff16), new Color(0x00449a), new Color(0x132359)};
        Color[] fgs = {new Color(0x00449a),new Color(0xe6ff16), new Color(0x3B63D6)};
        for (int i = 0; i < mods.length; i++) {
            String[] m = mods[i];
            Round card = UI.card(22, Color.WHITE, 16);
            card.setLayout(new BorderLayout(14, 0));
            Round art = new Round(18, bgs[i]) {            // fixed 68 x 68 square like the Figma art tile
                @Override public Dimension getPreferredSize() { return new Dimension(68, 68); }
                @Override public Dimension getMinimumSize() { return new Dimension(68, 68); }
            };
            art.add(new Ico(m[3], m[3].equals("coral") ? 44 : 48, fgs[i]));
            JPanel aw = new JPanel(new GridBagLayout());
            aw.setOpaque(false);
            aw.add(art);
            card.add(aw, BorderLayout.WEST);
            JPanel t = UI.col();
            UI.row(t, UI.eyebrow(m[0], 9, UI.TEAL), 0);
            UI.row(t, UI.label(m[1], 16, true, UI.INK), 3);
            UI.row(t, UI.wrapped(m[2], 12, false, UI.MUTE, 165), 3);
            card.add(t, BorderLayout.CENTER);
            JPanel arrow = new JPanel(new GridBagLayout());
            arrow.setOpaque(false);
            arrow.add(new Ico("arrow", 20, UI.MUTE));
            card.add(arrow, BorderLayout.EAST);
            String target = m[4];
            UI.click(card, () -> host.go(target));
            page.put(card, i == 0 ? 12 : 14);
        }
        done();
        if (fetch) fetchWeather(pos);                        
    }

    //WEATHER (MABINI)
    private void fetchWeather(final double[] pos) {
        final int id = ++fetchId;
        new SwingWorker<double[], Void>() {
            @Override protected double[] doInBackground() {
                return new double[]{weather.getSeaTemperature(pos[0], pos[1]), -1};
            }
            @Override protected void done() {
                if (id != fetchId) return;                    
                long now = System.currentTimeMillis();
                try {
                    double[] r = get();
                    seaTemp = r[0]; weatherCode = (int) r[1];
                    tempFetchedAt = Double.isNaN(seaTemp) ? now - TEMP_STALE_MS + 60_000 : now;   
                } catch (Exception ex) { tempFetchedAt = now - TEMP_STALE_MS + 60_000; }          
                tempLoading = false;
                build();
            }
        }.execute();
    }
}
