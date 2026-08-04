package app;

import data.Student;
import data.SubjectMarks;

// This class provides methods used by the threads (workers) to calculate SGPA.
public class Helper {
    
    // Reference to the main App for accessing core calculation logic
    private final App appInstance; 

    public Helper(App app) {
        this.appInstance = app;
    }
    
    // This method now calls the VTU-compliant calculation logic in App.java
    public void generateStudentSGPAAndRemark(Student student) {
        float totalGradePointsSum = 0.0f;
        int totalCredits = 0;
        
        for (SubjectMarks marks : student.getEnrolledSubjects()) {
            // 1. Calculate the final CIE Score (out of 50)
            double cieScore = appInstance.calculateCIE(marks, marks.getSubjectCode());
            
            // 2. Calculate Total Score (CIE + SEE)
            int totalScore = (int)Math.round(cieScore) + marks.getSeeMarks();
            
            // 3. Map Total Score to Grade Point (VTU 2022 Scheme)
            int gradePoint = appInstance.scoreToGradePoint(totalScore);
            
            // 4. Accumulate for SGPA
            totalGradePointsSum += (float)marks.getCredits() * gradePoint;
            totalCredits += marks.getCredits();
        }

        if (totalCredits > 0) {
            double sgpa = totalGradePointsSum / totalCredits;
            student.setSgpa(sgpa);
        } else {
            student.setSgpa(0.0);
        }
    }
}