package edu.alexu.smart_hospital.pattern;

import edu.alexu.smart_hospital.Departments.*;
import edu.alexu.smart_hospital.exception.ValidationException;

public class DepFactory {
    
    public static Department createDep(String id, String name) throws ValidationException {
        if(name == null || name.isBlank()) {
            throw new ValidationException("Department name cannot be empty.");
        }
        String normalized = name.trim().toLowerCase();
        switch(normalized) {
            case "cardiology":
                return new Cardiology(id,"Cardiology");
            default:
                return new GeneralDep(id,name.trim());
        }
    }
}
