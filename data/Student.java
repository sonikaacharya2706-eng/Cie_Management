package data;

// Assuming you have a base Person class, if not, remove 'extends Person' and update constructor/getters
// public class Student extends Person { 
public class Student {
    private final String usn;
    private final String name;
    private double sgpa = 0.0;
    private final SubjectMarks[] enrolledSubjects;
    private final String section; 

    public Student(String usn, String name, SubjectMarks[] enrolledSubjects) {
        this.usn = usn;
        this.name = name;
        this.enrolledSubjects = enrolledSubjects;
        this.section = determineSection(usn);
    }

    private String determineSection(String rollNumber) {
        if (rollNumber.length() < 10) return "UNKNOWN";
        String suffix = rollNumber.substring(7);
        
        try {
            int num = Integer.parseInt(suffix);
            if (num >= 1 && num <= 64) {
                return "A";
            } else if ((num >= 65 && num <= 125) || num == 400) {
                return "B";
            }
        } catch (NumberFormatException e) {
            return "UNKNOWN";
        }
        return "UNKNOWN";
    }

    public String getID() { return usn; }
    public String getName() { return name; }
    public String getSection() { return section; }
    public SubjectMarks[] getEnrolledSubjects() { return enrolledSubjects; }
    public double getSgpa() { return sgpa; }
    public void setSgpa(double sgpa) { this.sgpa = sgpa; }
}
// Other classes (Semester.java) remain unchanged from the previous solution.