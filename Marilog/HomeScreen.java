import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

//HOME
class HomeScreenUI extends Screen {
    private final DataLogger logger;

    HomeScreenUI(Gui.Host host, DataLogger logger) { super(new Page(), host); this.logger = logger; build(); }

    @Override void build() {
        page.removeAll();
        Round hero = UI.card(28, null, 24).gradient(UI.TEAL, UI.INK);
        UI.row(hero, UI.eyebrow("SDG 14 \u00B7 LIFE BELOW WATER", 10, UI.AQUA), 0);
        UI.row(hero, UI.wrapped("Observe the reef.\nProtect its future.", 30, true, Color.WHITE, 300), 10);
        UI.row(hero, UI.wrapped("A shared citizen-science station for coastal communities and marine researchers.", 14, false, UI.PALE, 290), 10);
        page.put(hero, 0);

        ArrayList<Entry> all = logger.getAllEntries();
        Set<String> sites = new HashSet<>();
        for (Entry e : all) sites.add(e.getLocation().toLowerCase());

        Round strip = UI.card(18, Color.WHITE, 0);
        strip.setLayout(new BorderLayout());
        strip.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        JPanel l = UI.col();
        UI.row(l, UI.eyebrow("TOTAL LOGGED", 9, UI.MUTE), 0);
        UI.row(l, UI.label(all.size() + " field observations", 15, true, UI.INK), 3);
        strip.add(l, BorderLayout.WEST);
        strip.add(UI.label(sites.size() + " coastal sites", 12, false, UI.TEAL), BorderLayout.EAST);
        page.put(strip, 16);

        page.put(UI.heading("FIELD MODULES", "Choose your station", "LIVE"), 16);
        String[][] mods = {
            {"DATA LOGGING", "Record marine life", "Species, coral health, and coastal debris.", "coral", "Log"},
            {"REEF WATCH", "Review alerts", "Seasonal events and sea conditions.", "turtle", "Alerts"},
            {"REPORTS", "Analyze the reef", "Filter trends and export field data.", "fish", "Reports"}};
        Color[] bgs = {new Color(0xFFE6E1), new Color(0xDFF3F4), new Color(0xE3ECFF)};
        Color[] fgs = {UI.CORAL, UI.TEAL, new Color(0x3B63D6)};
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
    }
}
