package edu.alexu.smart_hospital.gui;

import edu.alexu.smart_hospital.Departments.Department;
import edu.alexu.smart_hospital.exception.ValidationException;
import edu.alexu.smart_hospital.repository.*;
import edu.alexu.smart_hospital.roles.*;
import edu.alexu.smart_hospital.service.*;
import edu.alexu.smart_hospital.Appointment.*;
import edu.alexu.smart_hospital.Queue.*;
import edu.alexu.smart_hospital.pattern.*;
import edu.alexu.smart_hospital.billing.*;
import edu.alexu.smart_hospital.exception.StorageException;
import edu.alexu.smart_hospital.service.DashboardService; 
import edu.alexu.smart_hospital.service.ReportService; 
import edu.alexu.smart_hospital.medical.*;
import edu.alexu.smart_hospital.pharmacy.*;
import edu.alexu.smart_hospital.service.ConsultationService;
import edu.alexu.smart_hospital.service.PharmacyService;

public class AppContext {
    public final Repository<Users,String> userRepo;
    public final Repository<Patient,String> patientRepo;
    public final Repository<Doctor,String> docRepo;
    public final Repository<Department,String> deptRepo;
    public final Repository<Invoice, String> invoiceRepo;
    public final Repository<PriceCatalogEntry, String> priceRepo;

    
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
    public final BillingService billingService;
    public final PriceCatalog priceCatalog;
    public final DashboardService dashboardService;
    public final ReportService reportService;
    
    public final Repository<MedicalRecord,String> medicalRecordRepo;
    public final Repository<Consultation,String> consultationRepo;
    public final Repository<Prescription,String> prescriptionRepo;
    public final Repository<Medication,String> medicationRepo;

    public final ConsultationService consultationService;
    public final PharmacyService pharmacyService;
   
    public final ClinicalWorkflowFacade clinicalFacade;
    
    public AppContext() {
        this.userRepo = new FileRepo<>("user.dat",Users::getId);
        this.patientRepo = new FileRepo<>("patients.dat",Patient::getId);
        this.docRepo = new FileRepo<>("doctors.dat",Doctor::getId);
        this.deptRepo = new FileRepo<>("departments.dat",Department::getId);
        this.invoiceRepo = new FileRepo<>("invoices.dat", Invoice::getId);
        this.reportService = new ReportService(invoiceRepo);
        this.priceRepo   = new FileRepo<>("pricecatalog.dat", PriceCatalogEntry::getId);
        
        this.billingService = new BillingService(invoiceRepo, patientRepo);
        this.priceCatalog   = new PriceCatalog(priceRepo);
        this.authService = new Authorization(userRepo);
        this.patientService = new PatientService(patientRepo);
        this.docService = new DocService(docRepo,userRepo);
        this.medicalRecordRepo = new FileRepo<>("medical_records.dat", MedicalRecord::getRecordId);
        this.consultationRepo = new FileRepo<>("consultations.dat", Consultation::getConsultationId);
        this.prescriptionRepo = new FileRepo<>("prescriptions.dat", Prescription::getPrescriptionId);
        this.medicationRepo = new FileRepo<>("medications.dat", Medication::getMedicationId);
        
        this.consultationService = new ConsultationService(medicalRecordRepo, consultationRepo, prescriptionRepo);
        this.pharmacyService = new PharmacyService(medicationRepo, prescriptionRepo);

        try {
            this.deptService = new DepService(deptRepo);
            this.appointmentRepo = new FileRepo<>("appointments.dat", Appointment::getAppointmentId);
        this.queueRepo = new FileRepo<>("queue.dat", QueueEntry::getAppointmentId);

        this.appointmentService = new AppointmentService(appointmentRepo, patientRepo);
        this.queueManager = new QueueManager(queueRepo, new PriorityFirst());
this.tokenGenerator = new TokenGenerator(highestTokenNumber(queueRepo));        this.checkInFacade = new CheckInFacade(appointmentService, queueManager, tokenGenerator);
        this.dashboardService = new DashboardService(invoiceRepo, appointmentRepo, queueRepo, patientRepo);   // add this
        
        this.clinicalFacade = new ClinicalWorkflowFacade(
                this.consultationService,
                this.pharmacyService,
                this.billingService,
                this.checkInFacade,
                this.queueManager
            );
        } catch(ValidationException e) {
            throw new IllegalStateException("Failed to initialize department services",e);
        }
    }
    private static int highestTokenNumber(Repository<QueueEntry, String> repo) {
    int max = 0;
    try {
        for (QueueEntry e : repo.findAll()) {
            String t = e.getToken();
            if (t != null && t.startsWith("A-")) {
                try { max = Math.max(max, Integer.parseInt(t.substring(2))); }
                catch (NumberFormatException ignored) {}
            }
        }
    } catch (StorageException ignored) {}
    return max;
}
}
