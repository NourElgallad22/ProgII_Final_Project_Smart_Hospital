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
        if (priority == null) {
            throw new ValidationException("Priority level cannot be null.");
        }
        if (checkedInAt == null) {
            throw new ValidationException("Check-in time cannot be null.");
        }

        Optional<Appointment> apptOpt = appointmentService.findById(appointmentId);
        if (!apptOpt.isPresent()) {
            throw new ValidationException("Appointment not found: " + appointmentId);
        }
        Appointment appt = apptOpt.get();

        if (appt.getStatus() == AppointmentStatus.CANCELLED) {
            throw new ValidationException("Cannot check in a cancelled appointment.");
        }

        if (appt.getStatus() != AppointmentStatus.CHECKED_IN) {
            appointmentService.updateStatus(appt.getAppointmentId(), AppointmentStatus.CHECKED_IN);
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
        queueManager.transitionEntry(appointmentId, QueueStatus.NO_SHOW);
    }

    public void completeVisit(String appointmentId)
            throws ValidationException, StorageException {
        queueManager.transitionEntry(appointmentId, QueueStatus.COMPLETED);
    }

    public Optional<QueueEntry> findByToken(String token)
            throws ValidationException, StorageException {
        return queueManager.findByToken(token);
    }
}