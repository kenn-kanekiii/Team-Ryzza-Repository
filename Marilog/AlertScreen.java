//ALERT SCREEN AND OPEN METEO API (weatherService)

import java.util.ArrayList;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

class AlertScreen {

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

    public ArrayList<String> checkSeasonalAlerts(String location, String date) {
        ArrayList<String> alerts = new ArrayList<String>();
            // TODO: hardcoded seasonal rules
        return alerts;
    }

    public static final double HEAT_WAVE_TEMP = 10; //31 dapat , for demonstration lang
    public static final double ROUGH_SEA_WAVE = 2.5;   // wave height in m, this or higher (adjustable)


    private WeatherService weather = new WeatherService();   

    public ArrayList<String> checkWeatherWarnings(double latitude, double longitude) {
        ArrayList<String> warnings = new ArrayList<String>();

        double seaTemp = weather.getSeaTemperature(latitude, longitude);
        double waveHeight = weather.getWaveHeight(latitude, longitude);

        if (Double.isNaN(seaTemp) && Double.isNaN(waveHeight)) {
            warnings.add("Weather data unavailable (no connection, or no ocean data here).");
            return warnings;
        }
        if (!Double.isNaN(waveHeight) && waveHeight >= ROUGH_SEA_WAVE) {
            warnings.add(String.format("Rough seas: wave height %.1f m", waveHeight));
        }

        if (seaTemp >= HEAT_WAVE_TEMP) {
            warnings.add(String.format("Heat wave: sea surface temperature %.1f C", seaTemp));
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
}
