package edu.alexu.smart_hospital.service;

import edu.alexu.smart_hospital.roles.Patient;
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
    private final Repository<Patient,String> patientRepo;
    
    public AppointmentService(Repository<Appointment, String> appointmentRepo,
                          Repository<Patient, String> patientRepo) throws ValidationException {
    if(appointmentRepo == null){
        throw new ValidationException("Appointment repository cannot be null.");
    }
    if(patientRepo == null){
        throw new ValidationException("Patient repository cannot be null.");
    }
    this.appointmentRepo = appointmentRepo;
    this.patientRepo = patientRepo;
}
    public Optional<Appointment> findById(String appointmentId)throws ValidationException, StorageException{
        if(appointmentId == null || appointmentId.isBlank()){
            throw new ValidationException("Appointment ID cannot be empty.");
        }
        return appointmentRepo.findByID(appointmentId);
    }
    
    public List<Appointment> findAll() throws StorageException{
        return new ArrayList<>(appointmentRepo.findAll());
        
    }
    public Appointment bookAppointment(String appointmentId, String patientId, String doctorId, String departmentId, LocalDate date, LocalTime startTime, int durationMins, String notes, LocalDateTime createdAt)throws ValidationException, StorageException {
        if (appointmentId == null || appointmentId.isBlank()) {
            throw new ValidationException("Appointment ID is required.");
        }
        if(findById(appointmentId.trim()).isPresent()){
            throw new ValidationException("Appointment ID: "+appointmentId+" already exists.");
        }
        if (patientId == null || patientId.isBlank()) {
        throw new ValidationException("Patient ID is required.");
    }
    if (!patientRepo.findByID(patientId.trim()).isPresent()) {
        throw new ValidationException("Patient ID: " + patientId.trim() + " is not registered in the system.");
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
        
}
    public Appointment rescheduleAppointment(String appointmentId,LocalDate newDate, LocalTime newStartTime, int newDurationMins, String newDrId, String newNotes) throws ValidationException, StorageException{
        Appointment appt = findById(appointmentId).orElseThrow(()-> new ValidationException("Appointment ID: " + appointmentId + "not found."));
        
        AppointmentStatus currentStatus = appt.getStatus();
        if(currentStatus != AppointmentStatus.BOOKED && currentStatus != AppointmentStatus.CHECKED_IN){
            throw new ValidationException("Cannot reschedule appointment with status: " + currentStatus);
        
    }
        if(newDate == null){
            throw new ValidationException("New date cannot be null.");
        }
        if(newStartTime == null){
            throw new ValidationException("New start time cannot be null.");

        }
        if (newDurationMins <= 0) {
            throw new ValidationException("Appointment duration must be greater than 0.");
        }
        String updatedDrId;
        if(newDrId != null && !newDrId.isBlank()){
            updatedDrId = newDrId.trim();
            
        }
        else{
            updatedDrId = appt.getDoctorId();
        }
        LocalTime newEndTime = newStartTime.plusMinutes(newDurationMins);
        for(Appointment exists: appointmentRepo.findAll()){
            if(exists.getAppointmentId().equals(appt.getAppointmentId())){
                continue;
            }
            if(!exists.busySlot()){
                continue;
            }
            if(!updatedDrId.equals(exists.getDoctorId())){
                continue;
            }
            boolean overlaps = newDate.equals(exists.getDate()) && newStartTime.isBefore(exists.getEndTime()) && exists.getStartTime().isBefore(newEndTime);
            if(overlaps){
                throw new ValidationException("Requested time slot is already occupied for this Dr.");
            }
        }
        try{
            appt.reschedule(newDate, newStartTime, newDurationMins, updatedDrId, newNotes);
        }
        catch(IllegalArgumentException ex){
            throw new ValidationException(ex.getMessage());
        }
        appointmentRepo.save(appt);
        return appt;
         
    }
    public boolean cancelAppointment(String appointmentId) throws ValidationException, StorageException{
         return updateStatus(appointmentId, AppointmentStatus.CANCELLED);
    }
    public void removeAppointment(String appointmentId) throws ValidationException, StorageException{
    Appointment appt = findById(appointmentId).orElseThrow(()-> new ValidationException("Appointment ID: " + appointmentId + " is not found."));
    if(appt.getStatus() != AppointmentStatus.CANCELLED && appt.getStatus() != AppointmentStatus.NO_SHOW){
        throw new ValidationException("Only CANCELLED/NO_SHOW appointments can be removed. Current status: " + appt.getStatus());
    }
    appointmentRepo.delete(appt.getAppointmentId());
}
    
    public boolean updateStatus(String appointmentId, AppointmentStatus targetStatus) throws ValidationException, StorageException{
        if(targetStatus == null){
            throw new ValidationException("Target Status cannot be null.");
        }
        Appointment appt = findById(appointmentId).orElseThrow(()-> new ValidationException("Appointment ID: " + appointmentId + "is not found."));
        
        AppointmentStatus prev = appt.getStatus();
        
        if(!appt.canTransitionTo(targetStatus)){//successful transition--> CANCELLED inside canTransitionTo
            throw new ValidationException("Invalid transition from: "+ prev + " to: "+ targetStatus);
        } 
        
        appointmentRepo.save(appt);
        return true;    
    }
    public List<Appointment> getDrDailyList(String doctorId, LocalDate date) throws ValidationException, StorageException{
        if(doctorId == null || doctorId.isBlank()){
            throw new ValidationException("Doctor ID must be filled.");
        }
        if(date == null){
            throw new ValidationException("Date cannot be null.");
        }
        List<Appointment> schedule = new ArrayList<>();
        for(Appointment appt : appointmentRepo.findAll()){
            if(doctorId.equals(appt.getDoctorId()) && date.equals(appt.getDate())){
                schedule.add(appt);
            }
        }
        return schedule;
    }
    public List<Appointment> getDrWeeklyList(String doctorId, LocalDate weekStart)throws ValidationException, StorageException{
        if(doctorId == null || doctorId.isBlank()){
            throw new ValidationException("Doctor ID must be filled.");
        }
        if(weekStart == null){
            throw new ValidationException("Date cannot be null.");
        }
        LocalDate weekEnd = weekStart.plusDays(6);
        List<Appointment> schedule = new ArrayList<>();
        for(Appointment appt: appointmentRepo.findAll()){
            LocalDate apptDate = appt.getDate();
        boolean inWeek = !apptDate.isBefore(weekStart) && !apptDate.isAfter(weekEnd);
            if (doctorId.equals(appt.getDoctorId()) && inWeek) {
                schedule.add(appt);
            }        
        }
        return schedule;
    }
    
    public boolean isSlotAvailable(String doctorId, LocalDate date, LocalTime startTime, int durationMins) throws ValidationException, StorageException {
        if (doctorId == null || doctorId.isBlank()) {
            throw new ValidationException("Doctor ID cannot be empty.");
        }
        if (date == null) {
            throw new ValidationException("Date cannot be null.");
        }
        if (startTime == null) {
            throw new ValidationException("Start time cannot be null.");
        }
        if (durationMins <= 0) {
            throw new ValidationException("Appointment duration must be greater than 0.");
        }

        String cleanDoctorId = doctorId.trim();
        LocalTime endTime = startTime.plusMinutes(durationMins);

        for (Appointment exists : appointmentRepo.findAll()) {
            if (!exists.busySlot()) {//; wont cause a prob
                continue;
            }
            if (!cleanDoctorId.equals(exists.getDoctorId()) || !date.equals(exists.getDate())) {
                continue;
            }
            boolean overlaps = startTime.isBefore(exists.getEndTime())
                    && exists.getStartTime().isBefore(endTime);
            if (overlaps) {
                return false;
            }
        }
        return true;//np overlap
    }}


    