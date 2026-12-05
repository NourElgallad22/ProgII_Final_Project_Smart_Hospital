package edu.alexu.smart_hospital.service;

import edu.alexu.smart_hospital.exception.*;
import edu.alexu.smart_hospital.pattern.*;
import edu.alexu.smart_hospital.repository.Repository;
import edu.alexu.smart_hospital.roles.Patient;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

public class PatientService {
    private final Repository<Patient,String> patientRepo;

    public PatientService(Repository<Patient, String> patientRepo) {
        this.patientRepo = patientRepo;
    }
    
    public Patient register(UserAccess user, String name, String phone, String address, LocalDate DOB, String emergencyContact) throws HospitalException {
        user.checkCanManagePatients();
        if(name == null || name.isBlank()) throw new ValidationException("Patient Name Required.");
        if(phone == null || !phone.matches("\\d{10,15}")) throw new ValidationException("Valid Phone Number (10-15 digits) is required.");
        if(DOB == null || DOB.isAfter(LocalDate.now())) throw new ValidationException("Invalid Date of Birth.");
        boolean exists = patientRepo.findAll().stream().anyMatch(p -> p.getPhone().equals(phone));
        if(exists) throw new ValidationException("A patient with this phone number already exists.");
        String newId = "P-"+(1001 + patientRepo.findAll().size());
        Patient patient = UserFactory.createPatient(newId, name, phone, address, DOB, emergencyContact);
        patientRepo.save(patient);
        return patient;
    }
    
    public List<Patient> search(String key) throws StorageException {
        String q = (key == null) ? "" : key.toLowerCase().trim();
        return patientRepo.findAll().stream().filter(p -> p.getId().toLowerCase().contains(q) 
                                                            || p.getName().toLowerCase().contains(q)
                                                            || p.getPhone().contains(q)).collect(Collectors.toList());
    }
    
    public Patient getPatientByID(String id) throws HospitalException {
        return patientRepo.findByID(id).orElseThrow(() -> new EntityNotFound("Patient with ID: "+id+" not found."));
    }
    
    public Patient updatePatient(UserAccess user, String id, String name, String phone, String address, LocalDate DOB, String emergencyContact) throws HospitalException {
        user.checkCanManagePatients();
        Patient existing = getPatientByID(id);
        if(name == null || name.isBlank()) throw new ValidationException("Patient name cannot be empty.");
        if(phone == null || !phone.matches("\\d{10,15}")) throw new ValidationException("Valid phone number (10-15 digits) is required.");
        existing.setName(name);
        existing.setPhone(phone);
        existing.setAddress(address);
        existing.setDOB(DOB);
        existing.setEmergencyContact(emergencyContact);
        patientRepo.save(existing);
        return existing;
    }
}
