import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class ReportService {

    static class Analysis {
        final int averageBleaching;
        final int totalSightings;
        final String mostCommonDebris;

        Analysis(int averageBleaching, int totalSightings, String mostCommonDebris) {
            this.averageBleaching = averageBleaching;
            this.totalSightings = totalSightings;
            this.mostCommonDebris = mostCommonDebris;
        }
    }


    public static List<Entry> filterEntries(List<Entry> entries, String date, String type, String location) {
        List<Entry> result = new ArrayList<Entry>();
        for (Entry e : entries) {
            boolean dateOk = date.equals("All") || e.getDate().equals(date);
            boolean typeOk = type.equals("All") || e.getType().equals(type);
            boolean locationOk = location.equals("All locations")
                    || e.getLocation().toLowerCase().contains(location.toLowerCase());   // typed text, any letter case
            if (dateOk && typeOk && locationOk) {
                result.add(e);
            }
        }
        return result;
    }

    public static Analysis analyzeData(List<Entry> entries) {
        double bleachingTotal = 0;
        int coralCount = 0;
        int sightings = 0;
        Map<String, Double> debrisTotals = new HashMap<String, Double>();

        for (Entry e : entries) {
            if (e instanceof CoralEntry) {
                bleachingTotal += ((CoralEntry) e).getBleachingPercent();
                coralCount++;
            } else if (e instanceof SpeciesEntry) {
                sightings += ((SpeciesEntry) e).getCount();
            } else if (e instanceof DebrisEntry) {
                DebrisEntry d = (DebrisEntry) e;
                Double old = debrisTotals.get(d.getDebrisType());
                debrisTotals.put(d.getDebrisType(), (old == null ? 0 : old) + d.getConcentration());
            }
        }

        String mostCommon = "None recorded";
        double best = -1;
        for (Map.Entry<String, Double> m : debrisTotals.entrySet()) {
            if (m.getValue() > best) {
                best = m.getValue();
                mostCommon = m.getKey();
            }
        }

        int average = coralCount == 0 ? 0 : (int) Math.round(bleachingTotal / coralCount);
        return new Analysis(average, sightings, mostCommon);
    }

    public static String exportReport(List<Entry> entries, String format) throws IOException {
        String content;
        if (format.equals("JSON")) {
            content = toJson(entries);
        } else if (format.equals("CSV")) {
            content = toCsv(entries);
        } else {
            content = toTxt(entries);
        }
        Path file = Paths.get("marilog-report." + format.toLowerCase());
        Files.write(file, content.getBytes(StandardCharsets.UTF_8));
        return file.toAbsolutePath().toString();
    }

    static double valueOf(Entry e) {
        if (e instanceof CoralEntry) return ((CoralEntry) e).getBleachingPercent();
        if (e instanceof SpeciesEntry) return ((SpeciesEntry) e).getCount();
        return ((DebrisEntry) e).getConcentration();
    }

    static String unitOf(Entry e) {
        if (e instanceof CoralEntry) return "% bleached";
        if (e instanceof SpeciesEntry) return "sighted";
        return "per 100 m2";
    }

    static String detailsOf(Entry e) {
        if (e instanceof SpeciesEntry) return ((SpeciesEntry) e).getSpeciesName();
        if (e instanceof DebrisEntry) return ((DebrisEntry) e).getDebrisType();
        return "Coral health survey";
    }

    static String num(double v) {
        return v == Math.floor(v) ? String.valueOf((long) v) : String.valueOf(v);
    }

    static String toTxt(List<Entry> list) {
        StringBuilder sb = new StringBuilder();
        for (Entry e : list) {
            sb.append(e.getDate()).append(" | ").append(e.getType()).append(" | ").append(detailsOf(e))
              .append(" | ").append(e.getLocation()).append(" | ").append(num(valueOf(e))).append(" ")
              .append(unitOf(e)).append(" | ").append(e.getSeverity()).append("\n");
        }
        return sb.toString();
    }

    static String csv(String s) { return "\"" + s.replace("\"", "\"\"") + "\""; }   // quote text cells

    static String toCsv(List<Entry> list) {
        StringBuilder sb = new StringBuilder("id,type,location,latitude,longitude,date,value,details,severity\n");
        for (Entry e : list) {
            sb.append(e.getId()).append(',').append(csv(e.getType())).append(',').append(csv(e.getLocation()))
              .append(',').append(e.getLatitude()).append(',').append(e.getLongitude())
              .append(',').append(csv(e.getDate())).append(',').append(num(valueOf(e))).append(',')
              .append(csv(detailsOf(e))).append(',').append(csv(e.getSeverity())).append('\n');
        }
        return sb.toString();
    }

    static String json(String s) { return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\""; }

    static String toJson(List<Entry> list) {
        StringBuilder sb = new StringBuilder("[\n");
        for (int i = 0; i < list.size(); i++) {
            Entry e = list.get(i);
            sb.append("  {\"id\": ").append(e.getId())
              .append(", \"type\": ").append(json(e.getType()))
              .append(", \"location\": ").append(json(e.getLocation()))
              .append(", \"latitude\": ").append(e.getLatitude())
              .append(", \"longitude\": ").append(e.getLongitude())
              .append(", \"date\": ").append(json(e.getDate()))
              .append(", \"value\": ").append(num(valueOf(e)))
              .append(", \"details\": ").append(json(detailsOf(e)))
              .append(", \"severity\": ").append(json(e.getSeverity())).append("}");
            sb.append(i < list.size() - 1 ? ",\n" : "\n");
        }
        return sb.append("]").toString();
    }
}
