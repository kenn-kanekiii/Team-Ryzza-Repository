//ALERT SCREEN AND OPEN METEO API (weatherService)
import java.util.ArrayList;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

class AlertManager {

    private ArrayList<Alert> alertHistory = new ArrayList<Alert>();

    public boolean checkSeverity(Entry entry) {
        if (entry == null) {
            return false;
        }
        return entry.isHighSeverity();
    }

    public Alert triggerAlert(Entry entry) {
        if (!checkSeverity(entry)) {
            return null;
        }

        String message = entry.getType().toUpperCase() + " at " + entry.getLocation()
                + ": " + entry.getSummary();
        Alert alert = new Alert(entry.getId(), "HIGH", message, entry.getDate());
        alertHistory.add(alert);

        System.out.println();
        System.out.println("============================================================");
        System.out.println("  [HIGH SEVERITY ALERT] Entry #" + entry.getId());
        System.out.println("  " + message);
        System.out.println("============================================================");
        return alert;
    }

        private static class SeasonRule {
        final String message;
        final int startMonth, startDay, endMonth, endDay;


        //SEASONAL ALERTS 
    SeasonRule(String message, int startMonth, int startDay, int endMonth, int endDay) {
            this.message = message;
            this.startMonth = startMonth; this.startDay = startDay;
            this.endMonth = endMonth;     this.endDay = endDay;
        }

        boolean isActive(LocalDate d) {
            int today = d.getMonthValue() * 100 + d.getDayOfMonth();   // e.g. Nov 28 -> 1128
            int start = startMonth * 100 + startDay;
            int end = endMonth * 100 + endDay;
            if (start <= end) {
                return today >= start && today <= end;
            }
            return today >= start || today <= end;                     // wraps around new year
        }
    }

    // PLACEHOLDER dates: verify with BFAR, DENR, and UP MSI before final  (FOR DEMONSTRATION LANG) HARDCODED
    private static final java.util.List<SeasonRule> RULES = java.util.Arrays.asList(
        new SeasonRule("Turtle nesting season: avoid disturbing beaches and nests.", 9, 1, 2, 28),
        new SeasonRule("Coral spawning season: avoid anchoring and handling corals.", 3, 1, 5, 31),
        new SeasonRule("Fishing ban in effect (sample Visayan Sea closure).", 11, 15, 2, 15)
    );

    public ArrayList<String> checkSeasonalAlerts(String location, String date) {
        ArrayList<String> alerts = new ArrayList<String>();
        LocalDate d;
        try {
            d = LocalDate.parse(date.trim());
        } catch (DateTimeParseException ex) {
            return alerts;                      
        }
        for (SeasonRule r : RULES) {
            if (r.isActive(d)) {
                alerts.add(r.message);
            }
        }
        return alerts;
    }

    public static final double HEAT_WAVE_TEMP = 10; //31 dapat , for demonstration lang
    public static final double ROUGH_SEA_WAVE = 0.1;   // wave height in m, this or higher (adjustable)
    public static final double RUNOFF_RAIN_MM = 50;   // mm in 2 days, adjustable

    private WeatherService weather = new WeatherService();   

    public ArrayList<String> checkWeatherWarnings(double latitude, double longitude) {
        ArrayList<String> warnings = new ArrayList<String>();

        double seaTemp = weather.getSeaTemperature(latitude, longitude);
        double waveHeight = weather.getWaveHeight(latitude, longitude);
        double rain = weather.getRainfall(latitude, longitude);

        if (Double.isNaN(seaTemp) && Double.isNaN(waveHeight)) {
            warnings.add("Weather data unavailable (no connection, or no ocean data here).");
            return warnings;
        }
        if (!Double.isNaN(waveHeight) && waveHeight >= ROUGH_SEA_WAVE) {
            warnings.add(String.format(
                "Rough seas (%.1f m WAVES): Possible Physical Coral Damage", waveHeight));
        }
        if (!Double.isNaN(rain) && rain >= RUNOFF_RAIN_MM) {
            warnings.add(String.format("Heavy rain (%.0f mm): runoff may smother coral.", rain));
        }

        if (!Double.isNaN(seaTemp) && seaTemp >= HEAT_WAVE_TEMP) {
            warnings.add(String.format(
                "Heat stress (SEA TEMP %.1f C): Coral Bleaching is Likely.", seaTemp));
        }
            if (warnings.isEmpty()) {
                System.out.println("No weather warnings.");
            }

            for (String w : warnings) {
                System.out.println("[WARNING] " + w);
            }

        return warnings;
    }
     public void showWeatherWarnings(double latitude, double longitude) {
    ArrayList<String> warnings = checkWeatherWarnings(latitude, longitude);

    if (warnings.isEmpty()) {
        System.out.println("No weather warnings.");
    }
    for (String w : warnings) {
        System.out.println("[WARNING] " + w);
    }
    }
    

}

