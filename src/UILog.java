import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

//LOG
class UILog extends Screen {
    private static final String OTHER = "Other (type below)";
    private static final List<String> SPECIES = Arrays.asList("Green sea turtle", "Whale shark", "Clownfish", "Giant clam", "Blue-spotted ray", OTHER);
    private static final List<String> DEBRIS = Arrays.asList("Fishing line", "Plastic fragments", "Glass", "Oil / chemical", "Discarded net", OTHER);

    private String customSpecies = "", customDebris = "";
    private final DataLogger logger;
    private String type = "coral";
    private final RevisitScheduler scheduler = new RevisitScheduler();
    private String city = "", latText = "", lonText = "";
    private String dateText = LocalDate.now().toString();
    private String species = SPECIES.get(0), debris = DEBRIS.get(0);
    private int value = 5;

    UILog(GUIToolkit.Host host, DataLogger logger) { super(new Page(), host); this.logger = logger; build(); }

    private static int defaultValue(String t) { return t.equals("coral") ? 5 : t.equals("species") ? 1 : 10; }

    @Override void build() {
        page.removeAll();
        if (type.equals("coral")){
                page.put(UI.heading("NEW OBSERVATION", "Choose a log type", "01 / 03"), 16);
            }
        if (type.equals("species")){
                page.put(UI.heading("NEW OBSERVATION", "Choose a log type", "02 / 03"), 16);
            }       
        if (type.equals("debris")){
                page.put(UI.heading("NEW OBSERVATION", "Choose a log type", "03 / 03"), 16);
            }    
            
        JPanel picker = new JPanel(new GridLayout(1, 3, 10, 0));
        picker.setOpaque(false);
        String[][] types = {{"coral", "Coral", null}, {"species", "Species", null}, {"debris", "Debris", null}};
        for (String[] t : types) {
            boolean on = type.equals(t[0]);
            Round c = new Round(18, on ? UI.INK : UI.WHITE);
            c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
            c.setBorder(BorderFactory.createEmptyBorder(14, 8, 14, 8));
            JComponent ico = UI.iconBox(UI.typeIcon(t[0]), 26, on ? UI.LEMON : UI.TYPE_COLORS.get(t[0])[1]);
            JLabel name = UI.label(t[1], 14, true, on ? UI.WHITE : UI.INK);
            JLabel sub = UI.label(t[2], 10, false, on ? UI.PALE2 : UI.MUTE);
            for (JComponent j : new JComponent[]{ico, name, sub}) j.setAlignmentX(Component.CENTER_ALIGNMENT);
            c.add(ico); c.add(Box.createVerticalStrut(6)); c.add(name); c.add(Box.createVerticalStrut(6)); c.add(sub);
            UI.click(c, () -> { type = t[0]; value = defaultValue(type); build(); });
            picker.add(c);
        }
        page.put(picker, 12);

        Round form = UI.card(22, Color.WHITE, 18);
        int gap = 0;
        UI.row(form, UI.eyebrow("ENTER LOCATION", 10, UI.MUTE), 15);
        UI.row(form, UI.field("CITY / LOCATION", UI.textField(city, v -> city = v),null, UI.FIELD), gap);

        JPanel quick = UI.chipRow();                                      // quick-fill the three reef sites
        for (Map.Entry<String, double[]> s : Sites.ALL.entrySet()) {
            quick.add(UI.chip(s.getKey(), false, () -> {
                city = s.getKey(); latText = String.valueOf(s.getValue()[0]); lonText = String.valueOf(s.getValue()[1]); build();
            }));
        }
        UI.row(form, quick, 8);


        MapPicker map = new MapPicker("/images/batangas-map.png",
        14.310342, 120.308988,    // top-left (NW): latitude, longitude
        13.472516, 121.550846,    // bottom-right (SE): latitude, longitude
        350,
        (lat, lon) -> { latText = String.valueOf(lat); lonText = String.valueOf(lon); build(); });
        map.setPinFromText(latText, lonText);
        UI.row(form, map, 8);

        //LAT AND LONG EYEBROW
        JPanel splitRow = new JPanel(new GridLayout(1, 2, 10, 0)); 
        splitRow.setOpaque(false); 
            splitRow.add(UI.eyebrow("LATITUDE", 10, UI.MUTE));
            splitRow.add(UI.eyebrow("LONGITUDE", 10, UI.MUTE));
        UI.row(form, splitRow, 15);
        JPanel coords = new JPanel(new GridLayout(1, 2, 10, 0));       
        coords.setOpaque(false);
        coords.add(UI.field("LATITUDE", UI.textField(latText, v -> latText = v), null, UI.FIELD));
        coords.add(UI.field("LONGITUDE", UI.textField(lonText, v -> lonText = v), null, UI.FIELD));
        UI.row(form, coords, gap);
        UI.row(form, UI.eyebrow("ENTER DATE", 10, UI.MUTE), 15);
        UI.row(form, UI.field("DATE OBSERVED (YYYY-MM-DD)", UI.textField(dateText, v -> dateText = v), null, UI.FIELD), gap);

        //DEBRIS & SPECIES TYPE
        if (type.equals("coral")) {
                UI.row(form, UI.eyebrow("BLEACHING RUBRIC GUIDE", 14, UI.INK), 8);
                UI.wrapLines(form, 12, UI.INK, 6,
                    "Healthy: Natural coloration; no visible white patches.",
                    "Pale: Slightly pale or pastel colors; minor white tips.",
                    "Partial: Roughly half of the colony is chalk-white, tissue still alive.",
                    "Severe: Almost the entire patch is bleak white with possible algae."
                );
        } else if (type.equals("species")) {
            UI.row(form, UI.eyebrow("TYPE", 10, UI.MUTE), 15);
            UI.row(form, UI.field("MARINE SPECIES", UI.combo(SPECIES, species, 14, false,
                v -> { species = v; SwingUtilities.invokeLater(this::build); }), null, UI.FIELD), gap);
            if (species.equals(OTHER)) {
                UI.row(form, UI.field("SPECIES NAME", UI.textField(customSpecies, v -> customSpecies = v), null, UI.FIELD), 8);
            }
            gap = 15;
        } else if (type.equals("debris")) {
            UI.row(form, UI.eyebrow("TYPE", 10, UI.MUTE), 15);
            UI.row(form, UI.field("DEBRIS TYPE", UI.combo(DEBRIS, debris, 14, false,
                v -> { debris = v; SwingUtilities.invokeLater(this::build); }), null, UI.FIELD), gap);
            if (debris.equals(OTHER)) {
                UI.row(form, UI.field("DEBRIS NAME", UI.textField(customDebris, v -> customDebris = v), null, UI.FIELD), 8);
            }
            gap = 15;
        }

        //SLIDER
        boolean coral = type.equals("coral");
        int min = type.equals("species") ? 1 : 0, max = type.equals("species") ? 50 : 100;
        String suffix = coral ? "%" : "";
        JPanel range = UI.col();
        JPanel head = new JPanel(new BorderLayout());
        head.setOpaque(false);
        head.add(UI.eyebrow(coral ? "BLEACHING LEVEL" : type.equals("species") ? "NUMBER SIGHTED" : "DEBRIS PER 100 M\u00B2", 10, UI.MUTE), BorderLayout.WEST);
        JLabel valLbl = UI.label(value + suffix, 16, true, UI.CORAL);
        head.add(valLbl, BorderLayout.EAST);
        UI.row(range, head, 0);

        //SCHEDULE HINT
        boolean hasSchedule = !type.equals("species");
        JLabel hint = UI.label(hasSchedule ? scheduler.getHintText(type, value) : "", 12, true, UI.RED);
        UI.row(range, new RangeBar(min, max, Math.max(min, Math.min(max, value)),
            v -> { value = v; valLbl.setText(v + suffix); hint.setText(hasSchedule ? scheduler.getHintText(type, v) : ""); }), 6);

        JPanel ends = new JPanel(new BorderLayout());
        ends.setOpaque(false);
        ends.add(UI.label(coral ? "Healthy" : "Low", 11, false, UI.MUTE), BorderLayout.WEST);
        ends.add(UI.label(coral ? "Critical" : "High", 11, false, UI.MUTE), BorderLayout.EAST);
        UI.row(range, ends, 4);
        
        //QUICK BUTTONS
        if (coral) {                                                      //    
            JPanel levels = UI.chipRow();
            String[] names = {"Healthy", "Pale", "Partial", "Severe"};
            int[] pct = {5, 25, 55, 85};
            for (int i = 0; i < names.length; i++) {
                int p = pct[i];
                levels.add(UI.chip(names[i], value == p, () -> { value = p; build(); }));
            }
            UI.row(range, levels, 10);
        }
        UI.row(form, range, 16);
        if (hasSchedule) UI.row(range, hint, 8);
        page.put(form, 16);

        page.put(UI.button("Submit " + type + " log", "arrow", 15, 20, this::submit), 16);

        JPanel rh = new JPanel(new BorderLayout());
        rh.setOpaque(false);
        rh.add(UI.label("Recently logged", 16, true, UI.INK), BorderLayout.WEST);
        JLabel all = UI.label("View all", 12, true, UI.INK);
        UI.click(all, () -> host.go("Reports"));
        rh.add(all, BorderLayout.EAST);
        page.put(rh, 20);
        ArrayList<Entry> entries = logger.getAllEntries();
        if (entries.isEmpty()) {
            Round empty = UI.card(18, Color.WHITE, 20);
            UI.row(empty, UI.label("No entries yet", 14, true, UI.INK), 0);
            UI.row(empty, UI.label("Your first observation will appear here.", 12, false, UI.MUTE), 2);
            page.put(empty, 10);
        }
        for (int i = entries.size() - 1, shown = 0; i >= 0 && shown < 3; i--, shown++) {
            Entry e = entries.get(i);
            page.put(UI.entryRow(e, false), 10);
            if (!e.getType().equals("species")) {
                String sched = scheduler.getScheduleText(e.getType(), ReportService.valueOf(e), e.getDate()).trim();
                if (!sched.isEmpty()) {
                    page.put(UI.wrapped(sched, 11, true, e.isHighSeverity() ? UI.RED : UI.INK, 330), 4);
        }
    }
}
        done();
    }

    /** Submit: call the matching DataLogger method, it returns "" when saved, or the error text. */
    void submit() {
        double lat, lon;
        try {
            lat = Double.parseDouble(latText.trim());
            lon = Double.parseDouble(lonText.trim());
        } catch (NumberFormatException ex) {
            host.toast("Latitude and Longitude must be numbers (example: 13.74).", "error");
            return;
        }
        String errors;
        String speciesName = species.equals(OTHER) ? customSpecies.trim() : species;
        String debrisName = debris.equals(OTHER) ? customDebris.trim() : debris;
        if (type.equals("species")) {
            errors = logger.logSpeciesSighting(speciesName, city, lat, lon, dateText, value);
        } else if (type.equals("coral")) {
            errors = logger.logCoralHealth(city, lat, lon, dateText, value);
        } else {
            errors = logger.logDebris(city, lat, lon, dateText, debrisName, value);
        }
        if (!errors.equals("")) {
            host.toast(errors.trim().replace("- ", "").replace("\n", " "), "error");
            return;
        }
        ArrayList<Entry> all = logger.getAllEntries();
        Entry saved = all.get(all.size() - 1);
        build();
        host.entryLogged(saved);
    }
}
