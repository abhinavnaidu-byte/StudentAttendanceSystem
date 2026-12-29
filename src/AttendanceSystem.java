import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

/**
 * Core class that manages the attendance system.
 * Uses HashMap<Integer, Student> as the primary data store.
 * Handles menu, business logic, and CSV persistence.
 */
public class AttendanceSystem {

    // Core Collection: HashMap stores all students, keyed by their unique studentId
    private HashMap<Integer, Student> students;

    private Scanner scanner;

    // CSV file path (relative to project root — run from StudentAttendanceSystem/)
    private static final String DATA_DIR  = "data";
    private static final String CSV_FILE  = DATA_DIR + File.separator + "attendance.csv";

    public AttendanceSystem() {
        students = new HashMap<>();
        scanner  = new Scanner(System.in);
        loadFromCSV();
    }
    // ==================== FRONTEND API METHODS ====================

// Get all registered students
public synchronized ArrayList<Student> getAllStudents() {
    return new ArrayList<>(students.values());
}

// Get a student using their ID
public synchronized Student getStudent(int id) {
    return students.get(id);
}

// Register a new student
public synchronized boolean registerStudent(int id, String name, String department) {

    if (students.containsKey(id)) {
        return false;
    }

    if (name == null || name.trim().isEmpty()
            || department == null || department.trim().isEmpty()) {
        throw new IllegalArgumentException("Name and department cannot be empty.");
    }

    Student student = new Student(id, name.trim(), department.trim());

    students.put(id, student);
    saveToCSV();

    return true;
}

// Mark attendance for a student
public synchronized boolean recordAttendance(int id, String date, boolean present) {

    Student student = students.get(id);

    if (student == null) {
        return false;
    }

    if (date == null || !date.matches("\\d{4}-\\d{2}-\\d{2}")) {
        throw new IllegalArgumentException("Date must be in YYYY-MM-DD format.");
    }

    boolean added = student.addAttendance(date, present);

    if (added) {
        saveToCSV();
    }

    return added;
}
// Get attendance summary for a student
public synchronized Map<String, Object> getStudentSummary(int id) {

    Student student = students.get(id);

    if (student == null) {
        return null;
    }

    Map<String, Object> summary = new HashMap<>();

    summary.put("studentId", student.getStudentId());
    summary.put("name", student.getName());
    summary.put("department", student.getDepartment());
    summary.put("totalSessions", student.getTotalSessions());
    summary.put("presentCount", student.getPresentCount());
    summary.put("absentCount", student.getAbsentCount());
    summary.put("attendancePercentage", student.getAttendancePercentage());

    return summary;
}

// Get attendance history for a student
public synchronized ArrayList<AttendanceRecord> getStudentAttendance(int id) {

    Student student = students.get(id);

    if (student == null) {
        return new ArrayList<>();
    }

    return new ArrayList<>(student.getAttendanceRecords());
}

    // ==================== MENU ====================

    public void start() {
        int choice = -1;
        do {
            printMenu();
            choice = readInt("Enter your choice: ");
            switch (choice) {
                case 1 -> addStudent();
                case 2 -> markAttendance();
                case 3 -> calculateAttendancePercentage();
                case 4 -> displayStudentRecord();
                case 5 -> displayAllStudents();
                case 6 -> System.out.println("\nThank you for using Student Attendance System. Goodbye!");
                default -> System.out.println("\n[!] Invalid choice. Please enter a number between 1 and 6.\n");
            }
        } while (choice != 6);
    }

    private void printMenu() {
        System.out.println();
        System.out.println("========================================");
        System.out.println("      STUDENT ATTENDANCE SYSTEM         ");
        System.out.println("========================================");
        System.out.println("  1. Add Student");
        System.out.println("  2. Mark Attendance");
        System.out.println("  3. Calculate Attendance Percentage");
        System.out.println("  4. Display Attendance Records");
        System.out.println("  5. Display All Students");
        System.out.println("  6. Exit");
        System.out.println("========================================");
    }

    // ==================== FEATURE 1: Add Student ====================

    private void addStudent() {
        System.out.println("\n--- Add New Student ---");

        int id = readInt("Enter Student ID (integer): ");

        // Reject duplicate IDs using HashMap.containsKey()
        if (students.containsKey(id)) {
            System.out.println("[!] A student with ID " + id + " already exists. Duplicate not allowed.");
            return;
        }

        String name = readNonEmptyString("Enter Student Name: ");
        String dept = readNonEmptyString("Enter Department / Course: ");

        Student student = new Student(id, name, dept);
        students.put(id, student);  // HashMap.put() stores by unique ID

        saveToCSV();

        System.out.println("[✓] Student registered successfully!");
        System.out.println("    ID: " + id + " | Name: " + name + " | Dept: " + dept);
    }

