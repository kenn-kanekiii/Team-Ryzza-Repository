import java.util.ArrayList;

abstract class Entry { // where it all goes to
    private int id;
    private String location;
    private double latitude;
    private double longitude;
    private String date;        
    private String severity;  
    

    public Entry(String location, double latitude, double longitude, String date) {
        this.id = 0;
        this.location = location;
        this.latitude = latitude;
        this.longitude = longitude;
        this.date = date;
        this.severity = "normal";
    }

    public int getId() { return id; }
    public String getLocation() { return location; }
    public Double getLatitude() { return latitude; }
    public Double getLongitude() { return longitude; }
    public String getDate() { return date; }
    public String getSeverity() { return severity; }

    public void setId(int id) { this.id = id; }
    public void setLocation(String location) { this.location = location; }
    public void setDate(String date) { this.date = date; }
    public void setSeverity(String severity) { this.severity = severity; }
    
    public abstract String getType();          // "species", "coral", or "debris"
    public abstract boolean isHighSeverity();  // true if this entry is serious
    public abstract String getSummary();       // short text about this entry
}

//SPECIES
class SpeciesEntry extends Entry {
    private String speciesName;
    private int count;

    public SpeciesEntry(String location, double latitude, double longitude, String date, String speciesName, int count) {
        super(location, latitude, longitude, date);
        this.speciesName = speciesName;
        this.count = count;
    }

    public String getSpeciesName() { return speciesName; }
    public int getCount() { return count; }

    @Override
    public String getType() { return "species"; }

    @Override
    public boolean isHighSeverity() { return false; }   

    @Override
    public String getSummary() { return speciesName + ", count " + count; }
}

//CORAL
class CoralEntry extends Entry {
    public static final double HIGH_BLEACHING = 70;     // bleaching ABOVE this is high severity

    private double bleachingPercent;

    public CoralEntry(String location, double latitude, double longitude, String date, double bleachingPercent) {
        super(location, latitude, longitude, date);
        this.bleachingPercent = bleachingPercent;
    }

    public double getBleachingPercent() { return bleachingPercent; }

    @Override
    public String getType() { return "coral"; }

    @Override
    public boolean isHighSeverity() { return bleachingPercent > HIGH_BLEACHING; }

    @Override
    public String getSummary() { return "bleaching " + bleachingPercent + "%"; }
}

//DEBRIS
class DebrisEntry extends Entry {
    public static final double HAZARDOUS_CONCENTRATION = 50;   // this or more is high severity

    private String debrisType;
    private double concentration;   // items per 100 m2

    public DebrisEntry(String location, double latitude, double longitude, String date, String debrisType, double concentration) {
        super(location, latitude, longitude, date);
        this.debrisType = debrisType;
        this.concentration = concentration;
    }

    public String getDebrisType() { return debrisType; }
    public double getConcentration() { return concentration; }

    @Override
    public String getType() { return "debris"; }

    @Override
    public boolean isHighSeverity() { return concentration >= HAZARDOUS_CONCENTRATION; }

    @Override
    public String getSummary() { return debrisType + ", concentration " + concentration; }
}

class DataLogger {
    // All the entries logged so far (private: others use getAllEntries())
    private ArrayList<Entry> entries;

    public DataLogger() {
        entries = new ArrayList<Entry>();
    }

    // The log methods return "" if the entry was saved,
    // or the error message(s) if something is wrong.

    public String logSpeciesSighting(String species, String location, double latitude, double longitude, String date, int count) {
        Entry e = new SpeciesEntry(location.trim(), latitude, longitude, date.trim(), species.trim(), count);
        return saveEntry(e);
    }

    public String logCoralHealth(String location, double latitude, double longitude, String date, double bleachingPercent) {
        Entry e = new CoralEntry(location.trim(), latitude, longitude, date.trim(), bleachingPercent);
        return saveEntry(e);
    }

    public String logDebris(String location, double latitude, double longitude, String date, String debrisType, double concentration) {
        Entry e = new DebrisEntry(location.trim(), latitude, longitude, date.trim(), debrisType.trim(), concentration);
        return saveEntry(e);
    }

    // Checks an entry. Returns "" if it is valid, or the error message(s) if not.
    public String validateEntry(Entry e) {
        String errors = "";

        if (e.getLocation().equals("")) {
            errors += "- Location is required.\n";
        }

        if (Double.isNaN(e.getLatitude()) || e.getLatitude() < -90 || e.getLatitude() > 90) {
            errors += "Latitude must be between -90 and 90.\n";
        } else if (Double.isNaN(e.getLongitude()) || e.getLongitude() < -180 || e.getLongitude() > 180) {
            errors += "Longitude must be between -180 and 180.\n";
        }

        if (!isValidDate(e.getDate())) {
            errors += "- Date must be in YYYY-MM-DD format (example: 2026-11-06).\n";
        } else if (e.getDate().compareTo(java.time.LocalDate.now().toString()) > 0) {
            errors += "- Date cannot be in the future.\n";
        }

        if (e instanceof SpeciesEntry) {
            SpeciesEntry s = (SpeciesEntry) e;
            if (s.getSpeciesName().equals("")) {
                errors += "- Species name is required.\n";
            }
            if (s.getCount() < 1) {
                errors += "- Count must be a whole number of at least 1.\n";
            }
        } else if (e instanceof CoralEntry) {
            CoralEntry c = (CoralEntry) e;
            double percent = c.getBleachingPercent();
            if (Double.isNaN(percent) || percent < 0 || percent > 100) {
                errors += "- Bleaching percentage must be from 0 to 100.\n";
            }
        } else if (e instanceof DebrisEntry) {
            DebrisEntry d = (DebrisEntry) e;
            double amount = d.getConcentration();
            if (d.getDebrisType().equals("")) {
                errors += "- Debris type is required.\n";
            }
            if (Double.isNaN(amount) || Double.isInfinite(amount) || amount < 0) {
                errors += "- Concentration must be 0 or higher.\n";
            }
        }

        return errors; 
    }

    public ArrayList<Entry> getAllEntries() {
        return new ArrayList<Entry>(entries);
    }

    // Validates the entry, then gives it an id and severity and saves it
    private String saveEntry(Entry e) {
        String errors = validateEntry(e);
        if (!errors.equals("")) {
            return errors;
        }

        e.setId(entries.size() + 1);
        if (e.isHighSeverity()) {
            e.setSeverity("high");
        }
        entries.add(e);
        return "";
    }

    // Checks that the date looks like YYYY-MM-DD
    private boolean isValidDate(String date) {
        if (date.length() != 10 || date.charAt(4) != '-' || date.charAt(7) != '-') {
            return false;
        }
        for (int i = 0; i < 10; i++) {
            if (i != 4 && i != 7 && !Character.isDigit(date.charAt(i))) {
                return false;
            }
        }
        int month = Integer.parseInt(date.substring(5, 7));
        int day = Integer.parseInt(date.substring(8, 10));
        return month >= 1 && month <= 12 && day >= 1 && day <= 31;
    }
}
