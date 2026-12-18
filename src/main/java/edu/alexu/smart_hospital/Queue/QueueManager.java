
package edu.alexu.smart_hospital.Queue;

import edu.alexu.smart_hospital.exception.*;
import java.util.List;
import java.util.ArrayList;
import edu.alexu.smart_hospital.repository.Repository;
import java.util.Optional;

public class QueueManager {
    private final Repository<QueueEntry, String> queueRepo;
    private final QueueOrder orderingStrategy;
    
    public QueueManager(Repository<QueueEntry, String> queueRepo, QueueOrder orderingStrategy) throws ValidationException{
        if(queueRepo==null){
            throw new ValidationException("Queue repository cannot be null.");
        }
        if (orderingStrategy == null) {
            throw new ValidationException("Queue ordering strategy cannot be null.");
        }
        this.queueRepo = queueRepo;
        this.orderingStrategy = orderingStrategy;
    }
    public Optional<QueueEntry> findByAppointmentId(String appointmentId)throws ValidationException, StorageException{
        if(appointmentId == null || appointmentId.isBlank()){
            throw new ValidationException("Appointment ID cannot be empty.");
        }
        return queueRepo.findByID(appointmentId.trim());
    }
    
    public Optional<QueueEntry> findByToken(String token)throws ValidationException, StorageException{
        if(token == null || token.isBlank()){
            throw new ValidationException("Queue token cannot be empty.");
        }
        String targetToken = token.trim();
        for(QueueEntry entry : queueRepo.findAll()){
            if(targetToken.equals(entry.getToken())){
                return Optional.of(entry);
            }
        }
        return Optional.empty();
    }
    
    public void enqueue(QueueEntry entry) throws ValidationException, StorageException{
        if(entry == null){
            throw new ValidationException("Queue Entry cannot be null.");
        }
        if (findByAppointmentId(entry.getAppointmentId()).isPresent()) {
            throw new ValidationException("Appointment is already in the queue.");
        }
        if (findByToken(entry.getToken()).isPresent()) {
            throw new ValidationException("Queue token is already in use.");
        }
        queueRepo.save(entry);
    }
    
    public List<QueueEntry> getWaitingEntries(String departmentId)throws ValidationException, StorageException{
        if (departmentId == null || departmentId.isBlank()) {
            throw new ValidationException("Department ID cannot be empty.");
        }
        String targetDept = departmentId.trim();
        List<QueueEntry> waiting = new ArrayList<>();
        for (QueueEntry entry : queueRepo.findAll()) {
            if (targetDept.equals(entry.getDepartmentId())
                    && entry.getStatus() == QueueStatus.WAITING) {
                waiting.add(entry);
            }
        }
        waiting.sort(orderingStrategy.comparator());
        return waiting;
    }
    public QueueEntry peekNext(String departmentId)throws ValidationException,StorageException{
        List<QueueEntry> waiting = getWaitingEntries(departmentId);
        if(waiting.isEmpty()){
            return null;
        }
        return waiting.get(0);//return patient el 3aleh el dor
    }
    
    public QueueEntry callNext(String departmentId)throws ValidationException,StorageException{
        QueueEntry next = peekNext(departmentId);
        if(next == null){
            return null;
        }
        next.transitionTo(QueueStatus.CALLED);
        queueRepo.save(next);
        return next;
    }
    public void transitionEntry(String appointmentId, QueueStatus nextStatus)throws ValidationException, StorageException{
        if (nextStatus == null) {
            throw new ValidationException("Target queue status cannot be null.");
        }
        QueueEntry entry = findByAppointmentId(appointmentId)
                .orElseThrow(() -> new ValidationException(
                        "Queue entry not found for appointment: " + appointmentId.trim()));
        entry.transitionTo(nextStatus);
        queueRepo.save(entry);
    }
    public void removeEntry(String appointmentId) throws ValidationException, StorageException {
        if (appointmentId == null || appointmentId.isBlank()) {
            throw new ValidationException("Appointment ID cannot be empty.");
        }
        queueRepo.delete(appointmentId.trim());
    }
}
