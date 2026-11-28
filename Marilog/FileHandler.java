import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

class FileHandler {
    private static final Path FILE = Paths.get("marilog-data.txt");

    static boolean save(Entry e) {
        String line = String.join("\t",
                e.getType(),
                clean(e.getLocation()),
                String.valueOf(e.getLatitude()),
                String.valueOf(e.getLongitude()),
                e.getDate(),
                clean(ReportService.detailsOf(e)),
                ReportService.num(ReportService.valueOf(e))) + System.lineSeparator();
        try {
            Files.write(FILE, line.getBytes(StandardCharsets.UTF_8),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            return true;
        } catch (IOException ex) {
            System.out.println("Could not save: " + ex.getMessage());
            return false;
        }
    }

    static void load(DataLogger logger) {
        if (!Files.exists(FILE)) {
            return;
        }
        try {
            for (String line : Files.readAllLines(FILE, StandardCharsets.UTF_8)) {
                try {
                    String[] p = line.split("\t");
                    double lat = Double.parseDouble(p[2]);
                    double lon = Double.parseDouble(p[3]);
                    double value = Double.parseDouble(p[6]);
                    if (p[0].equals("species")) {
                        logger.logSpeciesSighting(p[5], p[1], lat, lon, p[4], (int) value);
                    } else if (p[0].equals("coral")) {
                        logger.logCoralHealth(p[1], lat, lon, p[4], value);
                    } else if (p[0].equals("debris")) {
                        logger.logDebris(p[1], lat, lon, p[4], p[5], value);
                    }
                } catch (RuntimeException ex) {
                    System.out.println("Skipped a bad line in the data file.");
                }
            }
        } catch (IOException ex) {
            System.out.println("Could not load: " + ex.getMessage());
        }
    }

    private static String clean(String s) {
        return s.replaceAll("[\\t\\r\\n]", " ");
    }
}
