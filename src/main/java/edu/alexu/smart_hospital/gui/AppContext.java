package edu.alexu.smart_hospital.gui;

import edu.alexu.smart_hospital.Departments.Department;
import edu.alexu.smart_hospital.exception.ValidationException;
import edu.alexu.smart_hospital.repository.*;
import edu.alexu.smart_hospital.roles.*;
import edu.alexu.smart_hospital.service.*;

public class AppContext {
    public final Repository<Users,String> userRepo;
    public final Repository<Patient,String> patientRepo;
    public final Repository<Doctor,String> docRepo;
    public final Repository<Department,String> deptRepo;
    
    public final Authorization authService;
    public final PatientService patientService;
    public final DocService docService;
    public final DepService deptService;
    
    public AppContext() {
        this.userRepo = new FileRepo<>("user.dat",Users::getId);
        this.patientRepo = new FileRepo<>("patients.dat",Patient::getId);
        this.docRepo = new FileRepo<>("doctors.dat",Doctor::getId);
        this.deptRepo = new FileRepo<>("departments.dat",Department::getId);
        
        this.authService = new Authorization(userRepo);
        this.patientService = new PatientService(patientRepo);
        this.docService = new DocService(docRepo,userRepo);
        try {
            this.deptService = new DepService(deptRepo);
        } catch(ValidationException e) {
            throw new IllegalStateException("Failed to initialize de[artment services",e);
        }
    }
}