class Alert {
    private int entryId;
    private String level;      
    private String message;
    private String date;

    public Alert(int entryId, String level, String message, String date) {
        this.entryId = entryId;
        this.level = level;
        this.message = message;
        this.date = date;
    }

    public int getEntryId() { return entryId; }
    public String getLevel() { return level; }
    public String getMessage() { return message; }
    public String getDate() { return date; }
}

class WeatherService {
    private String fetch(String url) {
        try {
            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(5)).build();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url)).timeout(Duration.ofSeconds(5)).GET().build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                return null;
            }
            return response.body();
        } catch (Exception ex) {
            return null;
        }
    }
    private double toNumber(String text) {
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException ex) {
            return Double.NaN;
        }
    }

    public double getSeaTemperature(double latitude, double longitude) {
        try {
        String url = "https://marine-api.open-meteo.com/v1/marine?latitude=" + latitude
                    + "&longitude=" + longitude + "&current=sea_surface_temperature&timezone=Asia%2FManila";

            HttpClient client = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(5)).build();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url)).timeout(Duration.ofSeconds(5)).GET().build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                return Double.NaN;
            }

            String body = response.body();
            int current = body.indexOf("\"current\":{");
            if (current < 0) {
                return Double.NaN;
            }
            String key = "\"sea_surface_temperature\":";
            int keyPos = body.indexOf(key, current);
            if (keyPos < 0) {
                return Double.NaN;
            }

            int start = keyPos + key.length();
            int end = start;
            while (end < body.length() && "-.0123456789".indexOf(body.charAt(end)) >= 0) {
                end++;
            }
            if (end == start) {
                return Double.NaN;
            }
            return Double.parseDouble(body.substring(start, end));
        } catch (Exception ex) {
            return Double.NaN;
        }
    }

    // Returns the current wave height in meters, or NaN if anything goes wrong
    public double getWaveHeight(double latitude, double longitude) {
        String url = "https://marine-api.open-meteo.com/v1/marine?latitude=" + latitude
                + "&longitude=" + longitude + "&current=wave_height&timezone=Asia%2FManila";

        String body = fetch(url);
        if (body == null) {
            return Double.NaN;
        }

        int current = body.indexOf("\"current\":{");
        if (current < 0) {
            return Double.NaN;
        }
        String key = "\"wave_height\":";
        int keyPos = body.indexOf(key, current);
        if (keyPos < 0) {
            return Double.NaN;
        }

        int start = keyPos + key.length();
        int end = start;
        while (end < body.length() && "-.0123456789".indexOf(body.charAt(end)) >= 0) {
            end++;
        }

        return toNumber(body.substring(start, end));
    }

        // Rain over yesterday + today in mm, or NaN if anything goes wrong
    public double getRainfall(double latitude, double longitude) {
        String url = "https://api.open-meteo.com/v1/forecast?latitude=" + latitude
                + "&longitude=" + longitude
                + "&daily=precipitation_sum&past_days=1&forecast_days=1&timezone=Asia%2FManila";
        String body = fetch(url);
        if (body == null) return Double.NaN;

        int daily = body.indexOf("\"daily\":{");
        if (daily < 0) return Double.NaN;
        String key = "\"precipitation_sum\":[";
        int keyPos = body.indexOf(key, daily);
        if (keyPos < 0) return Double.NaN;

        int start = keyPos + key.length();
        int end = body.indexOf(']', start);
        if (end < 0) return Double.NaN;

        double total = 0;
        for (String part : body.substring(start, end).split(",")) {
            try { total += Double.parseDouble(part.trim()); }
            catch (NumberFormatException ex) { }      // skips "null"
        }
        return total;
    }
        public static final double RUNOFF_RAIN_MM = 50;   // mm in 2 days, adjustable

}
