package edu.alexu.smart_hospital.Departments;

public class Cardiology extends Department {

    public Cardiology(String id, String name) {
        super(id, name);
    }

    @Override
    public double getDefaultConsultationFees() {
        return 500.0;
    }
    
}
