import java.util.*;
import java.io.*;
import java.nio.file.*;
import java.nio.file.attribute.*;

// Student class implementing Comparable for natural ordering
class Student implements Comparable<Student> {
    private String rollNo;
    private String name;
    private String course;
    private double marks;
    private char grade;
    
    public Student(String rollNo, String name, String course, double marks) {
        this.rollNo = rollNo;
        this.name = name;
        this.course = course;
        this.marks = marks;
        calculateGrade();
    }
    
    private void calculateGrade() {
        if (marks >= 90) grade = 'A';
        else if (marks >= 80) grade = 'B';
        else if (marks >= 70) grade = 'C';
        else if (marks >= 60) grade = 'D';
        else grade = 'F';
    }
    
    // Getters
    public String getRollNo() { return rollNo; }
    public String getName() { return name; }
    public String getCourse() { return course; }
    public double getMarks() { return marks; }
    public char getGrade() { return grade; }
    
    // Setters
    public void setName(String name) { this.name = name; }
    public void setCourse(String course) { this.course = course; }
    public void setMarks(double marks) { 
        this.marks = marks; 
        calculateGrade();
    }
    
    @Override
    public int compareTo(Student other) {
        return this.rollNo.compareTo(other.rollNo);
    }
    
    @Override
    public String toString() {
        return String.format("Roll No: %-8s | Name: %-20s | Course: %-15s | Marks: %6.2f | Grade: %c",
                           rollNo, name, course, marks, grade);
    }
    
    public String toFileFormat() {
        return rollNo + "," + name + "," + course + "," + marks + "," + grade;
    }
    
    public static Student fromFileFormat(String line) {
        String[] parts = line.split(",");
        if (parts.length == 5) {
            Student student = new Student(parts[0], parts[1], parts[2], Double.parseDouble(parts[3]));
            return student;
        }
        return null;
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Student student = (Student) obj;
        return rollNo.equals(student.rollNo);
    }
    
    @Override
    public int hashCode() {
        return rollNo.hashCode();
    }
}

// Comparator classes for different sorting criteria
class MarksComparator implements Comparator<Student> {
    @Override
    public int compare(Student s1, Student s2) {
        return Double.compare(s2.getMarks(), s1.getMarks()); // Descending order
    }
}

class NameComparator implements Comparator<Student> {
    @Override
    public int compare(Student s1, Student s2) {
        return s1.getName().compareToIgnoreCase(s2.getName());
    }
}

class CourseComparator implements Comparator<Student> {
    @Override
    public int compare(Student s1, Student s2) {
        int courseCompare = s1.getCourse().compareToIgnoreCase(s2.getCourse());
        if (courseCompare == 0) {
            return Double.compare(s2.getMarks(), s1.getMarks());
        }
        return courseCompare;
    }
}

// Main Student Management System
public class StudentRecordManagementSystem {
    private Map<String, Student> studentMap; // For fast lookup by roll number
    private List<Student> studentList;       // For sorting and iteration
    private static final String FILE_NAME = "students.txt";
    private static final String RAF_FILE_NAME = "students_raf.txt";
    
    public StudentRecordManagementSystem() {
        studentMap = new HashMap<>();
        studentList = new ArrayList<>();
        loadStudentsFromFile();
        initializeRAF();
    }
    
    // Load students from text file at startup
    private void loadStudentsFromFile() {
        File file = new File(FILE_NAME);
        
        // Display file attributes
        displayFileAttributes(file);
        
        if (!file.exists()) {
            System.out.println("Student file not found. Creating new file...");
            createSampleData();
            return;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int count = 0;
            while ((line = reader.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    Student student = Student.fromFileFormat(line);
                    if (student != null) {
                        studentMap.put(student.getRollNo(), student);
                        studentList.add(student);
                        count++;
                    }
                }
            }
            System.out.println("Loaded " + count + " student records from file.");
        } catch (IOException e) {
            System.out.println("Error reading student file: " + e.getMessage());
        }
    }
    
