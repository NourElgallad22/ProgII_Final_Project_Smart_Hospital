package edu.alexu.smart_hospital.service;

import edu.alexu.smart_hospital.Departments.Department;
import edu.alexu.smart_hospital.exception.*;
import edu.alexu.smart_hospital.pattern.*;
import edu.alexu.smart_hospital.repository.Repository;
import edu.alexu.smart_hospital.roles.Doctor;
import edu.alexu.smart_hospital.roles.Users;
import java.time.LocalTime;
import java.util.List;

public class DocService {

    private final Repository<Doctor, String> docRepo;
    private final Repository<Users, String> userRepo;

    public DocService(Repository<Doctor, String> docRepo, Repository<Users, String> userRepo) {
        this.docRepo = docRepo;
        this.userRepo = userRepo;
    }

    public Doctor addDoc(UserAccess user, String name, String phone, String username, String password, Department dept, String specialty, double fee, int duration, LocalTime start, LocalTime end) throws HospitalException {
        user.checkCanManageDoc();
        if (name == null || name.isBlank()) {
            throw new ValidationException("Doctor name is required.");
        }
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            throw new ValidationException("Doctor username and password are required.");
        }
        boolean usernameExists = userRepo.findAll().stream().anyMatch(u -> username.equalsIgnoreCase(u.getUsername()));
        if (usernameExists) {
            throw new ValidationException("Username '" + username + "' is already taken");
        }
        if (dept == null) {
            throw new ValidationException("Department must be selected.");
        }
        if (fee < 0) {
            throw new ValidationException("Consultation fee cannot be negative.");
        }
        if (!end.isAfter(start)) {
            throw new ValidationException("End time must be after start time.");
        }

        String newId = "DR-" + (101 + docRepo.findAll().size());
        Doctor doctor = UserFactory.createDoctor(newId, name, phone, username, password, dept, specialty, fee, duration, start, end);
        docRepo.save(doctor);
        userRepo.save(doctor);
        return doctor;
    }

    public void setDrStatus(UserAccess user, String id, boolean active) throws HospitalException {
        user.checkCanManageDoc();
        Doctor doc = docRepo.findByID(id).orElseThrow(() -> new EntityNotFound("Doctor " + id + " not found."));
        doc.setActive(active);
        docRepo.save(doc);
        userRepo.save(doc);
    }

    public boolean isWithinWorkingHrs(String id, LocalTime time) throws HospitalException {
        Doctor doc = docRepo.findByID(id).orElseThrow(() -> new EntityNotFound("Doctor " + id + " not found."));
        if (!doc.isActive()) {
            throw new ValidationException("Doctor " + doc.getName() + " is currently inactive.");
        }
        return !time.isBefore(doc.getStartTime()) && !time.isAfter(doc.getEndTime());
    }

    public List<Doctor> getAllDr() throws StorageException {
        return docRepo.findAll();
    }
    
    public Doctor updateDoc(UserAccess user, String id, String name, String phone, Department dept, String specialty, double fee, int duration, LocalTime start, LocalTime end) throws HospitalException {
        user.checkCanManageDoc();
        Doctor doc = docRepo.findByID(id).orElseThrow(() -> new EntityNotFound("Doctor "+id+" not found."));
        if (name == null || name.isBlank()) {
            throw new ValidationException("Doctor name is required.");
        }
        if (dept == null) {
            throw new ValidationException("Department must be selected.");
        }
        if (fee < 0) {
            throw new ValidationException("Consultation fee cannot be negative.");
        }
        if (!end.isAfter(start)) {
            throw new ValidationException("End time must be after start time.");
        }
        doc.setName(name);
        doc.setPhone(phone);
        doc.setDepartment(dept);
        doc.setSpecialty(specialty);
        doc.setConsultationFee(fee);
        doc.setAppointmentDuration(duration);
        doc.setStartTime(start);
        doc.setEndTime(end);
        docRepo.save(doc);
        userRepo.save(doc);
        return doc;
    }
}
