package edu.alexu.smart_hospital.service;

import edu.alexu.smart_hospital.exception.*;
import edu.alexu.smart_hospital.medical.*;
import edu.alexu.smart_hospital.pattern.UserAccess;
import edu.alexu.smart_hospital.pharmacy.Prescription;
import edu.alexu.smart_hospital.pharmacy.PrescriptionItem;
import edu.alexu.smart_hospital.repository.Repository;
import java.util.List;
import java.util.Optional;
import java.util.ArrayList;

public class ConsultationService {
    private final Repository<MedicalRecord,String> medicalRecordRepo;
    private final Repository<Consultation,String> consultationRepo;
    private final Repository<Prescription,String> prescriptionRepo;
    
    public ConsultationService(Repository<MedicalRecord,String> medicalRecordRepo,Repository<Consultation,String> consultationRepo,Repository<Prescription,String> prescriptionRepo) {
        this.medicalRecordRepo=medicalRecordRepo;
        this.consultationRepo=consultationRepo;
        this.prescriptionRepo=prescriptionRepo;
    }
    
    public MedicalRecord getOrCreateMedRecord(String patientId) throws StorageException {
        List<MedicalRecord> allRecords=medicalRecordRepo.findAll();
        for (MedicalRecord mr:allRecords) {
            if(mr.getPatientId().equals(patientId))
                return mr;
        }
        //not found,create new
        String newId="MR-"+(1001+allRecords.size());
        MedicalRecord newRecord=new MedicalRecord(newId,patientId);
        medicalRecordRepo.save(newRecord);
        return newRecord;
    }
    public void addAllergy(UserAccess user,String patientId,String allergy) throws HospitalException{
        user.checkCanConsult();
        if(allergy==null||allergy.isBlank())
            throw new ValidationException("Allergy cannot be empty.");
        MedicalRecord record=getOrCreateMedRecord(patientId);
        record.addAllergy(allergy);
        medicalRecordRepo.save(record);
    }
    
    public Consultation startConsult(UserAccess user,String patientId,String doctorId,String appointmentId) throws HospitalException{
        user.checkCanConsult();
        if(patientId==null||patientId.isBlank()) 
            throw new ValidationException("Patient ID is required.");
        if(doctorId==null||doctorId.isBlank()) 
            throw new ValidationException("Doctor ID is required.");
        String newId="C-"+(1001+consultationRepo.findAll().size());
        Consultation consult=new Consultation(newId,patientId,doctorId,appointmentId);
        consultationRepo.save(consult);
        MedicalRecord record=getOrCreateMedRecord(patientId);
        record.addConsultationId(newId);
        medicalRecordRepo.save(record);
        return consult;
    }
    public Consultation getConsultationById(String consultationId) throws HospitalException{
        Optional<Consultation> found=consultationRepo.findByID(consultationId);
        if(found.isEmpty())
            throw new EntityNotFound("Consultation with ID: "+consultationId+" not found.");
        return found.get();
    }
    public List<Consultation> getPatientConsultations(String patientId) throws StorageException{
        List<Consultation> result=new ArrayList<>();
        for(Consultation c:consultationRepo.findAll()) {
            if(c.getPatientId().equals(patientId))
                result.add(c);
        }
        return result;
    }
    public void updateConsultationDetails(UserAccess user,String consultationId,String symptoms,VitalSigns vital,String diagnosis,String clinicalNotes) throws HospitalException{
        user.checkCanConsult();
        Consultation c=getConsultationById(consultationId);
        if(c.getStatus()==ConsultationStatus.COMPLETED)
            throw new ValidationException("Cannot edit a completed consultation.");
        c.setSymptoms(symptoms);
        c.setVitalSigns(vital);
        c.setDiagnosis(diagnosis);
        c.setClinicalNotes(clinicalNotes);
        consultationRepo.save(c);
    }
    public void requestMedicalTest(UserAccess user,String consultationId,String testName) throws HospitalException{
        user.checkCanConsult();
        if(testName==null||testName.isEmpty())
            throw new ValidationException("Test name is required.");
        Consultation c=getConsultationById(consultationId);
        consultationRepo.save(c);
    }
    public Prescription createPrescription(UserAccess user,String consultationId,List<PrescriptionItem> items) throws HospitalException{
        user.checkCanConsult();
        if(items==null||items.isEmpty())
            throw new ValidationException("Prescription must be at least one medication.");
        Consultation c=getConsultationById(consultationId);
        String newMxId="MX-"+(1001+prescriptionRepo.findAll().size());
        Prescription mx=new Prescription(newMxId,consultationId,c.getPatientId(),c.getDoctorId());
        for(PrescriptionItem item:items){
            mx.addItem(item);
        }
        prescriptionRepo.save(mx);
        c.setPrescriptionId(newMxId);
        consultationRepo.save(c);
        MedicalRecord record=getOrCreateMedRecord(c.getPatientId());
        record.addPrescriptionId(newMxId);
        medicalRecordRepo.save(record);
        return mx;
    }
    public Consultation completeConsultation(UserAccess user,String consultationId) throws HospitalException{
        user.checkCanConsult();
        Consultation c=getConsultationById(consultationId);
        c.complete();
        consultationRepo.save(c);
        return c;
    } 
    
}