    // ==================== FEATURE 2: Mark Attendance ====================

    private void markAttendance() {
        System.out.println("\n--- Mark Attendance ---");

        int id = readInt("Enter Student ID: ");

        // Retrieve student using HashMap.get() — O(1) lookup
        Student student = students.get(id);
        if (student == null) {
            System.out.println("[!] No student found with ID " + id + ".");
            return;
        }

        System.out.println("    Student: " + student.getName() + " (" + student.getDepartment() + ")");

        String date = readDate("Enter Date (YYYY-MM-DD): ");

        System.out.print("Mark as (1) Present  or  (2) Absent: ");
        int statusChoice = readInt("");
        if (statusChoice != 1 && statusChoice != 2) {
            System.out.println("[!] Invalid status choice. Please enter 1 or 2.");
            return;
        }
        boolean isPresent = (statusChoice == 1);

        // addAttendance() checks for duplicates internally (iterates ArrayList)
        boolean added = student.addAttendance(date, isPresent);
        if (!added) {
            System.out.println("[!] Attendance for " + date + " has already been marked for this student.");
            return;
        }

        saveToCSV();

        System.out.println("[✓] Attendance marked: " + student.getName() + " | " + date + " | " + (isPresent ? "Present" : "Absent"));
    }

    // ==================== FEATURE 3: Calculate Percentage ====================

    private void calculateAttendancePercentage() {
        System.out.println("\n--- Calculate Attendance Percentage ---");

        int id = readInt("Enter Student ID: ");

        Student student = students.get(id);
        if (student == null) {
            System.out.println("[!] No student found with ID " + id + ".");
            return;
        }

        if (student.getTotalSessions() == 0) {
            System.out.println("[!] No attendance records found for " + student.getName() + ".");
            return;
        }

        System.out.println();
        System.out.println("  Student  : " + student.getName() + " (ID: " + id + ")");
        System.out.println("  Dept     : " + student.getDepartment());
        System.out.println("  Total    : " + student.getTotalSessions() + " sessions");
        System.out.println("  Present  : " + student.getPresentCount());
        System.out.println("  Absent   : " + student.getAbsentCount());
        System.out.printf("  Percentage: %.2f%%%n", student.getAttendancePercentage());
    }

    // ==================== FEATURE 4: Display Individual Record ====================

    private void displayStudentRecord() {
        System.out.println("\n--- Display Student Attendance Record ---");

        int id = readInt("Enter Student ID: ");

        Student student = students.get(id);
        if (student == null) {
            System.out.println("[!] No student found with ID " + id + ".");
            return;
        }

        System.out.println();
        System.out.println("  ==========================================");
        System.out.println("  Student ID  : " + student.getStudentId());
        System.out.println("  Name        : " + student.getName());
        System.out.println("  Department  : " + student.getDepartment());
        System.out.println("  ------------------------------------------");
        System.out.println("  Total       : " + student.getTotalSessions() + " sessions");
        System.out.println("  Present     : " + student.getPresentCount());
        System.out.println("  Absent      : " + student.getAbsentCount());
        System.out.printf ("  Percentage  : %.2f%%%n", student.getAttendancePercentage());
        System.out.println("  ------------------------------------------");

        ArrayList<AttendanceRecord> records = student.getAttendanceRecords();
        if (records.isEmpty()) {
            System.out.println("  No attendance history recorded yet.");
        } else {
            System.out.println("  Attendance History:");
            // Iterate ArrayList using enhanced for loop
            for (AttendanceRecord record : records) {
                System.out.println("    " + record.toString());
            }
        }
        System.out.println("  ==========================================");
    }

    // ==================== FEATURE 5: Display All Students ====================

