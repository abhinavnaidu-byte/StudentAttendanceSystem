/**
 * Represents a single attendance entry for a student on a specific date.
 */
public class AttendanceRecord {

    private String date;    // Format: YYYY-MM-DD
    private boolean present;

    public AttendanceRecord(String date, boolean present) {
        this.date = date;
        this.present = present;
    }

    public String getDate() {
        return date;
    }

    public boolean isPresent() {
        return present;
    }

    public String getStatus() {
        return present ? "Present" : "Absent";
    }

    @Override
    public String toString() {
        return date + " - " + getStatus();
    }
}
