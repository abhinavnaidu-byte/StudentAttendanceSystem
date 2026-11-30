/**
 * Main entry point for the Student Attendance System.
 * Run this class to start the application.
 *
 * Compile:  javac -d out src\AttendanceRecord.java src\Student.java src\AttendanceSystem.java src\Main.java
 * Run:      java -cp out Main
 *
 * (Both commands must be run from the StudentAttendanceSystem\ directory)
 */
public class Main {

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("   Student Attendance System v1.0       ");
        System.out.println("   Using Java Collection Framework      ");
        System.out.println("========================================");

        AttendanceSystem system = new AttendanceSystem();
        system.start();
    }
}
