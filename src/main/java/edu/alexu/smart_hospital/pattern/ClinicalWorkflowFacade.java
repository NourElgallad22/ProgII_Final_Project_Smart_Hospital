package edu.alexu.smart_hospital.pattern;

import edu.alexu.smart_hospital.billing.BillingService;
import edu.alexu.smart_hospital.exception.HospitalException;
import edu.alexu.smart_hospital.exception.UnauthorizedAccess;
import edu.alexu.smart_hospital.medical.Consultation;
import edu.alexu.smart_hospital.pharmacy.Prescription;
import edu.alexu.smart_hospital.pharmacy.PrescriptionItem;
import edu.alexu.smart_hospital.service.ConsultationService;
import edu.alexu.smart_hospital.service.PharmacyService;

import java.util.List;

public class ClinicalWorkflowFacade {
    private final ConsultationService consultationService;
    private final PharmacyService pharmacyService;
    private final BillingService billingService;
    
    public ClinicalWorkflowFacade(ConsultationService consultationService,PharmacyService pharmacyService,BillingService billingService){
        this.consultationService=consultationService;
        this.pharmacyService=pharmacyService;
        this.billingService=billingService;
    }
    
    //completes prescription and if prescription items provided creates the prescription and sents it to pharma queue
    public Consultation completeVisitAndPrescribe(UserAccess doctor,String consultationId,List<PrescriptionItem> items,double consultationFee)throws HospitalException{
        if(items!=null&&!items.isEmpty()){
            consultationService.createPrescription(doctor,consultationId,items);
        }
        Consultation completed = consultationService.completeConsultation(doctor, consultationId);

        // Auto-create the invoice for this consultation
        try{
            billingService.createInvoice(
                doctor,
                completed.getPatientId(),
                completed.getConsultationId(),
                doctor.getUser().getName(),
                consultationFee
        );}catch(UnauthorizedAccess e){
            System.out.println("Invoice not auto-created for consultation "+completed.getConsultationId()+": "+e.getMessage());
        }
        return completed;
    }
    //dispenses an item from a prescription and updates inventory
    public Prescription dispensePrescriptionItem(UserAccess pharmacist,String prescriptionId,String medicationId,int qty)throws HospitalException{
        Prescription updatedRx=pharmacyService.dispenseItem(pharmacist,prescriptionId,medicationId,qty);
        return updatedRx;
    }
    public int getLowStockAlertCount() throws HospitalException{
        return pharmacyService.getLowStockMedications().size();
    }
    
}
