package edu.alexu.smart_hospital.Departments;

public class GeneralDep extends Department{

    public GeneralDep(String id, String name) {
        super(id, name);
    }

    @Override
    public double getDefaultConsultationFees() {
        return 450.0;
    }
    
}
