import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class RevisitScheduler {


    public int getRevisitDays(String type, double value) {
        if (type.equals("coral")) {
            if (value >= 70) { return 7; }    // 70% and up (high severity)
            if (value >= 50) { return 14; }   // 50-69% (serious)
            if (value >= 30) { return 21; }   // 30-49% (mild)
            return 30;                        // 0-29% (healthy)
        }
        else if (type.equals("debris")) {
            if (value >= 50) { return 7; }    // hazardous concentration
            if (value >= 25) { return 14; }
            return 30;
        }
        return 0;
    }

    public int getFollowUpDays(String type, double value) {
        if (type.equals("coral") && value >= 70) {
            return 105;                       // post-event check, about 3.5 months
        }
        return 0;
    }

    public String getNextRevisitDate(String type, double value, String date) {
        return addDays(date, getRevisitDays(type, value));
    }

    // Date of the extra follow-up check, or "" if there is none
    public String getFollowUpDate(String type, double value, String date) {
        return addDays(date, getFollowUpDays(type, value));
    }

    public String getScheduleText(String type, double value, String date) {
        int days = getRevisitDays(type, value);
        String next = getNextRevisitDate(type, value, date);
        if (days == 0 || next.equals("")) {
            return "";   // no schedule, or the date is not a real date
        }

        String text = "Next revisit: " + next + " (in " + days + " days)\n";

        int followUp = getFollowUpDays(type, value);
        if (followUp > 0) {
            text += "Post-event check: " + getFollowUpDate(type, value, date)
                    + " (in " + followUp + " days)\n";
        }
        return text;
    }

    public String getHintText(String type, double value) {
        int days = getRevisitDays(type, value);
        if (days == 0) {
            return "";
        }

        String text = "Revisit in " + days + " days";
        int followUp = getFollowUpDays(type, value);
        if (followUp > 0) {
            text += ", post-event check in " + followUp + " days";
        }
        return text;
    }


    private String addDays(String date, int days) {
        if (days <= 0) {
            return "";
        }
        try {
            return LocalDate.parse(date.trim()).plusDays(days).toString();
        } catch (DateTimeParseException ex) {
            return "";
        }
    }
}
    // Quick terminal test:  javac RevisitScheduler.java   then   java RevisitScheduler
   