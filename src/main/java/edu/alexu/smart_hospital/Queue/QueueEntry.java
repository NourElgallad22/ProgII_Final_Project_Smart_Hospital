
package edu.alexu.smart_hospital.Queue;
import java.io.Serializable;
import java.time.LocalDateTime;
import edu.alexu.smart_hospital.exception.*;
        
public class QueueEntry implements Serializable{
    private static final long serialVersionUID = 1L; 
    
    private final String appointmentId;
    private final String patientId;
    private final String doctorId;
    private final String departmentId;
    private final String token;
    private final LocalDateTime checkedInAt;
    
    private PriorityLevel priority;
    private QueueStatus status;
    private int callAttempts;
    
    public QueueEntry(String appointmentId, String patientId, String doctorId, String departmentId, String token, PriorityLevel priority, LocalDateTime checkedInAt) throws ValidationException{
        if(appointmentId == null || appointmentId.isBlank()){
            throw new ValidationException("Appointment ID cannot be empty.");
        }
        if(patientId == null || patientId.isBlank()){
            throw new ValidationException("Patient ID cannot be empty.");
        }
        if(doctorId == null || doctorId.isBlank()){
            throw new ValidationException("Doctor ID cannot be empty.");
        }
        if(departmentId == null || departmentId.isBlank()){
            throw new ValidationException("Department ID cannot be empty.");
        }
        if (token == null || token.isBlank()) {
            throw new ValidationException("Queue token cannot be empty.");
        }
        if (priority == null) {
            throw new ValidationException("Priority level cannot be null.");
        }
        if (checkedInAt == null) {
            throw new ValidationException("Check-in time cannot be null.");
        }

        this.appointmentId = appointmentId.trim();
        this.patientId = patientId.trim();
        this.doctorId = doctorId.trim();
        this.departmentId = departmentId.trim();
        this.token = token.trim();
        this.priority = priority;
        this.checkedInAt = checkedInAt;
        this.status = QueueStatus.WAITING;
        this.callAttempts = 0;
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

    public String getToken() {
        return token;
    }

    public LocalDateTime getCheckedInAt() {
        return checkedInAt;
    }

    public PriorityLevel getPriority() {
        return priority;
    }

    public QueueStatus getStatus() {
        return status;
    }

    public int getCallAttempts() {
        return callAttempts;
    }

    public void transitionTo(QueueStatus next) throws ValidationException{
        if(next == null){
            throw new ValidationException("Target queue status cannot be null.");
        }
        status.validateTransitionTo(next);
        if (next == QueueStatus.CALLED) {
            callAttempts++;
        }
        status = next;
    }
    public void updatePriority(PriorityLevel newPriority) throws ValidationException {
        if (newPriority == null) {
            throw new ValidationException("Priority level cannot be null.");
        }
        this.priority = newPriority;
    }
    
}
