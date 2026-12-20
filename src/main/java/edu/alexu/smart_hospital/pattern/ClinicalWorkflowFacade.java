package edu.alexu.smart_hospital.pattern;

import edu.alexu.smart_hospital.billing.BillingService;
import edu.alexu.smart_hospital.exception.HospitalException;
import edu.alexu.smart_hospital.exception.UnauthorizedAccess;
import edu.alexu.smart_hospital.medical.Consultation;
import edu.alexu.smart_hospital.pharmacy.Prescription;
import edu.alexu.smart_hospital.pharmacy.PrescriptionItem;
import edu.alexu.smart_hospital.service.ConsultationService;
import edu.alexu.smart_hospital.service.PharmacyService;
import edu.alexu.smart_hospital.Queue.QueueManager;
import edu.alexu.smart_hospital.Queue.QueueStatus;

import java.util.List;

public class ClinicalWorkflowFacade {
    private final ConsultationService consultationService;
    private final PharmacyService pharmacyService;
    private final BillingService billingService;
    private final CheckInFacade checkInFacade;
    private final QueueManager queueManager;
    
    public ClinicalWorkflowFacade(ConsultationService consultationService,PharmacyService pharmacyService,BillingService billingService,CheckInFacade checkInFacade, QueueManager queueManager){
        this.consultationService=consultationService;
        this.pharmacyService=pharmacyService;
        this.billingService=billingService;
        this.checkInFacade = checkInFacade;
        this.queueManager = queueManager;
    }
    
    public Consultation startConsultation(UserAccess doctor, String patientId, String appointmentId)throws HospitalException {
        Consultation consultation=consultationService.startConsult(doctor, patientId, doctor.getUser().getId(),appointmentId);

        if (appointmentId!=null&&!appointmentId.isBlank()&&queueManager!=null) {
            queueManager.transitionEntry(appointmentId,QueueStatus.IN_CONSULTATION);
        }
        return consultation;
    }
    //completes prescription and if prescription items provided creates the prescription and sents it to pharma queue
    public Consultation completeVisitAndPrescribe(UserAccess doctor,String consultationId,List<PrescriptionItem> items,double consultationFee) throws HospitalException {
        if (items!=null&&!items.isEmpty()) {
            consultationService.createPrescription(doctor,consultationId,items);
        }

        Consultation completed=consultationService.completeConsultation(doctor,consultationId);
        //sync QueueEntry and Appointment to COMPLETED
        if (completed.getAppointmentId()!=null&&!completed.getAppointmentId().isBlank()&&checkInFacade!=null) {
            checkInFacade.completeVisit(completed.getAppointmentId());
        }

        try {
            billingService.createInvoice(doctor,completed.getPatientId(),completed.getConsultationId(),doctor.getUser().getName(),consultationFee);
        } catch(UnauthorizedAccess e) {
            System.out.println("Invoice not auto-created for consultation "+completed.getConsultationId()+": "+e.getMessage());
        }

        return completed;
    }
    
    public Prescription dispensePrescriptionItem(UserAccess pharmacist,String prescriptionId,String medicationId,int qty) throws HospitalException {
        return pharmacyService.dispenseItem(pharmacist,prescriptionId,medicationId, qty);
    }

    public int getLowStockAlertCount()throws HospitalException {
        return pharmacyService.getLowStockMedications().size();
    }

}
    

