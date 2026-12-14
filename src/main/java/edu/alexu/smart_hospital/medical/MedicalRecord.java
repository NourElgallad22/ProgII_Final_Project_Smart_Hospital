package edu.alexu.smart_hospital.medical;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class MedicalRecord implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private final String recordId;
    private final String patientId;
    private final List<String> allergies;
    private final List<String> consultationIds;
    private final List<String> prescriptionIds;
    
    public MedicalRecord(String recordId,String patientId) {
        this.recordId=recordId;
        this.patientId=patientId;
        this.allergies=new ArrayList<>();
        this.consultationIds=new ArrayList<>();
        this.prescriptionIds=new ArrayList<>();
    }
    
    public String getRecordId() { return recordId;}
    public String getPatientId() { return patientId;}
    public List<String> getAllergies() { return allergies;}
    public void addAllergy(String allergy) {
        if(allergy!=null && !allergy.isBlank() && !allergies.contains(allergy.trim())) {
            allergies.add(allergy.trim());
        }
    }
    public List<String> getConsultationIds() { return consultationIds;}
    public void addConsultationId(String consultationId) {
        if(!consultationIds.contains(consultationId)) {
            consultationIds.add(consultationId);
        }
    }
    public List<String> getPrescriptionIds() { return prescriptionIds;}
    public void addPrescriptionId(String prescriptionId) {
        if(!prescriptionIds.contains(prescriptionId)) {
            prescriptionIds.add(prescriptionId);
        }
    }
    
    
}