    // Display file attributes using File class
    private void displayFileAttributes(File file) {
        System.out.println("\n=== FILE ATTRIBUTES ===");
        if (file.exists()) {
            System.out.println("File Name: " + file.getName());
            System.out.println("Absolute Path: " + file.getAbsolutePath());
            System.out.println("File Size: " + file.length() + " bytes");
            System.out.println("Last Modified: " + new Date(file.lastModified()));
            System.out.println("Readable: " + file.canRead());
            System.out.println("Writable: " + file.canWrite());
            System.out.println("Executable: " + file.canExecute());
            System.out.println("Is Directory: " + file.isDirectory());
        } else {
            System.out.println("File does not exist.");
        }
        System.out.println("=======================\n");
    }
    
    // Initialize RandomAccessFile with sample data
    private void initializeRAF() {
        try (RandomAccessFile raf = new RandomAccessFile(RAF_FILE_NAME, "rw")) {
            // Write header
            raf.writeBytes("Student Records (Fixed Length)\n");
            
            // Write each student record at fixed positions
            for (Student student : studentList) {
                String record = String.format("%-8s|%-20s|%-15s|%6.2f|%c",
                    student.getRollNo(), student.getName(), student.getCourse(),
                    student.getMarks(), student.getGrade());
                raf.writeBytes(record + "\n");
            }
        } catch (IOException e) {
            System.out.println("Error initializing RandomAccessFile: " + e.getMessage());
        }
    }
    
    // Create sample data if file doesn't exist
    private void createSampleData() {
        Student[] sampleStudents = {
            new Student("S001", "John Doe", "Computer Science", 85.5),
            new Student("S002", "Jane Smith", "Mathematics", 92.0),
            new Student("S003", "Bob Johnson", "Physics", 78.5),
            new Student("S004", "Alice Brown", "Chemistry", 88.0),
            new Student("S005", "Charlie Wilson", "Computer Science", 76.0),
            new Student("S006", "Diana Lee", "Biology", 94.5),
            new Student("S007", "Michael Chen", "Mathematics", 81.5),
            new Student("S008", "Sarah Miller", "Physics", 89.0)
        };
        
        for (Student student : sampleStudents) {
            studentMap.put(student.getRollNo(), student);
            studentList.add(student);
        }
        saveStudentsToFile();
        System.out.println("Created sample data with " + sampleStudents.length + " students.");
    }
    
