import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

//LOG
class LogScreen extends Screen {
    private static final List<String> SPECIES = Arrays.asList("Green sea turtle", "Whale shark", "Clownfish", "Giant clam", "Blue-spotted ray");
    private static final List<String> DEBRIS = Arrays.asList("Fishing line", "Plastic fragments", "Glass", "Oil / chemical", "Discarded net");

    private final DataLogger logger;
    private String type = "coral";
    private String city = "Mabini Reef", latText = "13.74", lonText = "120.90";
    private String dateText = LocalDate.now().toString();
    private String species = SPECIES.get(0), debris = DEBRIS.get(0);
    private int value = 42;

    LogScreen(Gui.Host host, DataLogger logger) { super(new Page(), host); this.logger = logger; build(); }

    private static int defaultValue(String t) { return t.equals("coral") ? 42 : t.equals("species") ? 1 : 10; }

    @Override void build() {
        page.removeAll();
        page.put(hero("GENE \u00B7 FIELD LOG", "What did you\nfind below?", 28,
            "Every observation helps protect our living reef.", 205, new Ico("coral", 84, UI.AQUA)), 0);
        page.put(UI.heading("NEW OBSERVATION", "Choose a log type", "01 / 03"), 16);

        JPanel picker = new JPanel(new GridLayout(1, 3, 10, 0));
        picker.setOpaque(false);
        String[][] types = {{"coral", "Coral", "Health"}, {"species", "Species", "Sighting"}, {"debris", "Debris", "Survey"}};
        for (String[] t : types) {
            boolean on = type.equals(t[0]);
            Round c = new Round(18, on ? UI.INK : Color.WHITE);
            c.setLayout(new BoxLayout(c, BoxLayout.Y_AXIS));
            c.setBorder(BorderFactory.createEmptyBorder(14, 8, 14, 8));
            Ico ico = new Ico(UI.typeIcon(t[0]), 26, on ? UI.AQUA : UI.TYPE_COLORS.get(t[0])[1]);
            JLabel name = UI.label(t[1], 14, true, on ? Color.WHITE : UI.INK);
            JLabel sub = UI.label(t[2], 10, false, on ? UI.PALE2 : UI.MUTE);
            for (JComponent j : new JComponent[]{ico, name, sub}) j.setAlignmentX(Component.CENTER_ALIGNMENT);
            c.add(ico); c.add(Box.createVerticalStrut(6)); c.add(name); c.add(Box.createVerticalStrut(6)); c.add(sub);
            UI.click(c, () -> { type = t[0]; value = defaultValue(type); build(); });
            picker.add(c);
        }
        page.put(picker, 12);

        Round form = UI.card(22, Color.WHITE, 18);
        int gap = 0;
        if (type.equals("species")) {
            UI.row(form, UI.field("MARINE SPECIES", UI.combo(SPECIES, species, 14, false, v -> species = v), null, UI.FIELD), gap);
            gap = 16;
        } else if (type.equals("debris")) {
            UI.row(form, UI.field("DEBRIS TYPE", UI.combo(DEBRIS, debris, 14, false, v -> debris = v), null, UI.FIELD), gap);
            gap = 16;
        }
        UI.row(form, UI.field("CITY / LOCATION", UI.textField(city, v -> city = v), "pin", UI.FIELD), gap);

        JPanel quick = UI.chipRow();                                      // quick-fill the three reef sites
        for (Map.Entry<String, double[]> s : Sites.ALL.entrySet()) {
            quick.add(UI.chip(s.getKey(), false, () -> {
                city = s.getKey(); latText = String.valueOf(s.getValue()[0]); lonText = String.valueOf(s.getValue()[1]); build();
            }));
        }
        UI.row(form, quick, 8);

        JPanel coords = new JPanel(new GridLayout(1, 2, 10, 0));          // latitude + longitude side by side
        coords.setOpaque(false);
        coords.add(UI.field("LATITUDE", UI.textField(latText, v -> latText = v), null, UI.FIELD));
        coords.add(UI.field("LONGITUDE", UI.textField(lonText, v -> lonText = v), null, UI.FIELD));
        UI.row(form, coords, 16);

        UI.row(form, UI.field("DATE OBSERVED (YYYY-MM-DD)", UI.textField(dateText, v -> dateText = v), "calendar", UI.FIELD), 16);

        // slider block (bleaching % / number sighted / debris per 100 m2)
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
        UI.row(range, new RangeBar(min, max, Math.max(min, Math.min(max, value)), v -> { value = v; valLbl.setText(v + suffix); }), 6);
        JPanel ends = new JPanel(new BorderLayout());
        ends.setOpaque(false);
        ends.add(UI.label(coral ? "Healthy" : "Low", 11, false, UI.MUTE), BorderLayout.WEST);
        ends.add(UI.label(coral ? "Critical" : "High", 11, false, UI.MUTE), BorderLayout.EAST);
        UI.row(range, ends, 4);
        if (coral) {                                                      // Gene's health levels as quick buttons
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
        page.put(form, 16);

        page.put(UI.button("Submit " + type + " log", "arrow", 15, 20, this::submit), 16);

        JPanel rh = new JPanel(new BorderLayout());
        rh.setOpaque(false);
        rh.add(UI.label("Recently logged", 16, true, UI.INK), BorderLayout.WEST);
        JLabel all = UI.label("View all", 12, true, UI.TEAL);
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
        for (int i = entries.size() - 1, shown = 0; i >= 0 && shown < 3; i--, shown++) page.put(UI.entryRow(entries.get(i), false), 10);
        done();
    }

    /** Submit: call the matching DataLogger method, it returns "" when saved, or the error text. */
    void submit() {
        double lat, lon;
        try {
            lat = Double.parseDouble(latText.trim());
            lon = Double.parseDouble(lonText.trim());
        } catch (NumberFormatException ex) {
            host.toast("Latitude and longitude must be numbers (example: 13.74).", "error");
            return;
        }
        String errors;
        if (type.equals("species")) {
            errors = logger.logSpeciesSighting(species, city, lat, lon, dateText, value);
        } else if (type.equals("coral")) {
            errors = logger.logCoralHealth(city, lat, lon, dateText, value);
        } else {
            errors = logger.logDebris(city, lat, lon, dateText, debris, value);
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
