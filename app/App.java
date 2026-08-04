package app;

import data.SubjectMarks;
import data.Student;
import data.Semester;

import java.util.Scanner;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.util.Random;
import java.util.Arrays;

public class App { 
    
    private Semester[] availableSems; 
    private Semester currentSem; 
    private String currentSection; 
    private Scanner input; 
    
    // Subject Credit Configuration (VTU 2022 Scheme)
    private static final Map<String, int[]> CIE_MAX_CONFIG = new HashMap<>();
    private static final Map<String, Map<String, String[]>> SECTION_CONFIG = new HashMap<>();
    // NEW: Subject names and credits
    private static final String[] ALL_SUBJECT_CODES = { "BCS301", "BCS306A", "BCS302", "BCS304", "BCS303", "BCS358B", "BCSK307" };
    private static final String[] ALL_SUBJECT_NAMES = { "MATHS", "JAVA", "DDCO", "DSA", "OS", "R PROGRAMMING", "SCR" };
    
    // NEW: Credits for each subject (Order matches ALL_SUBJECT_CODES)
    private static final int[] ALL_SUBJECT_CREDITS = { 3, 4, 4, 4, 4, 2, 1 }; 
    
    static {
        System.out.println("\n--- VTU 2022 CIE Marks Application Initializing ---"); 
        
        // [Int1, Int2, Assign1, Assign2, Project, LabTest, Record, Presentation, CREDITS]
        // Note: Raw max marks for these internal components must sum up to a value that normalizes to 50 CIE marks.
        // We will assume a total raw max of 100 for normalization to 50.
        
        CIE_MAX_CONFIG.put("BCS301", new int[]{25, 25, 12, 13, 0, 0, 0, 0, 3}); // Theory (75 raw max)
        CIE_MAX_CONFIG.put("BCS306A", new int[]{25, 25, 0, 0, 25, 50, 25, 0, 4}); // Lab-integrated (150 raw max)
        CIE_MAX_CONFIG.put("BCS302", new int[]{25, 25, 12, 13, 0, 50, 25, 0, 4}); 
        CIE_MAX_CONFIG.put("BCS304", new int[]{25, 25, 12, 13, 0, 50, 25, 0, 4});
        CIE_MAX_CONFIG.put("BCS303", new int[]{25, 25, 12, 13, 0, 50, 25, 0, 4});
        CIE_MAX_CONFIG.put("BCS358B", new int[]{0, 0, 0, 0, 0, 50, 25, 0, 2}); // Lab only (75 raw max)
        CIE_MAX_CONFIG.put("BCSK307", new int[]{0, 0, 0, 0, 0, 0, 25, 25, 1}); // Seminar/Skill (50 raw max)

	Map<String, String[]> javaConfig = new HashMap<>();
        javaConfig.put("A", new String[]{"Ms. Aishwarya K","Mr. Vasanth Nayak"});
        javaConfig.put("B", new String[]{"Ms. Yashaswini K L","Dr. Abhishek S Rao"});
        SECTION_CONFIG.put("BCS306A", javaConfig);

        Map<String, String[]> mathsConfig = new HashMap<>();
        mathsConfig.put("A", new String[]{"Ms. Aishwarya K","Ms. Raksha Salian"});
        mathsConfig.put("B", new String[]{"Ms. Yashaswini K L","Ms. Raksha Salian"});
        SECTION_CONFIG.put("BCS301", mathsConfig);

	Map<String, String[]> ddcoConfig = new HashMap<>();
        ddcoConfig.put("A", new String[]{"Ms. Aishwarya K","Ms. Sadhana B"});
        ddcoConfig.put("B", new String[]{"Ms. Yashaswini K L","Ms. Sadhana B"});
        SECTION_CONFIG.put("BCS302", ddcoConfig);

        Map<String, String[]> dsaConfig = new HashMap<>();
        dsaConfig.put("A", new String[]{"Ms. Aishwarya K","Ms. Shilpa B"});
        dsaConfig.put("B", new String[]{"Ms. Yashaswini K L","Ms. Shilpa B"});
        SECTION_CONFIG.put("BCS304", dsaConfig);
	
        Map<String, String[]> osConfig = new HashMap<>();
        osConfig.put("A", new String[]{"Ms. Aishwarya K","Mr. Ramesh Nayak"});
        osConfig.put("B", new String[]{"Ms. Yashaswini K L","Dr. Narayan Naik"});
        SECTION_CONFIG.put("BCS303", osConfig);

	Map<String, String[]> rConfig = new HashMap<>();
        rConfig.put("A", new String[]{"Ms. Aishwarya K","Mr. Ramesh Nayak"});
        rConfig.put("B", new String[]{"Ms. Yashaswini K L","Ms. Aishwarya K"});
        SECTION_CONFIG.put("BCS358B", rConfig);
	
        Map<String, String[]> scrConfig = new HashMap<>();
        scrConfig.put("A", new String[]{"Ms. Aishwarya K","Mr. Pradeep M"});
        scrConfig.put("B", new String[]{"Ms. Yashaswini K L","Ms. Yashaswini K L"});
        SECTION_CONFIG.put("BCSK307", scrConfig);

    }

