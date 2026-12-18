package edu.alexu.smart_hospital.gui;

import edu.alexu.smart_hospital.Departments.Department;
import edu.alexu.smart_hospital.exception.ValidationException;
import edu.alexu.smart_hospital.repository.*;
import edu.alexu.smart_hospital.roles.*;
import edu.alexu.smart_hospital.service.*;
import edu.alexu.smart_hospital.Appointment.*;
import edu.alexu.smart_hospital.Queue.*;
import edu.alexu.smart_hospital.pattern.*;


public class AppContext {
    public final Repository<Users,String> userRepo;
    public final Repository<Patient,String> patientRepo;
    public final Repository<Doctor,String> docRepo;
    public final Repository<Department,String> deptRepo;
    
    public final Authorization authService;
    public final PatientService patientService;
    public final DocService docService;
    public final DepService deptService;
    
    public final Repository<Appointment, String> appointmentRepo;
    public final Repository<QueueEntry, String> queueRepo;

    public final AppointmentService appointmentService;
    public final QueueManager queueManager;
    public final TokenGenerator tokenGenerator;
    public final CheckInFacade checkInFacade;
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
            this.appointmentRepo = new FileRepo<>("appointments.dat", Appointment::getAppointmentId);
    this.queueRepo = new FileRepo<>("queue.dat", QueueEntry::getAppointmentId);

    this.appointmentService = new AppointmentService(appointmentRepo);
    this.queueManager = new QueueManager(queueRepo, new PriorityFirst());
    this.tokenGenerator = new TokenGenerator(1); // match your actual constructor
    this.checkInFacade = new CheckInFacade(appointmentService, queueManager, tokenGenerator);
        } catch(ValidationException e) {
            throw new IllegalStateException("Failed to initialize department services",e);
        }
    }
}
