package edu.alexu.smart_hospital.pattern;

import edu.alexu.smart_hospital.Appointment.Appointment;
import edu.alexu.smart_hospital.Appointment.AppointmentStatus;
import edu.alexu.smart_hospital.Queue.*;
import edu.alexu.smart_hospital.exception.StorageException;
import edu.alexu.smart_hospital.exception.ValidationException;
import edu.alexu.smart_hospital.service.AppointmentService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class CheckInFacade {
    private final AppointmentService appointmentService;
    private final QueueManager queueManager;
    private final TokenGenerator tokenGenerator;

    public CheckInFacade(
            AppointmentService appointmentService,
            QueueManager queueManager,
            TokenGenerator tokenGenerator) throws ValidationException {
        if (appointmentService == null) {
            throw new ValidationException("Appointment service cannot be null.");
        }
        if (queueManager == null) {
            throw new ValidationException("Queue manager cannot be null.");
        }
        if (tokenGenerator == null) {
            throw new ValidationException("Token generator cannot be null.");
        }
        this.appointmentService = appointmentService;
        this.queueManager = queueManager;
        this.tokenGenerator = tokenGenerator;
    }

    public QueueEntry checkInPatient(String appointmentId, PriorityLevel priority, LocalDateTime checkedInAt)
            throws ValidationException, StorageException {
        if (appointmentId == null || appointmentId.isBlank()) { // UPDATED: guard null/blank appointmentId before lookup
            throw new ValidationException("Appointment ID cannot be empty."); 
        }
        if (priority == null) {
            throw new ValidationException("Priority level cannot be null.");
        }
        if (checkedInAt == null) {
            throw new ValidationException("Check-in time cannot be null.");
        }

        String apptId = appointmentId.trim();
        Optional<Appointment> apptOpt = appointmentService.findById(apptId);
        if (!apptOpt.isPresent()) {
            throw new ValidationException("Appointment not found: " + apptId);
        }
        Appointment appt = apptOpt.get();

        if (appt.getStatus() == AppointmentStatus.CANCELLED
                || appt.getStatus() == AppointmentStatus.COMPLETED) { 
            throw new ValidationException("Cannot check in appointment with status: " + appt.getStatus()); 
        }

        if (queueManager.findByAppointmentId(appt.getAppointmentId()).isPresent()) { 
            throw new ValidationException("Appointment is already in the queue."); 
        }

        String token = tokenGenerator.nextToken();
        QueueEntry entry = new QueueEntry(
                appt.getAppointmentId(),
                appt.getPatientId(),
                appt.getDoctorId(),
                appt.getDepartmentId(),
                token,
                priority,
                checkedInAt);

        queueManager.enqueue(entry); 

        if (appt.getStatus() != AppointmentStatus.CHECKED_IN) {
            appointmentService.updateStatus(appt.getAppointmentId(), AppointmentStatus.CHECKED_IN);
        }
        return entry;
    }
    public List<QueueEntry> getWaitingList(String departmentId)
            throws ValidationException, StorageException {
        return queueManager.getWaitingEntries(departmentId);
    }

    public QueueEntry callNextPatient(String departmentId)
            throws ValidationException, StorageException {
        return queueManager.callNext(departmentId);
    }

    public void markNoShow(String appointmentId)
            throws ValidationException, StorageException {
        String apptId = requireNonBlankId(appointmentId); 
        queueManager.transitionEntry(apptId, QueueStatus.NO_SHOW); 
        syncAppointmentStatusIfPresent(apptId, AppointmentStatus.NO_SHOW);
    }

    public void completeVisit(String appointmentId)
            throws ValidationException, StorageException {
        String apptId = requireNonBlankId(appointmentId);
        
        Optional<QueueEntry> entry = queueManager.findByAppointmentId(apptId);
        if (!entry.isPresent() || entry.get().getStatus() != QueueStatus.IN_CONSULTATION) {
            throw new ValidationException("Only a patient IN_CONSULTATION can be completed.");
        }
        // repairs old data where the appointment was never moved to IN_PROGRESS
        Optional<Appointment> appt = appointmentService.findById(apptId);
        if (appt.isPresent() && appt.get().getStatus() == AppointmentStatus.CHECKED_IN) {
            appointmentService.updateStatus(apptId, AppointmentStatus.IN_PROGRESS);
        }
        queueManager.transitionEntry(apptId, QueueStatus.COMPLETED);
        syncAppointmentStatusIfPresent(apptId, AppointmentStatus.COMPLETED);
    }
    
    public Optional<QueueEntry> findByToken(String token)
            throws ValidationException, StorageException {
        return queueManager.findByToken(token);
    }

    private String requireNonBlankId(String appointmentId) throws ValidationException { 
        if (appointmentId == null || appointmentId.isBlank()) {
            throw new ValidationException("Appointment ID cannot be empty.");
        }
        return appointmentId.trim(); 
    } 

    private void syncAppointmentStatusIfPresent(String appointmentId, AppointmentStatus targetStatus) 
            throws ValidationException, StorageException { 
        Optional<Appointment> apptOpt = appointmentService.findById(appointmentId); 
        if (apptOpt.isPresent() && apptOpt.get().getStatus() != targetStatus) { 
            appointmentService.updateStatus(appointmentId, targetStatus); 
        } // UPDATED
    }
    public void removeCancelledAppointment(String appointmentId) throws ValidationException, StorageException {
    String apptId = requireNonBlankId(appointmentId);
    appointmentService.removeAppointment(apptId);
    if (queueManager.findByAppointmentId(apptId).isPresent()) {
        queueManager.removeEntry(apptId);
    }
}
    public void cancelAppointment(String appointmentId) throws ValidationException, StorageException {
    String apptId = requireNonBlankId(appointmentId);
    appointmentService.cancelAppointment(apptId);
    
    Optional<QueueEntry> existing = queueManager.findByAppointmentId(apptId);
    if (existing.isPresent()) {
        queueManager.removeEntry(apptId); 
    }
    
}
    public void startConsultation(String appointmentId)
        throws ValidationException, StorageException {
    String apptId = requireNonBlankId(appointmentId);
    queueManager.transitionEntry(apptId, QueueStatus.IN_CONSULTATION);
    syncAppointmentStatusIfPresent(apptId, AppointmentStatus.IN_PROGRESS);
}
}