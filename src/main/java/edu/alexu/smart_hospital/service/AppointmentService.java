package edu.alexu.smart_hospital.service;

import edu.alexu.smart_hospital.Appointment.*;
import edu.alexu.smart_hospital.exception.*;
import edu.alexu.smart_hospital.repository.Repository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;


public class AppointmentService {
    private final Repository<Appointment,String> appointmentRepo;
    
    public AppointmentService(Repository<Appointment, String> appointmentRepo) throws ValidationException {
        if(appointmentRepo == null){
            throw new ValidationException("Appointment repository cannot be null.");
        }
        this.appointmentRepo = appointmentRepo;
        
    }
    public Optional<Appointment> findById(String appointmentId)throws ValidationException, StorageException{
        if(appointmentId == null || appointmentId.isBlank()){
            throw new ValidationException("Appointment ID cannot be empty.");
        }
        return appointmentRepo.findByID(appointmentId);
    }
    
    public List<Appointment> findAll(String appointmentId) throws StorageException{
        return new ArrayList<>(appointmentRepo.findAll());
        
    }
    public Appointment bookAppointment(String appointmentId, String patientId, String doctorId, String departmentId, LocalDate date, LocalTime startTime, int durationMins, String notes, LocalDateTime createdAt)throws ValidationException, StorageException {
        if (appointmentId == null || appointmentId.isBlank()) {
            throw new ValidationException("Appointment ID is required.");
        }
        if(findById(appointmentId.trim()).isPresent()){
            throw new ValidationException("Appointment ID: "+appointmentId+" already exists.");
        }
        Appointment appt;
        try{
            appt = new Appointment(appointmentId, patientId, doctorId, departmentId, date, startTime, durationMins, notes, createdAt);
        }
        catch(IllegalArgumentException ex){
            throw new ValidationException(ex.getMessage());
        }
        for(Appointment exists: appointmentRepo.findAll()){
            if(appt.overlapsWith(exists)){
                throw new ValidationException("Requested time slot is already occupied for this doctor.");
            }
        }
        appointmentRepo.save(appt);
        return appt;
        
}}
