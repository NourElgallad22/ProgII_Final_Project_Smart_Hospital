package edu.alexu.smart_hospital.pharmacy;

import edu.alexu.smart_hospital.exception.ValidationException;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Prescription implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private final String prescriptionId;
    private final String consultationId;
    private final String patientId;
    private final String doctorId;
    private final LocalDateTime createdAt;
    private final List<PrescriptionItem> items;
    private String pharmacistNotes;
    private PrescriptionStatus status;
    
    public Prescription(String prescriptionId, String consultationId,String patientId,String doctorId) {
        this.prescriptionId=prescriptionId;
        this.consultationId=consultationId;
        this.patientId=patientId;
        this.doctorId=doctorId;
        this.createdAt=LocalDateTime.now();
        this.items=new ArrayList<>();
        this.status=PrescriptionStatus.PENDING;
    }
    
    public String getConsultationId() {
        return consultationId;
    }
    public String getPatientId() {
        return patientId;
    }
    public String getDoctorId() {
        return doctorId;
    }
    public String getPrescriptionId() {
        return prescriptionId;
    }
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    public String getPharmacistNotes() {
        return pharmacistNotes;
    }
    public PrescriptionStatus getStatus() {
        return status;
    }
    public List<PrescriptionItem> getItems() {
        return items;
    }
    public void addItem(PrescriptionItem item) throws ValidationException {
        if(item==null) throw new ValidationException("Prescription item cannot be null.");
        items.add(item);
    }
    public void updateStatusAfterDispensing() throws ValidationException{
        if(items.isEmpty()) return;
        boolean allDispensed=true;
        boolean anyDispensed=false;
        for(PrescriptionItem item: items) {
            if(item.getDispensedQty()>0) anyDispensed=true;
            if(item.getRemainingQty()>0) allDispensed=false;
        }
        PrescriptionStatus next;
        if(allDispensed) {
            next=PrescriptionStatus.DISPENSED;
        } else if(anyDispensed) {
            next=PrescriptionStatus.PARTIALLY_DISPENSED;
        } else {
            next=this.status;
        }
        if(next!=this.status) {
            if(!this.status.canTransitionTo(next)) {
                throw new ValidationException("Invalid status transition from "+status+" to "+next+".");
            }
            this.status=next;
        }
    }
    public void reject(String reason) throws ValidationException{
        if(!this.status.canTransitionTo(PrescriptionStatus.REJECTED))
            throw new ValidationException("Cannot reject a prescription that is currently "+status);
        this.status=PrescriptionStatus.REJECTED;
        this.pharmacistNotes=reason;
    }
    //builder
    public static class Builder{
        private final String prescriptionId;
        private final String consultationId;
        private final String patientId;
        private final String doctorId;
        private final List<PrescriptionItem> items=new ArrayList<>();
        
        public Builder(String prescriptionId,String consultationId,String patientId,String doctorId){
            this.prescriptionId=prescriptionId;
            this.consultationId=consultationId;
            this.patientId=patientId;
            this.doctorId=doctorId;
        }
        public Builder addItem(PrescriptionItem item){
            if(item!=null)
                this.items.add(item);
            return this;
        }
        public Builder addItems(List<PrescriptionItem> items){
            if(items!=null){
                for(PrescriptionItem item:items){
                    if(item!=null)
                        this.items.add(item);
                }
            } return this;
        }
        public Prescription build() throws ValidationException{
            Prescription rx=new Prescription(prescriptionId,consultationId,patientId,doctorId);
            for(PrescriptionItem item:items){
                rx.addItem(item);
            } return rx;
        }
        
    }
    
}