    public App() {
        this.availableSems = new Semester[8]; 
        this.input = new Scanner(System.in); 
        loadData();
    }

    public static void main(String[] args) {
        App manager = new App();
        manager.selectSem();
    }
    
    // Helper method to get credits from the config map
    /*private int getSubjectCredits(String code) {
        int[] config = CIE_MAX_CONFIG.get(code);
        return (config != null && config.length > 8) ? config[8] : 0;
    }*/

    // --- REWRITTEN: VTU 2022 Grade Point Mapping ---
    // Takes Total Marks (CIE_normalized_50 + SEE_50 = 100) and returns Grade Point (0-10)
    public int scoreToGradePoint(int totalScore) {
        if (totalScore >= 90) return 10; // S Grade
        if (totalScore >= 80) return 9;  // A Grade
        if (totalScore >= 70) return 8;  // B Grade
        if (totalScore >= 60) return 7;  // C Grade
        if (totalScore >= 50) return 6;  // D Grade
        if (totalScore >= 40) return 4;  // E Grade (Pass with min mark)
        return 0; // F Grade (Fail)
    }
    
    // --- LOAD DATA METHOD (Updates to include SEE marks and credits) ---
    private void loadData() {
        // ... (student map and semester setup remains the same) ...
        Semester sem3 = new Semester(3, "Information Science");
        availableSems[2] = sem3; 

        Map<Integer, String> studentMap = getInitialStudentMap();
        Random rand = new Random();

        try { 
            for (Map.Entry<Integer, String> entry : studentMap.entrySet()) {
                int rollNumber = entry.getKey();
                String name = entry.getValue();
                String usn = generateUSN(rollNumber);

                SubjectMarks[] studentSubjects = createInitialSubjects();
                
                for (int i = 0; i < studentSubjects.length; i++) {
                    String code = ALL_SUBJECT_CODES[i];
                    int[] maxMarks = CIE_MAX_CONFIG.get(code);

                    if (maxMarks == null) continue;

                    // Set unique random CIE marks (same as before)
                    if (maxMarks[0] > 0) studentSubjects[i].setInternal1(rand.nextInt(maxMarks[0] / 3 + 1) + maxMarks[0] * 2 / 3);
                    // ... (rest of internal mark setting code remains) ...
                    if (maxMarks[1] > 0) studentSubjects[i].setInternal2(rand.nextInt(maxMarks[1] / 3 + 1) + maxMarks[1] * 2 / 3);
                    if (maxMarks[2] > 0) studentSubjects[i].setAssignment1(rand.nextInt(maxMarks[2] / 3 + 1) + maxMarks[2] * 2 / 3);
                    if (maxMarks[3] > 0) studentSubjects[i].setAssignment2(rand.nextInt(maxMarks[3] / 3 + 1) + maxMarks[3] * 2 / 3);
                    if (maxMarks[4] > 0) studentSubjects[i].setMiniProject(rand.nextInt(maxMarks[4] / 3 + 1) + maxMarks[4] * 2 / 3);
                    if (maxMarks[5] > 0) studentSubjects[i].setLabTest(rand.nextInt(maxMarks[5] / 3 + 1) + maxMarks[5] * 2 / 3);
                    if (maxMarks[6] > 0) studentSubjects[i].setRecordMarks(rand.nextInt(maxMarks[6] / 3 + 1) + maxMarks[6] * 2 / 3);
                    if (maxMarks[7] > 0) studentSubjects[i].setPresentation(rand.nextInt(maxMarks[7] / 3 + 1) + maxMarks[7] * 2 / 3);

                    // NEW: Set random SEE Marks (Max 50) - generally 60% and above for passing students
                    studentSubjects[i].setSeeMarks(rand.nextInt(21) + 30); // Random SEE 30-50
                }
                
                sem3.addStudent(new Student(usn, name, studentSubjects));
            }

            System.out.println("Loaded " + sem3.getStudentCount() + " students for 3rd Sem with mock CIE/SEE marks.");
        } catch (IllegalArgumentException e) {
            System.err.println("Load Error during student creation: " + e.getMessage());
        }
    }
    
    // --- UPDATED: createInitialSubjects to pass credits ---
    private SubjectMarks[] createInitialSubjects() {
        SubjectMarks[] subjects = new SubjectMarks[ALL_SUBJECT_CODES.length];
        for (int i = 0; i < ALL_SUBJECT_CODES.length; i++) {
            String code = ALL_SUBJECT_CODES[i];
            int credits = ALL_SUBJECT_CREDITS[i]; // Get credits
            subjects[i] = new SubjectMarks(code, credits); // Pass credits
        }
        return subjects;
    }