    // Save students to file
    public void saveStudentsToFile() {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (Student student : studentList) {
                writer.println(student.toFileFormat());
            }
            System.out.println("Student records saved to file successfully.");
        } catch (IOException e) {
            System.out.println("Error saving student records: " + e.getMessage());
        }
    }
    
    // Add new student
    public void addStudent(String rollNo, String name, String course, double marks) {
        if (studentMap.containsKey(rollNo)) {
            System.out.println("Error: Student with roll number " + rollNo + " already exists!");
            return;
        }
        Student student = new Student(rollNo, name, course, marks);
        studentMap.put(rollNo, student);
        studentList.add(student);
        System.out.println("Student added successfully: " + name);
    }
    
    // View all students using Iterator
    public void viewAllStudents() {
        System.out.println("\n=== ALL STUDENTS ===");
        Iterator<Student> iterator = studentList.iterator();
        int count = 0;
        while (iterator.hasNext()) {
            System.out.println(iterator.next());
            count++;
        }
        System.out.println("Total students: " + count);
    }
    
    // View students sorted by marks using Comparator
    public void viewStudentsSortedByMarks() {
        System.out.println("\n=== STUDENTS SORTED BY MARKS (DESCENDING) ===");
        List<Student> sortedList = new ArrayList<>(studentList);
        sortedList.sort(new MarksComparator());
        
        Iterator<Student> iterator = sortedList.iterator();
        while (iterator.hasNext()) {
            System.out.println(iterator.next());
        }
    }
    
    // View students sorted by name
    public void viewStudentsSortedByName() {
        System.out.println("\n=== STUDENTS SORTED BY NAME ===");
        List<Student> sortedList = new ArrayList<>(studentList);
        sortedList.sort(new NameComparator());
        
        Iterator<Student> iterator = sortedList.iterator();
        while (iterator.hasNext()) {
            System.out.println(iterator.next());
        }
    }
    
    // View students sorted by course and marks
    public void viewStudentsSortedByCourse() {
        System.out.println("\n=== STUDENTS SORTED BY COURSE AND MARKS ===");
        List<Student> sortedList = new ArrayList<>(studentList);
        sortedList.sort(new CourseComparator());
        
        Iterator<Student> iterator = sortedList.iterator();
        while (iterator.hasNext()) {
            System.out.println(iterator.next());
        }
    }
    
    // Search student by roll number
    public void searchStudent(String rollNo) {
        Student student = studentMap.get(rollNo);
        if (student != null) {
            System.out.println("\n=== STUDENT FOUND ===");
            System.out.println(student);
        } else {
            System.out.println("Student with roll number " + rollNo + " not found!");
        }
    }
    
    // Update student information
    public void updateStudent(String rollNo, String name, String course, double marks) {
        Student student = studentMap.get(rollNo);
        if (student != null) {
            student.setName(name);
            student.setCourse(course);
            student.setMarks(marks);
            System.out.println("Student information updated successfully.");
        } else {
            System.out.println("Student with roll number " + rollNo + " not found!");
        }
    }
    
    // Delete student
    public void deleteStudent(String rollNo) {
        Student student = studentMap.remove(rollNo);
        if (student != null) {
            studentList.remove(student);
            System.out.println("Student deleted successfully: " + student.getName());
        } else {
            System.out.println("Student with roll number " + rollNo + " not found!");
        }
    }
    
    // Demonstrate RandomAccessFile for random reading
    public void demonstrateRandomAccess() {
        System.out.println("\n=== RANDOM ACCESS FILE DEMONSTRATION ===");
        try (RandomAccessFile raf = new RandomAccessFile(RAF_FILE_NAME, "r")) {
            // Skip header
            raf.readLine();
            
            // Read records at specific positions
            long recordLength = 60; // Approximate length of each record
            int totalRecords = studentList.size();
            
            if (totalRecords > 0) {
                // Read first record
                System.out.println("First record:");
                raf.seek(raf.getFilePointer());
                System.out.println(raf.readLine());
                
                // Read middle record
                if (totalRecords >= 3) {
                    System.out.println("\nMiddle record (position 3):");
                    raf.seek(30 + (recordLength * 2)); // Skip header and first two records
                    System.out.println(raf.readLine());
                }
                
                // Read last record
                System.out.println("\nLast record:");
                raf.seek(30 + (recordLength * (totalRecords - 1)));
                System.out.println(raf.readLine());
                
                // Read specific record by position
                System.out.println("\nReading record at position 2:");
                raf.seek(30 + recordLength); // Skip header and first record
                System.out.println(raf.readLine());
            }
            
        } catch (IOException e) {
            System.out.println("Error in random access demonstration: " + e.getMessage());
        }
    }
    
    // Display statistics
    public void displayStatistics() {
        System.out.println("\n=== STATISTICS ===");
        System.out.println("Total Students: " + studentList.size());
        
        if (!studentList.isEmpty()) {
            double totalMarks = 0;
            Map<String, Integer> courseCount = new HashMap<>();
            Map<Character, Integer> gradeCount = new HashMap<>();
            
            Iterator<Student> iterator = studentList.iterator();
            while (iterator.hasNext()) {
                Student student = iterator.next();
                totalMarks += student.getMarks();
                
                // Count by course
                courseCount.merge(student.getCourse(), 1, Integer::sum);
                
                // Count by grade
                gradeCount.merge(student.getGrade(), 1, Integer::sum);
            }
            
            System.out.printf("Average Marks: %.2f\n", totalMarks / studentList.size());
            
            System.out.println("\nStudents by Course:");
            for (Map.Entry<String, Integer> entry : courseCount.entrySet()) {
                System.out.println("  " + entry.getKey() + ": " + entry.getValue() + " students");
            }
            
            System.out.println("\nStudents by Grade:");
            for (Map.Entry<Character, Integer> entry : gradeCount.entrySet()) {
                System.out.println("  Grade " + entry.getKey() + ": " + entry.getValue() + " students");
            }
        }
    }
    
    // Main menu and application loop
    public void run() {
        Scanner scanner = new Scanner(System.in);
        
        while (true) {
            System.out.println("\n=== STUDENT RECORD MANAGEMENT SYSTEM ===");
            System.out.println("1. View All Students");
            System.out.println("2. View Students Sorted by Marks");
            System.out.println("3. View Students Sorted by Name");
            System.out.println("4. View Students Sorted by Course");
            System.out.println("5. Add New Student");
            System.out.println("6. Search Student");
            System.out.println("7. Update Student");
            System.out.println("8. Delete Student");
            System.out.println("9. Display Statistics");
            System.out.println("10. Demonstrate Random Access File");
            System.out.println("11. Display File Attributes");
            System.out.println("12. Save and Exit");
            System.out.print("Choose an option: ");
            
            try {
                int choice = scanner.nextInt();
                scanner.nextLine(); // Consume newline
                
                switch (choice) {
                    case 1:
                        viewAllStudents();
                        break;
                    case 2:
                        viewStudentsSortedByMarks();
                        break;
                    case 3:
                        viewStudentsSortedByName();
                        break;
                    case 4:
                        viewStudentsSortedByCourse();
                        break;
                    case 5:
                        System.out.print("Enter Roll No: ");
                        String rollNo = scanner.nextLine();
                        System.out.print("Enter Name: ");
                        String name = scanner.nextLine();
                        System.out.print("Enter Course: ");
                        String course = scanner.nextLine();
                        System.out.print("Enter Marks: ");
                        double marks = scanner.nextDouble();
                        scanner.nextLine();
                        addStudent(rollNo, name, course, marks);
                        break;
                    case 6:
                        System.out.print("Enter Roll No to search: ");
                        String searchRollNo = scanner.nextLine();
                        searchStudent(searchRollNo);
                        break;
                    case 7:
                        System.out.print("Enter Roll No to update: ");
                        String updateRollNo = scanner.nextLine();
                        System.out.print("Enter New Name: ");
                        String newName = scanner.nextLine();
                        System.out.print("Enter New Course: ");
                        String newCourse = scanner.nextLine();
                        System.out.print("Enter New Marks: ");
                        double newMarks = scanner.nextDouble();
                        scanner.nextLine();
                        updateStudent(updateRollNo, newName, newCourse, newMarks);
                        break;
                    case 8:
                        System.out.print("Enter Roll No to delete: ");
                        String deleteRollNo = scanner.nextLine();
                        deleteStudent(deleteRollNo);
                        break;
                    case 9:
                        displayStatistics();
                        break;
                    case 10:
                        demonstrateRandomAccess();
                        break;
                    case 11:
                        displayFileAttributes(new File(FILE_NAME));
                        break;
                    case 12:
                        saveStudentsToFile();
                        System.out.println("Thank you for using Student Record Management System!");
                        scanner.close();
                        return;
                    default:
                        System.out.println("Invalid option! Please try again.");
                }
            } catch (InputMismatchException e) {
                System.out.println("Invalid input! Please enter a number.");
                scanner.nextLine(); // Clear invalid input
            } catch (Exception e) {
                System.out.println("An error occurred: " + e.getMessage());
            }
        }
    }
    
    public static void main(String[] args) {
        StudentRecordManagementSystem system = new StudentRecordManagementSystem();
        
        // Add shutdown hook to save data on unexpected termination
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\nSaving data before shutdown...");
            system.saveStudentsToFile();
        }));
        
        system.run();
    }
}
