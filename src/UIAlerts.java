import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

//ALERTS
class AlertsUI extends Screen {
    /** Sea conditions fetched for one station. */
    static class Snapshot {
        double wave = Double.NaN, temp = Double.NaN;
        ArrayList<String> warnings = new ArrayList<>();
    }

    private final DataLogger logger;
    private final AlertManager alerts;                
    private final WeatherService weather = new WeatherService();
    private final Map<String, double[]> stations = new LinkedHashMap<>(Sites.ALL);
    private final Map<String, Snapshot> cache = new HashMap<>();
    private final RevisitScheduler scheduler = new RevisitScheduler();
    private String site = "Mabini Reef";
    private String customName = null;
    private boolean loading = false;

    AlertsUI(GUIToolkit.Host host, DataLogger logger, AlertManager alerts) {
        super(new Page(), host);
        this.logger = logger; this.alerts = alerts;
        build();
    }

        // built-in sites + every location ever logged (latest coordinates win)
    private void syncStations() {
        stations.clear();
        stations.putAll(Sites.ALL);
        for (Entry e : logger.getAllEntries()) {
            String loc = e.getLocation().trim();
            boolean builtIn = false;
            for (String k : Sites.ALL.keySet()) if (k.equalsIgnoreCase(loc)) builtIn = true;
            if (!builtIn && !loc.isEmpty()) {
                stations.put(loc, new double[]{e.getLatitude(), e.getLongitude()});
            }
        }
    }

    void checkLocation(String city, double lat, double lon) {
        syncStations();
        for (String k : stations.keySet()) {
            if (k.equalsIgnoreCase(city.trim())) { site = k; break; }
        }
        cache.remove(site);
        fetch();
    }

    public String fetchresult(){
       String x = site;
        return x;
    } 

    @Override void refresh() {
        syncStations();
        if (!stations.containsKey(site)) site = Sites.ALL.keySet().iterator().next();
        if (!cache.containsKey(site) && !loading) fetch(); else build();
    }

    private void fetch() {
        final String name = site;
        final double[] pos = stations.get(name);
        loading = true;
        build();
        new SwingWorker<Snapshot, Void>() {
            @Override protected Snapshot doInBackground() {
                Snapshot s = new Snapshot();
                s.temp = weather.getSeaTemperature(pos[0], pos[1]);         
                s.wave = weather.getWaveHeight(pos[0], pos[1]);
                s.warnings = alerts.checkWeatherWarnings(pos[0], pos[1]);   
                return s;
            }
            @Override protected void done() {
                Snapshot s;
                try { s = get(); }
                catch (Exception ex) {
                    s = new Snapshot();
                    s.warnings.add("Weather data unavailable (no connection, or no ocean data here).");
                }
                cache.put(name, s);
                loading = false;
                build();
            }
        }.execute();
    }