    // --- REWRITTEN: CIE Calculation (Normalized to 50) ---
    // The CIE marks must be calculated based on the raw score and raw max, 
    // then normalized to a 50-mark scale, ensuring it does not exceed 50.
    public double calculateCIE(SubjectMarks marks, String code) {
        int[] maxMarks = CIE_MAX_CONFIG.get(code);
        if (maxMarks == null) return 0.0;
        
        // Sum all raw marks (Internal, Assignment, Project, Lab, Record, Presentation)
        double rawScore = marks.getInternal1() + marks.getInternal2() + marks.getAssignment1() + 
                          marks.getAssignment2() + marks.getMiniProject() + marks.getLabTest() + 
                          marks.getRecordMarks() + marks.getPresentation();
                          
        double rawMax = 0;
        for (int i = 0; i < 8; i++) { // Sum the first 8 elements (raw max marks)
            rawMax += maxMarks[i]; 
        }
        
        final int CIE_NORM = 50; 
        
        if (rawMax == 0) return 0.0;
        
        // Normalize to 50 marks, then ensure it is capped at 50
        double normalizedCIE = (rawScore / rawMax) * CIE_NORM;
        return Math.min(normalizedCIE, CIE_NORM);
    }

    // --- UPDATED: enterMarks to include SEE Marks ---
    private void enterMarks(Student student) {
        SubjectMarks[] subjects = student.getEnrolledSubjects();
        
        for (int i = 0; i < subjects.length; i++) {
            String code = ALL_SUBJECT_CODES[i];
            String name = ALL_SUBJECT_NAMES[i];
            SubjectMarks marks = subjects[i];
            int[] maxMarks = CIE_MAX_CONFIG.get(code);

            System.out.println("\n--- Entering Marks for " + name + " (" + code + ", " + marks.getCredits() + " Credits) ---");
            
            try { 
                // --- CIE Component Entry (Remains the same as before) ---
                if (code.equals("BCS301")) { // MATHS
                    int maxI1 = maxMarks[0], maxI2 = maxMarks[1], maxA1 = maxMarks[2], maxA2 = maxMarks[3];
                    marks.setInternal1(readMark("Internal 1 (Max " + maxI1 + "): ", maxI1));
                    marks.setInternal2(readMark("Internal 2 (Max " + maxI2 + "): ", maxI2));
                    marks.setAssignment1(readMark("Assignment 1 (Max " + maxA1 + "): ", maxA1));
                    marks.setAssignment2(readMark("Assignment 2 (Max " + maxA2 + "): ", maxA2));
                } // ... (rest of the CIE mark entry logic) ...
                else if (code.equals("BCS306A")) { // JAVA
                    int maxI1 = maxMarks[0], maxI2 = maxMarks[1], maxProj = maxMarks[4], maxLab = maxMarks[5], maxRec = maxMarks[6];
                    marks.setInternal1(readMark("Internal 1 (Max " + maxI1 + "): ", maxI1));
                    marks.setInternal2(readMark("Internal 2 (Max " + maxI2 + "): ", maxI2));
                    marks.setMiniProject(readMark("Mini Project (Max " + maxProj + "): ", maxProj));
                    marks.setLabTest(readMark("Lab Test (Max " + maxLab + "): ", maxLab));
                    marks.setRecordMarks(readMark("Record Marks (Max " + maxRec + "): ", maxRec));
                } else if (code.equals("BCS302") || code.equals("BCS304") || code.equals("BCS303")) { // DDCO, DSA, OS
                    int maxI1 = maxMarks[0], maxI2 = maxMarks[1], maxA1 = maxMarks[2], maxA2 = maxMarks[3], maxLab = maxMarks[5], maxRec = maxMarks[6];
                    marks.setInternal1(readMark("Internal 1 (Max " + maxI1 + "): ", maxI1));
                    marks.setInternal2(readMark("Internal 2 (Max " + maxI2 + "): ", maxI2));
                    marks.setAssignment1(readMark("Assignment 1 (Max " + maxA1 + "): ", maxA1));
                    marks.setAssignment2(readMark("Assignment 2 (Max " + maxA2 + "): ", maxA2));
                    marks.setLabTest(readMark("Lab Test (Max " + maxLab + "): ", maxLab));
                    marks.setRecordMarks(readMark("Record Marks (Max " + maxRec + "): ", maxRec));
                } else if (code.equals("BCS358B")) { // R PROGRAMMING
                    int maxLab = maxMarks[5], maxRec = maxMarks[6];
                    marks.setLabTest(readMark("Lab Test (Max " + maxLab + "): ", maxLab));
                    marks.setRecordMarks(readMark("Record Marks (Max " + maxRec + "): ", maxRec));
                } else if (code.equals("BCSK307")) { // SCR
                    int maxRec = maxMarks[6], maxPres = maxMarks[7];
                    marks.setRecordMarks(readMark("Record Marks (Max " + maxRec + "): ", maxRec));
                    marks.setPresentation(readMark("Presentation (Max " + maxPres + "): ", maxPres));
                }
                
                // --- NEW: SEE Mark Entry (Max 50) ---
                marks.setSeeMarks(readMark("Semester End Exam (SEE) Marks (Max 50): ", 50));
                
            } catch (NumberFormatException e) { 
                System.err.println("Input Error: Enter a valid whole number. Skipping this subject update.");
            } catch (IllegalArgumentException e) { 
                System.err.println("Validation Error: " + e.getMessage() + ". Skipping this subject update.");
            }
        }
        System.out.println("\nMarks (CIE and SEE) updated successfully for " + student.getName() + "!");
    }
    
