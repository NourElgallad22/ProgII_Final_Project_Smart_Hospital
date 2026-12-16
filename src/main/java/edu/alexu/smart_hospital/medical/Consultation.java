package edu.alexu.smart_hospital.medical;

import edu.alexu.smart_hospital.exception.ValidationException;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Consultation implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private final String consultationId;
    private final String patientId;
    private final String doctorId;
    private String appointmentId;
    private final LocalDateTime dateTime;
    
    private String symptoms;
    private VitalSigns vital;
    private String diagnosis;
    private String clinicalNotes;
    private final List<String> requestedTests;
    private String prescriptionId;
    private ConsultationStatus status;
    
    public Consultation(String consultationId, String patientId,String doctorId,String appointmentId) {
        this.consultationId=consultationId;
        this.patientId=patientId;
        this.doctorId=doctorId;
        this.appointmentId=appointmentId;
        this.dateTime=LocalDateTime.now();
        this.requestedTests=new ArrayList<>();
        this.status=ConsultationStatus.IN_PROGRESS;     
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
    public String getAppointmentId() {
        return appointmentId;
    }
    public LocalDateTime getDateTime() {
        return dateTime;
    }
    public String getSymptoms() {
        return symptoms;
    }
    public void setSymptoms(String symptoms) {
        this.symptoms=symptoms;
    } 
    public VitalSigns getVitalSigns() {
        return vital;
    }
    public void setVitalSigns(VitalSigns vital) {
        this.vital=vital;
    }
    public String getDiagnosis() {
        return diagnosis;
    }
    public void setDiagnosis(String diagnosis) throws ValidationException{
        if(diagnosis==null||diagnosis.isBlank()) {
            throw new ValidationException("Diagnosis cannot be empty.");
        }
        this.diagnosis=diagnosis;
    }
    public String getClinicalNotes() {
        return clinicalNotes;
    }
    public void setClinicalNotes(String clinicalNotes) {
        this.clinicalNotes=clinicalNotes;
    }
    public List<String> getRequestedTests() {
        return requestedTests;
    }
    public void addRequestedTest(String testName) {
        if(testName!=null &&!testName.isBlank())
            requestedTests.add(testName.trim());
    }
    public String getPrescriptionId() {
        return prescriptionId;
    }
    public void setPrescriptionId(String prescriptionId) {
        this.prescriptionId=prescriptionId;
    }
    public ConsultationStatus getStatus() {
        return status;
    }
    public void complete() throws ValidationException {
        if(!status.canTransitionTo(ConsultationStatus.COMPLETED))
            throw new ValidationException("Cannot complete a consultation that is already "+status+".");
        if(diagnosis==null||diagnosis.isBlank())
            throw new ValidationException("Cannot complete a consultation without a diagnosis.");
        this.status=ConsultationStatus.COMPLETED;
    }
    
    
    
    






}
