package data;

//import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;

public class Semester {
    //private final int semNumber;
    private final String courseName;
    private Student[] students;
    private int studentCount;
    private static final int MAX_STUDENTS = 200; // Increased capacity for A and B

    public Semester(int semNumber, String courseName) {
        //this.semNumber = semNumber;
        this.courseName = courseName;
        this.students = new Student[MAX_STUDENTS];
        this.studentCount = 0;
    }

    public void addStudent(Student student) {
        if (studentCount < MAX_STUDENTS) {
            students[studentCount++] = student;
        } else {
            throw new IllegalArgumentException("Semester capacity reached.");
        }
    }
    
    public void deleteStudent(int index) {
        if (index >= 0 && index < studentCount) {
            // Shift elements to the left to fill the gap
            System.arraycopy(students, index + 1, students, index, studentCount - 1 - index);
            students[--studentCount] = null; // Clear the last element and decrement count
        }
    }

    public int findStudentIndex(String usn) {
        for (int i = 0; i < studentCount; i++) {
            if (students[i] != null && students[i].getID().equalsIgnoreCase(usn)) {
                return i;
            }
        }
        return -1;
    }

    public Student[] getStudents() {
        // Returns the underlying array, potentially with nulls at the end
        return students;
    }
    
    public List<Student> getAllStudents() {
        // Returns only the valid student objects in a List
        List<Student> list = new ArrayList<>();
        for (int i = 0; i < studentCount; i++) {
            list.add(students[i]);
        }
        return list;
    }

    public int getStudentCount() {
        return studentCount;
    }

    public String getCourseName() {
        return courseName;
    }
}