    @Override void build() {
        page.removeAll();
        Snapshot s = cache.get(site);
        boolean unavailable = s != null && s.warnings.size() == 1 && s.warnings.get(0).startsWith("Weather data unavailable");
        boolean hasWarnings = s != null && !unavailable && !s.warnings.isEmpty();

        // SEA CONDITIONS CARD
        page.put(UI.heading("REVIEW ALERTS","Coastal Station",  null), 2);
        Round weatherCard = UI.card(24, Color.WHITE, 18);
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JPanel left = UI.col();
        JComboBox<String> siteBox = UI.combo(new ArrayList<>(stations.keySet()), site, 18, true,
            v -> { site = v; SwingUtilities.invokeLater(this::refresh); });
        UI.row(left, siteBox, 2);
        top.add(left, BorderLayout.WEST);
        Round refresh = new Round( 100, UI.BG);
        refresh.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        refresh.add(new Ico("refresh", 19, UI.INK));
        UI.click(refresh, () -> { if (!loading) fetch(); });
        JPanel rw = new JPanel(new GridBagLayout());
        rw.setOpaque(false);
        rw.add(refresh);
        top.add(rw, BorderLayout.EAST);
        UI.row(weatherCard, top, 0);

        String waveTxt = (s == null || Double.isNaN(s.wave)) ? "\u2014" : String.format("%.1f m", s.wave);
        String tempTxt = (s == null || Double.isNaN(s.temp)) ? "\u2014" : String.format("%.1f\u00B0C", s.temp);
        String statusTxt = loading ? "Checking" : s == null || unavailable ? "No data" : hasWarnings ? s.warnings.size() + " alert(s)" : "Calm";
        JPanel stats = new JPanel(new GridLayout(1, 3, 10, 0));
        stats.setOpaque(false);
        stats.add(stat(waveTxt, "Wave height", true));
        stats.add(stat(tempTxt, "Sea temp.", false));
        stats.add(stat(statusTxt, "Status", false));
        UI.row(weatherCard, stats, 16);


        //WARNING WEATHER BANNER
        Round banner;
        if (loading) {
            banner = new Round(14, UI.SOFT);
            banner.setLayout(new FlowLayout(FlowLayout.CENTER, 8, 11));
            banner.add(UI.label("Checking sea conditions ...", 12, true, UI.MUTE));
        } else if (unavailable || s == null) {
            banner = new Round(14, UI.REDALERT);
            banner.setLayout(new FlowLayout(FlowLayout.CENTER, 8, 11));
            banner.add(UI.label("Data unavailable (Check connection status.)", 12, true, UI.REDALERTTXT));
        } else if (hasWarnings) {
            banner = new Round(14, UI.REDALERT);
            banner.setLayout(new FlowLayout(FlowLayout.CENTER, 8, 11));
            banner.add(UI.label("Caution: sea conditions need attention", 12, true, UI.REDALERTTXT));
        } else {
            banner = new Round(14, UI.PALEGREEN);
            banner.setLayout(new FlowLayout(FlowLayout.CENTER, 8, 11));
            banner.add(new Ico("check", 17, UI.DKGREEN));
            banner.add(UI.label("Suitable for monitored field work", 12, true, UI.DKGREEN));
        }
        UI.row(weatherCard, banner, 16);
        page.put(weatherCard, 16);

        if (hasWarnings) {                                             
            for (String w : s.warnings) {
                Round chip = UI.card(14, UI.AMBERBG, 0).stroke(UI.AMBERLINE);
                chip.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
                UI.row(chip, UI.label("WARNING", 12, true, UI.AMBERTXT), 0);
                UI.row(chip, UI.wrapped(w, 12, false, UI.AMBERTXT, 285), 2);
                page.put(chip, 8);
            }
        }

        // HIGH SEVERITY ENTRIES
        List<Entry> high = new ArrayList<>();
        for (Entry e : logger.getAllEntries()) if (alerts.checkSeverity(e)) high.add(e);
        Collections.reverse(high);
        page.put(UI.heading("HIGH SEVERITY", "Automatic alerts", String.valueOf(high.size())), 20);
        if (high.isEmpty()) {
            Round empty = UI.card(20, Color.WHITE, 22);
            UI.row(empty, UI.label("No high-severity entries", 14, true, UI.INK), 0);
            UI.row(empty, UI.label("The reef watch feed is clear.", 12, false, UI.MUTE), 2);
            page.put(empty, 12);
        }
        for (Entry e : high) {
            Round card = UI.card(20, Color.WHITE, 0).stripe(UI.RED);
            card.setLayout(new BorderLayout(12, 0));
            card.setBorder(BorderFactory.createEmptyBorder(16, 32, 16, 16));
            JPanel iw = new JPanel(new GridBagLayout());
            iw.setOpaque(false);
            iw.add(new Circle(UI.RED, "!", 30));
            JPanel t = UI.col();
            UI.row(t, UI.eyebrow("CRITICAL \u00B7 " + e.getType().toUpperCase(), 9, UI.RED), 0);
            UI.row(t, UI.label(ReportService.detailsOf(e), 16, true, UI.INK), 4);
            UI.row(t, UI.wrapped(e.getSummary() + " at " + e.getLocation() + " on " + e.getDate()
                + ". \nField response recommended.", 12, false, UI.INK, 215), 4);

//LATEST
            boolean latestAtSite = true;
            for (Entry other : logger.getAllEntries()) {
                if (other.getType().equals(e.getType())
                        && other.getLocation().equalsIgnoreCase(e.getLocation())
                        && other.getId() > e.getId()) {
                    latestAtSite = false;
                    break;
                }
            }
            if (latestAtSite) {
                String sched = scheduler.getScheduleText(e.getType(), ReportService.valueOf(e), e.getDate()).trim();
                if (!sched.isEmpty()) {
                    UI.row(t, UI.wrapped(sched, 12, true, UI.RED, 215), 4);
                }
            }

            JPanel wrapIcon = new JPanel(new BorderLayout());
            wrapIcon.setOpaque(false);
            wrapIcon.add(iw, BorderLayout.NORTH);
            card.add(wrapIcon, BorderLayout.WEST);
            card.add(t, BorderLayout.CENTER);
            page.put(card, 10);
        }

                // MODERATE / LOW REVISITS
        List<Entry> revisit = new ArrayList<>();
        for (Entry e : logger.getAllEntries()) {
            if (alerts.checkSeverity(e)) continue;                                              // already in the critical section
            if (scheduler.getRevisitDays(e.getType(), ReportService.valueOf(e)) == 0) continue; // species: no revisit
            if (!isLatestAtSite(e)) continue;                                                   // newest per site and type only
            revisit.add(e);
        }
        Collections.reverse(revisit);

        if (!revisit.isEmpty()) {
            page.put(UI.heading("REVISIT SCHEDULE", "Upcoming checks", String.valueOf(revisit.size())), 20);
        }
        for (Entry e : revisit) {
            int days = scheduler.getRevisitDays(e.getType(), ReportService.valueOf(e));
            String level = days <= 21 ? "MODERATE" : "LOW";

            Round card = UI.card(20, Color.WHITE, 0);
            card.setLayout(new BorderLayout(12, 0));
            card.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 16));
            JPanel t = UI.col();
            UI.row(t, UI.eyebrow(level + " \u00B7 " + e.getType().toUpperCase(), 9, UI.INK), 0);
            UI.row(t, UI.label(ReportService.detailsOf(e), 16, true, UI.INK), 4);
            UI.row(t, UI.wrapped(e.getSummary() + " at " + e.getLocation() + " on " + e.getDate() + ".",
                12, false, UI.BLACK, 285), 4);
            String sched = scheduler.getScheduleText(e.getType(), ReportService.valueOf(e), e.getDate()).trim();
            if (!sched.isEmpty()) {
                UI.row(t, UI.wrapped(sched, 12, true, UI.INK, 285), 4);
            }
            card.add(t, BorderLayout.CENTER);
            page.put(card, 10);
        }

        page.put(UI.heading("MARINE CALENDAR", "Seasonal notices", null), 20);
        String stationName = site.endsWith(" (last entry)") ? site.substring(0, site.length() - 13) : site;
        ArrayList<String> seasonal = alerts.checkSeasonalAlerts(stationName, LocalDate.now().toString());
        if (seasonal.isEmpty()) {
            Round c = UI.card(18, Color.WHITE, 16);
            UI.row(c, UI.eyebrow("SEASON", 9, UI.INK), 0);
            UI.row(c, UI.wrapped("No seasonal alerts for this station right now.", 13, false, UI.INK, 300), 5);
            page.put(c, 12);
        }
        for (int k = 0; k < seasonal.size(); k++) {
            Round c = UI.card(18, Color.WHITE, 16);
            UI.row(c, UI.eyebrow("SEASON", 9, UI.TEAL), 0);
            UI.row(c, UI.wrapped(seasonal.get(k), 13, false, UI.INK, 300), 5);
            page.put(c, k == 0 ? 12 : 10);
        }
        Round note = UI.card(18, null, 0);
        UI.row(note, UI.eyebrow("FIELD NOTE", 10, UI.INK), 0);
        UI.row(note, UI.wrapped("Forecast data is an early indicator. Follow PAGASA and local authority guidance for official warnings.",
            12, false, UI.INK, 360), 5);
        page.put(note, 16);
        done();
    }

    private JComponent stat(String value, String label, boolean waveIcon) {
        Round r = new Round(16, UI.SOFT);
        r.setLayout(new BoxLayout(r, BoxLayout.Y_AXIS));
        r.setBorder(BorderFactory.createEmptyBorder(14, 6, 14, 6));
        JLabel v = UI.label(value, 17, true, UI.INK), l = UI.label(label, 10, false, UI.MUTE);
        v.setAlignmentX(Component.CENTER_ALIGNMENT); l.setAlignmentX(Component.CENTER_ALIGNMENT);
        r.add(v); r.add(Box.createVerticalStrut(4)); r.add(l);
        return r;
    }
        private boolean isLatestAtSite(Entry e) {
        for (Entry other : logger.getAllEntries()) {
            if (other.getType().equals(e.getType())
                    && other.getLocation().equalsIgnoreCase(e.getLocation())
                    && other.getId() > e.getId()) {
                return false;
            }
        }
        return true;
    }
}