    // --- UPDATED: generateStudentSGPAAndRemark (SGPA is now VTU-compliant) ---
    private String generateStudentSGPAAndRemark(Student student) {
        
        // This method relies on the SGPA being calculated and set by the CieCalculationWorker (using Helper)
        // when option 4 is run, or calculated here on the fly for option 3.
        
        double studentSGPA = student.getSgpa();
        
        // If SGPA hasn't been calculated (e.g., Option 3 was run directly), calculate it now.
        if (studentSGPA <= 0.0) {
            float totalGradePointsSum = 0.0f;
            int totalCredits = 0;
            
            for (SubjectMarks marks : student.getEnrolledSubjects()) {
                double cieScore = calculateCIE(marks, marks.getSubjectCode());
                int totalScore = (int)Math.round(cieScore) + marks.getSeeMarks();
                int gradePoint = scoreToGradePoint(totalScore);
                
                totalGradePointsSum += (float)marks.getCredits() * gradePoint;
                totalCredits += marks.getCredits();
            }

            if (totalCredits > 0) {
                studentSGPA = totalGradePointsSum / totalCredits;
                student.setSgpa(studentSGPA); // Store it for consistency
            } else {
                return "SGPA Not Calculated: No credits or subject data available.";
            }
        }
        
        // Final Remark Logic (based on VTU-compliant SGPA)
        String remark;
        if (studentSGPA >= 9.0) remark = "OUTSTANDING (S Grade Average). Achieved high distinction.";
        else if (studentSGPA >= 8.0) remark = "VERY GOOD (A/B Grade Average). Strong academic performance.";
        else if (studentSGPA >= 7.0) remark = "GOOD (B/C Grade Average). Satisfactory and above-average performance.";
        else if (studentSGPA >= 6.0) remark = "AVERAGE (D Grade Average). Needs focused effort in weaker subjects.";
        else if (studentSGPA >= 4.0) remark = "PASSING (E Grade Average). Just met minimum requirements. Needs significant improvement.";
        else remark = "FAILING. Urgent academic intervention is recommended.";
        
        return String.format("Aggregate SGPA: %.2f. FINAL REMARK: %s", studentSGPA, remark);
    }
    
