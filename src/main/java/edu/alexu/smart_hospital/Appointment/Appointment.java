
package edu.alexu.smart_hospital.Appointment;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Objects;


public class Appointment implements Serializable {
    private final String appointmentId;//once booked, no change
    private final String patientId;
    private String doctorId;
    private String departmentId;
    
    private LocalDate date;
    private LocalTime startTime;
    private int durationMins;
    private AppointmentStatus status;
    private String notes;
    private final LocalDateTime createdAt;//no change
    
    public Appointment(String appointmentId, String patientId, String doctorId, String departmentId, LocalDate date, LocalTime startTime, int durationMins, String notes, LocalDateTime createdAt){
        if(appointmentId == null || appointmentId.isBlank()){
            throw new IllegalArgumentException("Appointment ID is required.");
        }
        if(patientId == null || patientId.isBlank()){
            throw new IllegalArgumentException("Patient ID is required.");
            
        }
        
        if (doctorId == null || doctorId.isBlank()) {
            throw new IllegalArgumentException("Doctor ID is required.");
        }
        if (departmentId == null || departmentId.isBlank()) {
            throw new IllegalArgumentException("Department ID is required.");
        }
        if (durationMins <= 0) {
            throw new IllegalArgumentException("Duration must be positive.");
        }
        if(date == null){
            throw new IllegalArgumentException("Appointment date is required.");
        }
        if(startTime==null){
            throw new IllegalArgumentException("Start time is required.");
  
        }
        if(createdAt == null){
            throw new IllegalArgumentException("Created timestamp is required.");
        }
        this.status = AppointmentStatus.BOOKED;
        this.notes = notes == null ? "" : notes.trim();
        this.createdAt = createdAt;
        this.date = date;
        this.startTime = startTime;
        this.appointmentId = appointmentId.trim();
        this.patientId = patientId.trim();
        this.doctorId = doctorId.trim();
        this.departmentId = departmentId.trim();
        this.durationMins = durationMins;

    }
    public String getAppointmentId() {
        return appointmentId;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public String getDepartmentId() {
        return departmentId;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public int getDurationMinutes() {
        return durationMins;
    }

    public LocalTime getEndTime() {
        return startTime.plusMinutes(durationMins);
    }

    public AppointmentStatus getStatus() {
        return status;
    }

    public String getNotes() {
        return notes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setNotes(String notes) {
        this.notes = notes == null ? "" : notes.trim();
    }
    public boolean busySlot(){
        if(status!= AppointmentStatus.CANCELLED && status!=AppointmentStatus.NO_SHOW){
            return true;
        }
        else
            return false;
    }
    public boolean overlapsWith(Appointment other){
        if(other == null || !this.date.equals(other.date) || !this.doctorId.equals(other.doctorId)){//impossible to overlap
            return false;
        }
        if(!this.busySlot() || !other.busySlot()){
            return false;
        }
        return this.startTime.isBefore(other.getEndTime()) && other.startTime.isBefore(this.getEndTime());
          
        }
    public boolean transitionTo(AppointmentStatus nextStatus){
        if(!status.nextReady(nextStatus)){
            return false;
        }
        this.status = nextStatus;//successful-transition
        return true;
    }
    
    public void reschedule(LocalDate newDate, LocalTime newStartTime,int newDurationMins, String newDoctorId, String newNotes){
        if(status != AppointmentStatus.BOOKED && status!= AppointmentStatus.CHECKED_IN){
            throw new IllegalArgumentException("Cannot reschedule appointment with status: " + status);
            
        }
        if(newDurationMins <= 0){
            throw new IllegalArgumentException("Appointment duration must be greater than 0.");
            
        }
        if(newDate == null)
            throw new IllegalArgumentException("New date cannot be null.");
        if(newStartTime == null)
            throw new IllegalArgumentException("New start time cannot be null.");
        
        if(newDoctorId != null && !newDoctorId.isBlank()){
            this.doctorId = newDoctorId.trim();
            
        }
        this.notes = newNotes == null ? "" : newNotes.trim();
        this.date = newDate;
        this.startTime = newStartTime;
        this.durationMins = newDurationMins;
    }
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Appointment)) return false;
        Appointment that = (Appointment) o;
        return appointmentId.equals(that.appointmentId);
    }
    @Override
    public String toString() {
        return "Appointment{" +
                "id='" + appointmentId + '\'' +
                ", patientId='" + patientId + '\'' +
                ", doctorId='" + doctorId + '\'' +
                ", date=" + date +
                ", time=" + startTime + "-" + getEndTime() +
                ", status=" + status +
                '}';
    }

    }
    