    private void displayAllStudents() {
        System.out.println("\n--- All Registered Students ---");

        if (students.isEmpty()) {
            System.out.println("[!] No students registered yet.");
            return;
        }

        System.out.println();
        System.out.printf("%-6s %-20s %-15s %-8s %-8s %-8s %-10s%n",
                "ID", "Name", "Department", "Total", "Present", "Absent", "Percent");
        System.out.println("-".repeat(80));

        // Iterate over all entries in the HashMap
        for (Map.Entry<Integer, Student> entry : students.entrySet()) {
            Student s = entry.getValue();
            System.out.printf("%-6d %-20s %-15s %-8d %-8d %-8d %.2f%%%n",
                    s.getStudentId(),
                    s.getName(),
                    s.getDepartment(),
                    s.getTotalSessions(),
                    s.getPresentCount(),
                    s.getAbsentCount(),
                    s.getAttendancePercentage());
        }
        System.out.println("-".repeat(80));
        System.out.println("Total students registered: " + students.size());
    }

    // ==================== CSV PERSISTENCE ====================

    /**
     * Saves all student and attendance data to CSV.
     * Format per line: studentId,name,department,date,status
     * Students with no attendance are saved with empty date/status fields.
     */
    private void saveToCSV() {
        try {
            // Create data directory if it doesn't exist
            File dir = new File(DATA_DIR);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            PrintWriter writer = new PrintWriter(new FileWriter(CSV_FILE));

            // Write header
            writer.println("studentId,name,department,date,status");

            for (Student student : students.values()) {
                if (student.getAttendanceRecords().isEmpty()) {
                    // Write student with no attendance records
                    writer.printf("%d,%s,%s,,%n",
                            student.getStudentId(),
                            escapeCsv(student.getName()),
                            escapeCsv(student.getDepartment()));
                } else {
                    // Write one line per attendance record
                    for (AttendanceRecord record : student.getAttendanceRecords()) {
                        writer.printf("%d,%s,%s,%s,%s%n",
                                student.getStudentId(),
                                escapeCsv(student.getName()),
                                escapeCsv(student.getDepartment()),
                                record.getDate(),
                                record.isPresent() ? "P" : "A");
                    }
                }
            }

            writer.close();

        } catch (IOException e) {
            System.out.println("[!] Warning: Could not save data. " + e.getMessage());
        }
    }

    /**
     * Loads student and attendance data from CSV on startup.
     * Handles missing file gracefully.
     */
    private void loadFromCSV() {
        File file = new File(CSV_FILE);
        if (!file.exists()) {
            return; // Fresh start — no data to load
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            boolean firstLine = true;

            while ((line = reader.readLine()) != null) {
                if (firstLine) {
                    firstLine = false; // Skip header
                    continue;
                }

                line = line.trim();
                if (line.isEmpty()) continue;

                String[] parts = line.split(",", -1); // -1 keeps trailing empty strings
                if (parts.length < 5) continue; // Malformed — skip

                try {
                    int id        = Integer.parseInt(parts[0].trim());
                    String name   = parts[1].trim();
                    String dept   = parts[2].trim();
                    String date   = parts[3].trim();
                    String status = parts[4].trim();

                    // Add student to HashMap if not already present
                    if (!students.containsKey(id)) {
                        students.put(id, new Student(id, name, dept));
                    }

                    // Add attendance record if a date exists
                    if (!date.isEmpty()) {
                        boolean present = status.equalsIgnoreCase("P");
                        students.get(id).addAttendance(date, present);
                    }

                } catch (NumberFormatException e) {
                    // Skip malformed lines silently
                }
            }

            if (!students.isEmpty()) {
                System.out.println("[✓] Loaded " + students.size() + " student record(s) from saved data.");
            }

        } catch (IOException e) {
            System.out.println("[!] Warning: Could not load saved data. " + e.getMessage());
        }
    }

    // ==================== INPUT HELPERS ====================

    /** Reads a valid integer from the user. Loops until valid. */
    private int readInt(String prompt) {
        while (true) {
            if (!prompt.isEmpty()) System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("[!] Invalid input. Please enter a whole number.");
                if (!prompt.isEmpty()) System.out.print(prompt);
            }
        }
    }

    /** Reads a non-empty string from the user. Loops until valid. */
    private String readNonEmptyString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("[!] Input cannot be empty. Please try again.");
        }
    }

    /**
     * Reads a date string in YYYY-MM-DD format.
     * Validates format; loops until correct format entered.
     */
    private String readDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.matches("\\d{4}-\\d{2}-\\d{2}")) {
                return input;
            }
            System.out.println("[!] Invalid date format. Please use YYYY-MM-DD (e.g., 2026-11-30).");
        }
    }

    /** Escapes a CSV field value by wrapping in quotes if it contains a comma. */
    private String escapeCsv(String value) {
        if (value.contains(",")) {
            return "\"" + value + "\"";
        }
        return value;
    }
}