    // --- UPDATED: displayFullClassResult (Uses new SGPA logic) ---
    private void displayFullClassResult() {
        
        // 1. Filtering (remains the same)
        List<Student> students = new ArrayList<>();
        for(Student s : currentSem.getStudents()){
            if(s != null && s.getSection().equals(this.currentSection)){
                students.add(s);
            }
        }
        
        if (students.isEmpty()) {
            System.out.println("No students registered for 3rd Sem in Section " + this.currentSection + ".");
            return;
        }
        
        System.out.println("\n--- Starting Concurrent VTU SGPA Calculation for Section " + this.currentSection + " ---");
    
        List<CieCalculationWorker> workers = new ArrayList<>();
        Helper helper = new Helper(this); // Pass 'this' (the App instance) to Helper
        
        // 2. Create and Start Threads (remains the same)
        for (Student s : students) {
            CieCalculationWorker worker = new CieCalculationWorker(s, helper);
            workers.add(worker);
            worker.start();
        }

        // 3. Monitoring & Join (remains the same)
        // ... (Join logic to wait for all threads) ...
        int finishedCount;
        do {
            finishedCount = 0;
            for (CieCalculationWorker worker : workers) {
                if (worker.isAlive()) {
                    System.out.print(".");
                } else {
                    finishedCount++;
                }
            }
            System.out.printf(" (%d/%d finished)%n", finishedCount, workers.size());
            
            try {
                Thread.sleep(1000); 
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

        } while (finishedCount < workers.size());

        try {
            for (CieCalculationWorker worker : workers) {
                worker.join(); 
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("\n--- All calculations complete. Generating VTU 2022 report for Section " + this.currentSection + " ---");

        // 4. Report Generation
        System.out.println("\n--- 3rd SEMESTER CLASS RESULT SUMMARY - SECTION " + this.currentSection + " ---");
        
        // Header Generation (Adding SEE column)
        StringBuilder header = new StringBuilder();
        header.append(String.format("%-12s %-20s", "USN", "Name"));
        for (String code : ALL_SUBJECT_CODES) {
            header.append(String.format(" %-8s", code)); 
        }
        header.append(String.format(" %-6s", "SGPA")); 
        System.out.println(header);
        System.out.println("---------------------------------------------------------------------------------------------------------------------------------");

        // Result Rows
        for (Student s : students) { 
            StringBuilder row = new StringBuilder();
            row.append(String.format("%-12s %-20s", s.getID(), s.getName()));
            
            for (SubjectMarks marks : s.getEnrolledSubjects()) {
                String code = marks.getSubjectCode();
                double cieScore = calculateCIE(marks, code);
                int totalScore = (int)Math.round(cieScore) + marks.getSeeMarks();
                
                // Display Total Score (CIE+SEE), use 'P' for pass status, etc., for a more comprehensive report.
                // For simplicity here, we display the total score.
                row.append(String.format(" %-8d", totalScore)); 
            }
            row.append(String.format(" %-6.2f", s.getSgpa())); 
            System.out.println(row);
        }

        // Overall Remark (Logic remains similar, using the new SGPA values)
        String overallRemark = generateClassRemark(students); 
        System.out.println("\n*** OVERALL CLASS ANALYSIS (SECTION " + this.currentSection + ") ***");
        System.out.println(overallRemark);
    }
    
    // ... (Remaining unchanged methods: getInitialStudentMap, generateUSN, startMenu, etc.) ...
    
    // --- UPDATED: displayStudentMarksStatus (Detailed Report) ---
    private void displayStudentMarksStatus() {
        System.out.print("\nEnter USN to view marks status: ");
        String usn = input.nextLine().toUpperCase();
        int index = currentSem.findStudentIndex(usn);

        if (index == -1 || !currentSem.getStudents()[index].getSection().equals(this.currentSection)) {
            System.out.println("Error: Student with USN " + usn + " not found in Section " + this.currentSection + ".");
            return;
        }

        Student student = currentSem.getStudents()[index];
        System.out.println("\n MARKS STATUS: " + student.getName() + " (" + usn + ") ");
        
        SubjectMarks[] subjects = student.getEnrolledSubjects();

        for (int i = 0; i < subjects.length; i++) {
            String code = ALL_SUBJECT_CODES[i];
            String name = ALL_SUBJECT_NAMES[i];
            SubjectMarks marks = subjects[i];
            int[] maxMarks = CIE_MAX_CONFIG.get(code);
            
            if (maxMarks == null) continue;

            double cieScore = calculateCIE(marks, code);
            int totalScore = (int)Math.round(cieScore) + marks.getSeeMarks();
            int gradePoint = scoreToGradePoint(totalScore);

            System.out.println("\n--- " + name + " (" + code + ", " + marks.getCredits() + " Credits) ---");
            
            // Display Raw CIE Breakdown
            System.out.printf("CIE Score (Normalized): %.2f / 50.00\n", cieScore);
            System.out.printf("SEE Score: %d / 50\n", marks.getSeeMarks());
            System.out.printf("TOTAL SCORE: %d / 100 -> GRADE POINT: %d\n", totalScore, gradePoint);
            
            // Raw Marks Breakdown for Status
            // ... (rest of the raw marks breakdown remains the same) ...
            if (maxMarks[0] > 0) System.out.printf("  Internal 1: %d / %d\n", marks.getInternal1(), maxMarks[0]);
            if (maxMarks[1] > 0) System.out.printf("  Internal 2: %d / %d\n", marks.getInternal2(), maxMarks[1]);
            if (maxMarks[2] > 0) System.out.printf("  Assignment 1: %d / %d\n", marks.getAssignment1(), maxMarks[2]);
            if (maxMarks[3] > 0) System.out.printf("  Assignment 2: %d / %d\n", marks.getAssignment2(), maxMarks[3]);
            if (maxMarks[4] > 0) System.out.printf("  Mini Project: %d / %d\n", marks.getMiniProject(), maxMarks[4]);
            if (maxMarks[5] > 0) System.out.printf("  Lab Test: %d / %d\n", marks.getLabTest(), maxMarks[5]);
            if (maxMarks[6] > 0) System.out.printf("  Record Marks: %d / %d\n", marks.getRecordMarks(), maxMarks[6]);
            if (maxMarks[7] > 0) System.out.printf("  Presentation: %d / %d\n", marks.getPresentation(), maxMarks[7]);
        }
        
        System.out.println("\n==============================================");
        String finalResult = generateStudentSGPAAndRemark(student);
        System.out.println(finalResult);
        System.out.println("==============================================");
    }
    
    // --- Remaining methods from previous solution (getInitialStudentMap, generateUSN, startMenu, etc.) ---
    // ... (These methods are included in the full file but omitted here for brevity) ...

    private Map<Integer, String> getInitialStudentMap() {
        // ... (Student map logic from previous App.java) ...
        Map<Integer, String> studentMap = new HashMap<>();
        
        // --- Section A Data ---
        String[] sectionA = {
            "4CB24IS001,Abhishek H K", "4CB24IS002,Abhishek P K", "4CB24IS003,Adithya Alva",
            "4CB24IS004,Adithya Manju Gouda", "4CB24IS005,Aditya S Rao", "4CB24IS006,Akshitha",
            "4CB24IS007,Anagha H Adiga", "4CB24IS008,Ananya Prabhu", "4CB24IS009,Ananya Prabhu",
            "4CB24IS010,Aneesha", "4CB24IS011,Aniket Sunil Gudigar", "4CB24IS012,Anish Kamath M",
            "4CB24IS013,Anita Anil Kamat", "4CB24IS014,Anusha Anant Shanbhag", "4CB24IS015,Austin Vickson D Souza",
            "4CB24IS016,Avyakth", "4CB24IS017,Ayub Maniyar", "4CB24IS018,Ayush",
            "4CB24IS019,Bharghav B H", "4CB24IS020,Bhoomika Udaya Shanbhag", "4CB24IS021,Chandrika Ramesh Moger",
            "4CB24IS022,Charanya P", "4CB24IS023,Chirag R Nayak", "4CB24IS024,Deeksha G B",
            "4CB24IS025,Deepika Santosh Prabhu", "4CB24IS026,Dhanush", "4CB24IS027,Dhanyashree",
            "4CB24IS028,Dheeraj", "4CB24IS029,Disha P V", "4CB24IS030,Doddamani Hemavathi Raviraj",
            "4CB24IS031,Fathimah Shazna", "4CB24IS032,Gagan Shrikant Naik", "4CB24IS033,Goutam Pujar",
            "4CB24IS034,Goutami Somayya Moger", "4CB24IS035,Hithashree", "4CB24IS036,Ishani Sundara Gowda",
            "4CB24IS037,Jahnavi M", "4CB24IS038,Jeethan K Kumar", "4CB24IS039,Jeevan Chandrahas Naik",
            "4CB24IS040,Jnanesh M", "4CB24IS041,K Mayura Pavanaskar", "4CB24IS042,K S Shravya",
            "4CB24IS043,Kaushal V", "4CB24IS044,Kaushik Shekar Poojary", "4CB24IS045,Kratika Moger",
            "4CB24IS046,Kritharth Jain", "4CB24IS047,Krithi Shetty", "4CB24IS048,M Soumya Pai",
            "4CB24IS049,Mahalaxmi Vishnu Shanbhag", "4CB24IS050,Manish V Jogi", "4CB24IS051,Manisha Mahesh Naik",
            "4CB24IS052,Mayur Shenoy M", "4CB24IS053,Medha Sudhir Bhatkal", "4CB24IS054,Mithali S",
            "4CB24IS055,Moksha", "4CB24IS056,Monalisa Nagesh Siddi", "4CB24IS057,Nikshita Suresh Naik",
            "4CB24IS058,Nisha", "4CB24IS059,P Tejashree", "4CB24IS060,Pallavi",
            "4CB24IS061,Parvathi H C", "4CB24IS062,Pavan", "4CB24IS063,Poorvi",
            "4CB24IS064,Pradhan"
        };

        for (String studentEntry : sectionA) {
            String[] parts = studentEntry.split(",");
            int rollNum = Integer.parseInt(parts[0].trim().substring(7));
            studentMap.put(rollNum, parts[1].trim());
        }

        // --- Section B Data (Existing) ---
        studentMap.put(65, "Prajna");
        studentMap.put(66, "Prajwal"); studentMap.put(67, "Prajwal naik");
        studentMap.put(68, "Pramod"); studentMap.put(69, "Pramod B");
        studentMap.put(70, "Praneeta"); studentMap.put(71, "Prathamesh");
        studentMap.put(72, "Prateeksha"); studentMap.put(73, "Prathwikumar");
        studentMap.put(74, "Prithvi"); studentMap.put(75, "Priya pateel");
        studentMap.put(76, "Punith"); studentMap.put(77, "Raksha");
        studentMap.put(78, "Ramya"); studentMap.put(79, "Rashmi");
        studentMap.put(80, "Sanjunath"); studentMap.put(81, "S nandini");
        studentMap.put(82, "Sachin k"); studentMap.put(83, "Sahana");
        studentMap.put(84, "Sai shiva priya"); studentMap.put(85, "Saiprasad");
        studentMap.put(86, "Sakshi"); studentMap.put(87, "Samarth");
        studentMap.put(88, "Sandhya"); studentMap.put(89, "Sanketh");
        studentMap.put(90, "Satya"); studentMap.put(91, "Satyaprasad");
        studentMap.put(92, "Shamith"); studentMap.put(93, "Sharanya");
        studentMap.put(94, "Shetty apeksha"); studentMap.put(95, "Shraddha");
        studentMap.put(96, "Shrinidhi"); studentMap.put(97, "Shreeya");
        studentMap.put(98, "Shreya"); studentMap.put(99, "Shreyas");
        studentMap.put(100, "Shreyas"); studentMap.put(101, "Shreyash");
        studentMap.put(102, "Shriguru"); studentMap.put(103, "Shrikant");
        studentMap.put(104, "Shyamsundar"); studentMap.put(105, "Sonika");
        studentMap.put(106, "Soukhya"); studentMap.put(107, "Spoorthi");
        studentMap.put(108, "Suksheeth"); studentMap.put(109, "Sumanth");
        studentMap.put(110, "Sumith"); studentMap.put(111, "Tanushri");
        studentMap.put(112, "Tejas"); studentMap.put(113, "Trisha");
        studentMap.put(114, "Vaibhav"); studentMap.put(115, "Vaibhav");
        studentMap.put(116, "Vaibhav"); studentMap.put(117, "Varsha");
        studentMap.put(118, "Veekshith"); studentMap.put(119, "Vidya");
        studentMap.put(120, "Vignesh"); studentMap.put(121, "Vikas");
        studentMap.put(122, "Vinay"); studentMap.put(123, "Vineeth");
        studentMap.put(124, "Vismaya");
        studentMap.put(125, "Yashwant");
        studentMap.put(400, "Manish");
        
        return studentMap;
    }

    private String generateUSN(int rollNumber) {
        return String.format("4CB24IS%03d", rollNumber);
    }
    
    // ... (All other methods like selectSem, startMenu, deleteStudentDetail, readMark, generateClassRemark remain the same) ...
    // Note: The generateClassRemark method implicitly works because it uses the SGPA already calculated by the worker threads.
    
    public void selectSem() {
        while (true) {
            System.out.println("\n--- SEMESTER SELECTION ---");
            System.out.print("Enter Semester or 'exit(0)': ");
            String choice = input.nextLine();

            if (choice.equalsIgnoreCase("0")) {
                System.out.println("Exiting Application.");
                return;
            }

            try {
                int semNum = Integer.parseInt(choice);
                if (semNum == 3 && availableSems[2] != null) {
                    currentSem = availableSems[2];
                } else {
                    System.out.println("Error: Only 3rd Sem data is currently available. Try '3'");
                    continue;
                }
                
                System.out.print("Select Section (A or B): ");
                String sectionChoice = input.nextLine().toUpperCase();

                if (sectionChoice.equals("A") || sectionChoice.equals("B")) {
                    this.currentSection = sectionChoice;
                    System.out.println("Section " + this.currentSection + " selected.");
                    startMenu();
                    return;
                } else {
                    System.out.println("Error: Invalid section choice. Please enter 'A' or 'B'");
                }
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number or 'exit(0)'.");
            }
        }
    }
    
    public void startMenu() {
        while (true) {
            System.out.println("\n==============================================");
            System.out.println("  3rd SEMESTER MENU (" + currentSem.getCourseName() + ")");
            System.out.println("  SECTION: " + this.currentSection);
            System.out.println("==============================================");
            System.out.println("  [1] Add/Update Student Details (USN, Name, Marks)"); 
            System.out.println("  [2] Delete Student Detail");
            System.out.println("  [3] Display Student Marks Status (Detailed Report)");
            System.out.println("  [4] Display Full Class Result (Summary)");
	    System.out.println("  [5] Display Section Faculty/CA Details");
            System.out.println("  [6] Change Semester / Exit");
            System.out.println("----------------------------------------------");
            System.out.print("Enter Choice (1-6): ");

            String choice = input.nextLine();

            switch (choice) {
                case "1": addOrUpdateStudentDetail(); break;
                case "2": deleteStudentDetail(); break;
                case "3": displayStudentMarksStatus(); break;
                case "4": displayFullClassResult(); break;
		case "5":displayFacultyDetails(); // Call new method
                    break;
                case "6":
                    System.out.println("Returning to Semester Selection...");
                    selectSem();
                    return;
                default:
                    System.out.println("Invalid choice. Please enter a number from 1 to 5.");
            }
        }
    }
	private void displayFacultyDetails() {
        System.out.println("\n*** Faculty and Course Administrator Details (Section " + this.currentSection + ") ***");
        System.out.println("------------------------------------------------------------------");
        
        for (String code : ALL_SUBJECT_CODES) {
            int index = Arrays.asList(ALL_SUBJECT_CODES).indexOf(code);
            String name = ALL_SUBJECT_NAMES[index];
            
            System.out.printf("%-15s | ", name + " (" + code + ")");
            
            if (SECTION_CONFIG.containsKey(code)) {
                Map<String, String[]> sectionDetails = SECTION_CONFIG.get(code);
                
                if (sectionDetails.containsKey(this.currentSection)) {
                    String[] details = sectionDetails.get(this.currentSection);
                    String ca = details[0];
                    String faculty = details[1];
                    
                    System.out.printf("CA: %-25s | Faculty: %s\n", ca, faculty);
                } else {
                    System.out.printf("Details N/A for Section %s\n", this.currentSection);
                }
            } else {
                System.out.printf("Configuration not specified.\n");
            }
        }
        System.out.println("------------------------------------------------------------------");
    }
    
    private void addOrUpdateStudentDetail() {
        // ... (Logic for adding/updating student) ...
        System.out.print("Enter USN: ");
        String usn = input.nextLine().toUpperCase();
        int index = currentSem.findStudentIndex(usn);
        Student student;

        if (index == -1) {
            if (currentSem.getStudentCount() >= 200) {
                System.out.println("Error: Maximum student capacity reached for this semester.");
                return;
            }

            System.out.print("USN " + usn + " not found. Enter Name for new student: ");
            String name = input.nextLine();
            SubjectMarks[] subjects = createInitialSubjects();
            student = new Student(usn, name, subjects);
            
            if (!student.getSection().equals(this.currentSection)) {
                 System.out.println("Warning: New student USN " + usn + " belongs to Section " + student.getSection() + ". Current section is " + this.currentSection + ".");
            }
            
            currentSem.addStudent(student);
            System.out.println("New student " + name + " created. Proceeding to mark entry.");
            
        } else {
            student = currentSem.getStudents()[index];
            
            if (!student.getSection().equals(this.currentSection)) {
                System.out.println("Error: Student " + usn + " belongs to Section " + student.getSection() + ", not the currently selected Section " + this.currentSection + ". Operation aborted.");
                return;
            }
            
            System.out.println("\n--- Updating Marks ---");
            System.out.println("Student Name: " + student.getName());
            System.out.println("USN: " + student.getID());
            System.out.println("----------------------");
            System.out.print("Press ENTER to proceed with mark entry for all subjects...");
            input.nextLine(); 
        }
        
        enterMarks(student); 
    }
    
    private void deleteStudentDetail() {
        // ... (Logic for deleting student) ...
        System.out.print("Enter USN of student to delete: ");
        String usn = input.nextLine().toUpperCase();
        int index = currentSem.findStudentIndex(usn);

        if (index == -1) {
            System.out.println("Error: Student with USN " + usn + " not found in 3rd Sem.");
            return;
        }

        Student student = currentSem.getStudents()[index];
        
        if (!student.getSection().equals(this.currentSection)) {
            System.out.println("Error: Student " + usn + " belongs to Section " + student.getSection() + ", not the currently selected Section " + this.currentSection + ". Operation aborted.");
            return;
        }
        
        currentSem.deleteStudent(index);
        System.out.println("Student " + student.getName() + " (" + usn + ") successfully deleted.");
    }
    
    private String generateClassRemark(List<Student> sectionStudents) {
        double totalGradePointsSum = 0.0;
        int totalCredits = 0;

        for (Student s : sectionStudents) {
            if (s.getSgpa() > 0.0) {
                totalGradePointsSum += s.getSgpa() * getTotalCredits(s);
                totalCredits += getTotalCredits(s);
            }
        }

        if (totalCredits == 0) return "No subject evaluation data available.";

        double classAverageSGPA = totalGradePointsSum / totalCredits;
        String remark;
        
        if (classAverageSGPA >= 9.0) remark = "OUTSTANDING. The batch achieved high distinction, indicating exceptional command of the curriculum.";
        else if (classAverageSGPA >= 8.0) remark = "VERY GOOD. Strong overall performance, demonstrating a high level of academic achievement.";
        else if (classAverageSGPA >= 7.0) remark = "GOOD. Performance is satisfactory and above average, meeting most learning objectives.";
        else if (classAverageSGPA >= 6.0) remark = "AVERAGE. Needs concentrated effort to improve scores and achieve higher distinction.";
        else remark = "POOR PERFORMANCE. Immediate and comprehensive academic intervention is critically required.";
        
        return String.format("Aggregate SGPA: %.2f. REMARK: %s", classAverageSGPA, remark);
    }
	private int readMark(String prompt, int max) throws IllegalArgumentException, NumberFormatException {
    System.out.print(prompt);
    int mark = Integer.parseInt(input.nextLine());
    
    // Check for negative marks
    if (mark < 0) {
        throw new IllegalArgumentException("Mark cannot be negative.");
    }
    
    // Check if mark exceeds max
    if (mark > max) {
        throw new IllegalArgumentException("Mark must be between 0 and " + max + ".");
    }
    return mark;
}
    
    private int getTotalCredits(Student student) {
        int credits = 0;
        for (SubjectMarks sm : student.getEnrolledSubjects()) {
            credits += sm.getCredits();
        }
        return credits;
    }
}