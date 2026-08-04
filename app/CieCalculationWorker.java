package app;

import data.Student;

public class CieCalculationWorker extends Thread {
    private final Student student;
    private final Helper helper;

    public CieCalculationWorker(Student s, Helper h) {
        super("Calc-Worker-" + s.getID());
        this.student = s;
        this.helper = h;
    }

    @Override
    public void run() {
        try {
            // Simulate calculation time
            Thread.sleep(500); 
            
            // Calls the Helper method which implements the VTU SGPA logic
            helper.generateStudentSGPAAndRemark(student);
            
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println(getName() + " was interrupted.");
        }
    }
}