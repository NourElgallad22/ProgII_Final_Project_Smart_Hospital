package edu.alexu.smart_hospital.pattern;

import edu.alexu.smart_hospital.exception.ValidationException;
import edu.alexu.smart_hospital.roles.*;
import edu.alexu.smart_hospital.Departments.Department;
import java.time.*;

public class UserFactory {
    public static Users createStaffUser(Roles role, String id, String name, String phone, String username, String password) throws ValidationException {
        if(role == null) {
            throw new ValidationException("User role cannot be null.");
        }
        switch(role) {
            case ADMIN: return new Admin(id,name,phone,username,password,role);
            case RECEPTIONIST: return new Receptionist(id,name,phone,username,password,role);
            case PHARMACIST: return new Pharmacist(id,name,phone,username,password,role);
            case ACCOUNTANT: return new Accountant(id,name,phone,username,password,role);
            default: throw new ValidationException("Cannot create Doctor or Patient.");
        }
    }
    
    public static Patient createPatient(String id, String name, String phone, String address, LocalDate DOB, String emergencyContact) {
        return new Patient(id,name,phone,address,DOB,emergencyContact);
    }
    
    public static Doctor createDoctor(String id, String name, String phone, String username, String password,
            Department department, String specialty, double consultationFee,
            int duration, LocalTime start, LocalTime end) {
        return new Doctor(department,specialty,consultationFee,duration,start,end,id,name,phone,username,password,Roles.DOCTOR);
    }
}
