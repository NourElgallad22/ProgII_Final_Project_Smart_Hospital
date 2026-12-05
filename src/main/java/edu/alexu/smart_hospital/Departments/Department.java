package edu.alexu.smart_hospital.Departments;

import java.io.Serializable;

public abstract class Department implements Serializable{
    private String id;
    private String name;

    public Department(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }
    
    public abstract double getDefaultConsultationFees();
    
}
