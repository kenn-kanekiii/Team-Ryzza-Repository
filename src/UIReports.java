import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;

// REPORTS
class ReportsUI extends Screen {
    private final DataLogger logger;
    private String type = "All", dateText = "", locText = "", format = "JSON";
    private static final int CHART_MAX = 12;
    private JPanel results;                                   // the part that is redrawn while you type

    ReportsUI(GUIToolkit.Host host, DataLogger logger) { super(new Page(), host); this.logger = logger; build(); }

    @Override void build() {
        page.removeAll();
        page.put(UI.heading("ANALYZE & EXPORT","Report Summary",  null), 2);
        page.put(UI.eyebrow("  FILTERS", 12, UI.MUTE), 15);

        JPanel filters = new JPanel(new GridLayout(1, 2, 10, 0));
        filters.setOpaque(false);
        filters.add(UI.field("DATE (YYYY-MM-DD)", UI.textField(dateText, "All dates", v -> { dateText = v; fillResults(); }), null, Color.WHITE));
        filters.add(UI.field("LOCATION (TYPE A PLACE)", UI.textField(locText, "All locations", v -> { locText = v; fillResults(); }), null, Color.WHITE));
        page.put(filters, 6);

        Round tabs = new Round(10, Color.WHITE);
        tabs.setLayout(new GridLayout(1, 4, 6, 0));
        tabs.setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
        for (String t : new String[]{"All", "Coral", "Species", "Debris"}) {
            boolean on = type.equals(t);
            Round tab = new Round(10, on ? UI.INK : null);
            tab.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 9));
            tab.add(UI.label(t, 12, true, on ? Color.WHITE : UI.MUTE));
            UI.click(tab, () -> { type = t; build(); });
            tabs.add(tab);
        }
        page.put(tabs, 12);

        results = UI.col();
        page.put(results, 12);
        fillResults();
        done();
    }

    private void fillResults() {
        results.removeAll();

        String dateArg = "All";
        boolean badDate = false;
        String dt = dateText.trim();
        if (!dt.isEmpty() && !dt.equalsIgnoreCase("all")) {
            try { dateArg = LocalDate.parse(dt).toString(); }
            catch (DateTimeParseException ex) { badDate = true; }
        }
        String typeArg = type.equals("All") ? "All" : type.toLowerCase();
        String locArg = locText.trim().isEmpty() ? "All locations" : locText.trim();
        List<Entry> shown = ReportService.filterEntries(logger.getAllEntries(), dateArg, typeArg, locArg);
        Collections.reverse(shown);                                         // newest first
        ReportService.Analysis a = ReportService.analyzeData(shown);

        if (badDate) {
            Round hint = UI.card(14, UI.AMBERBG, 0).stroke(UI.AMBERLINE);
            hint.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
            UI.row(hint, UI.label("Date filter ignored - use the format YYYY-MM-DD", 12, false, UI.AMBERTXT), 0);
            UI.row(results, hint, 0);
        }

        Round obs = UI.card(22, UI.INK, 18);
        UI.row(obs, UI.eyebrow("OBSERVATIONS", 10, UI.WHITE), 0);
        UI.row(obs, UI.label(String.format("%02d", shown.size()), 40, true, Color.WHITE), 4);
        UI.row(obs, UI.label("Filtered records", 12, false, UI.WHITE), 4);
        UI.row(results, obs, badDate ? 12 : 0);

        JPanel two = new JPanel(new GridLayout(1, 2, 12, 0));
        two.setOpaque(false);
        Round avg = UI.card(20, Color.WHITE, 16);
        UI.row(avg, UI.eyebrow("AVG. BLEACHING", 9, UI.MUTE), 0);
        UI.row(avg, UI.label(a.averageBleaching + "%", 28, true, UI.INK), 6);
        UI.row(avg, new MiniBar(a.averageBleaching / 100.0), 8);
        Round sp = UI.card(20, Color.WHITE, 16);
        UI.row(sp, UI.eyebrow("SPECIES SIGHTED", 9, UI.MUTE), 0);
        UI.row(sp, UI.label(String.valueOf(a.totalSightings), 28, true, UI.INK), 6);
        UI.row(sp, UI.label("Total animals", 11, false, UI.MUTE), 6);
        two.add(avg); two.add(sp);
        UI.row(results, two, 12);

        Round deb = UI.card(18, UI.SAND, 0);
        deb.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        UI.row(deb, UI.eyebrow("MOST COMMON DEBRIS", 9, UI.AMBERTXT), 0);
        UI.row(deb, UI.label(a.mostCommonDebris, 16, true, UI.INK), 4);
        UI.row(results, deb, 12);

        Round chart = UI.card(22, Color.WHITE, 18);
        JPanel ch = new JPanel(new BorderLayout());
        ch.setOpaque(false);
        JPanel cl = UI.col();
        UI.row(cl, UI.eyebrow("CORAL HEALTH", 10, UI.MUTE), 0);
        UI.row(cl, UI.label("Bleaching over time", 16, true, UI.INK), 3);
        ch.add(cl, BorderLayout.WEST);
        Round tag = new Round(10, UI.FOAM);
        tag.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        tag.add(UI.eyebrow("FIELD DATA", 9, UI.INK));
        JPanel tw = new JPanel(new GridBagLayout());
        tw.setOpaque(false);
        tw.add(tag);
        ch.add(tw, BorderLayout.EAST);
        UI.row(chart, ch, 0);
                List<Entry> forChart = new ArrayList<>();
        for (Entry e : shown) {                         // shown is newest first
            if (!(e instanceof CoralEntry)) continue;   // chart is coral only
            forChart.add(e);
            if (forChart.size() == CHART_MAX) break;    // keep only the latest few
        }
        Collections.reverse(forChart);                  // oldest to newest, left to right
        UI.row(chart, new BarChart(forChart), 14);
        UI.row(results, chart, 12);

        JPanel rh = new JPanel(new BorderLayout());
        rh.setOpaque(false);
        rh.add(UI.label("Results table", 16, true, UI.INK), BorderLayout.WEST);
        rh.add(UI.label(shown.size() + " records", 12, false, UI.MUTE), BorderLayout.EAST);
        UI.row(results, rh, 20);
        if (shown.isEmpty()) {
            Round empty = UI.card(18, Color.WHITE, 20);
            UI.row(empty, UI.label("No matching records", 14, true, UI.INK), 0);
            UI.row(empty, UI.label("Try a different filter combination.", 12, false, UI.MUTE), 2);
            UI.row(results, empty, 10);
        }
        for (Entry e : shown) UI.row(results, UI.entryRow(e, true), 10);

        Round export = UI.card(22, Color.WHITE, 18);
        UI.row(export, UI.eyebrow("EXPORT FORMAT", 10, UI.MUTE), 0);
        JPanel fp = new JPanel(new GridLayout(1, 3, 8, 0));
        fp.setOpaque(false);
        for (String f : new String[]{"TXT", "CSV", "JSON"}) {
            boolean on = format.equals(f);
            Round pill = new Round(12, on ? UI.INK : UI.SOFT);
            pill.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 10));
            pill.add(UI.label(f, 12, true, on ? Color.WHITE : UI.MUTE));
            UI.click(pill, () -> { format = f; fillResults(); });
            fp.add(pill);
        }
        UI.row(export, fp, 12);
        final List<Entry> toExport = shown;
        Round btn = UI.button("Export " + format, "download", 15, 18, () -> doExport(toExport));
        if (shown.isEmpty()) btn.fillColor(new Color(0x9DB8BB));
        UI.row(export, btn, 12);
        UI.row(results, export, 16);

        results.revalidate();
        results.repaint();
    }

    private void doExport(List<Entry> shown) {
        if (shown.isEmpty()) { host.toast("No records to export.", "error"); return; }
        try {
            host.toast(format + " report saved: " + ReportService.exportReport(shown, format), "success");
        } catch (IOException ex) {
            host.toast("Could not save the file: " + ex.getMessage(), "error");
        }
    }
}
