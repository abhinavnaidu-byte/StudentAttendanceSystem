import java.util.ArrayList;

/**
 * Represents a student with their details and attendance history.
 * Uses ArrayList<AttendanceRecord> to store attendance sessions.
 */
public class Student {

    private int studentId;
    private String name;
    private String department;

    // Core Collection: ArrayList stores all attendance records for this student
    private ArrayList<AttendanceRecord> attendanceRecords;

    public Student(int studentId, String name, String department) {
        this.studentId = studentId;
        this.name = name;
        this.department = department;
        this.attendanceRecords = new ArrayList<>();
    }

    // -------------------- Getters --------------------

    public int getStudentId() {
        return studentId;
    }

    public String getName() {
        return name;
    }

    public String getDepartment() {
        return department;
    }

    public ArrayList<AttendanceRecord> getAttendanceRecords() {
        return attendanceRecords;
    }

    // -------------------- Attendance Logic --------------------

    /**
     * Adds an attendance record. Returns false if a record for that date already exists.
     */
    public boolean addAttendance(String date, boolean present) {
        // Check for duplicate date using enhanced for loop
        for (AttendanceRecord record : attendanceRecords) {
            if (record.getDate().equals(date)) {
                return false; // Duplicate found
            }
        }
        attendanceRecords.add(new AttendanceRecord(date, present));
        return true;
    }

    /**
     * Returns total number of attendance sessions recorded.
     */
    public int getTotalSessions() {
        return attendanceRecords.size();
    }

    /**
     * Counts and returns the number of sessions marked Present.
     */
    public int getPresentCount() {
        int count = 0;
        for (AttendanceRecord record : attendanceRecords) {
            if (record.isPresent()) {
                count++;
            }
        }
        return count;
    }

    /**
     * Counts and returns the number of sessions marked Absent.
     */
    public int getAbsentCount() {
        return getTotalSessions() - getPresentCount();
    }

    /**
     * Calculates attendance percentage dynamically from records.
     */
    public double getAttendancePercentage() {
        if (getTotalSessions() == 0) {
            return 0.0;
        }
        return ((double) getPresentCount() / getTotalSessions()) * 100;
    }
}
