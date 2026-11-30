# Student Attendance System

A console-based Student Attendance Management System developed using Java and the Java Collection Framework.

## Features

- Add students with Student ID, Name and Department.
- Mark attendance as Present or Absent.
- Prevent duplicate attendance entries for the same date.
- Calculate attendance percentage for individual students.
- Display individual attendance records.
- Display all registered students.
- Save and load attendance records using CSV file persistence.

## Technologies Used

- Java
- Java Collection Framework
- HashMap
- ArrayList
- File Handling
- CSV (Comma-Separated Values)

## Collection Framework Used

### HashMap

A `HashMap<Integer, Student>` is used to store student details using Student ID as the key.

### ArrayList

An `ArrayList<AttendanceRecord>` is used within the Student class to maintain attendance records for each student.

## Project Structure

```text
StudentAttendanceSystem/
├── .gitignore
├── README.md
├── src/
│   ├── AttendanceRecord.java
│   ├── AttendanceSystem.java
│   ├── Main.java
│   └── Student.java
├── data/
└── out/
```

## How to Run

### 1. Compile

Run the following command from the project root:

```bash
javac -d out src/AttendanceRecord.java src/Student.java src/AttendanceSystem.java src/Main.java
```

### 2. Execute

```bash
java -cp out Main
```

## Menu Options

1. Add Student
2. Mark Attendance
3. Calculate Attendance Percentage
4. Display Attendance Records
5. Display All Students
6. Exit

## Project Purpose

This project demonstrates the practical application of Java Collection Framework concepts, object-oriented programming, basic file handling, and data management through a console-based application.
