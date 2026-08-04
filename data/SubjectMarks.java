package data;

public class SubjectMarks {
    private final String subjectCode;
    private final int credits; // NEW: To store subject credits
    private int internal1 = 0;
    private int internal2 = 0;
    private int assignment1 = 0;
    private int assignment2 = 0;
    private int miniProject = 0;
    private int labTest = 0;
    private int recordMarks = 0;
    private int presentation = 0;
    private int seeMarks = 0; // NEW: Semester End Exam marks (Max 50)

    public SubjectMarks(String subjectCode, int credits) { // Updated Constructor
        this.subjectCode = subjectCode;
        this.credits = credits;
    }

    // --- Getters ---
    public String getSubjectCode() { return subjectCode; }
    public int getCredits() { return credits; } // NEW Getter
    public int getInternal1() { return internal1; }
    public int getInternal2() { return internal2; }
    public int getAssignment1() { return assignment1; }
    public int getAssignment2() { return assignment2; }
    public int getMiniProject() { return miniProject; }
    public int getLabTest() { return labTest; }
    public int getRecordMarks() { return recordMarks; }
    public int getPresentation() { return presentation; }
    public int getSeeMarks() { return seeMarks; } // NEW Getter

    // --- Setters ---
    public void setInternal1(int internal1) { this.internal1 = internal1; }
    public void setInternal2(int internal2) { this.internal2 = internal2; }
    public void setAssignment1(int assignment1) { this.assignment1 = assignment1; }
    public void setAssignment2(int assignment2) { this.assignment2 = assignment2; }
    public void setMiniProject(int miniProject) { this.miniProject = miniProject; }
    public void setLabTest(int labTest) { this.labTest = labTest; }
    public void setRecordMarks(int recordMarks) { this.recordMarks = recordMarks; }
    public void setPresentation(int presentation) { this.presentation = presentation; }
    public void setSeeMarks(int seeMarks) { this.seeMarks = seeMarks; } // NEW Setter
}