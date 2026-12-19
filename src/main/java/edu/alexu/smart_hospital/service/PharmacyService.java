package edu.alexu.smart_hospital.service;

import edu.alexu.smart_hospital.exception.*;
import edu.alexu.smart_hospital.pattern.UserAccess;
import edu.alexu.smart_hospital.pharmacy.*;
import edu.alexu.smart_hospital.repository.Repository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PharmacyService {
    private final Repository<Medication, String> medicationRepo;
    private final Repository<Prescription, String> prescriptionRepo;
    
    public PharmacyService(Repository<Medication,String> medicationRepo,Repository<Prescription,String> prescriptionRepo) {
        this.medicationRepo=medicationRepo;
        this.prescriptionRepo=prescriptionRepo;
    }
    
    public Medication addMedication(UserAccess user,String name,String category,int initialStock, int reorderLevel,double unitPrice) throws HospitalException{
        user.checkCanDispense();
        List<Medication> allMeds=medicationRepo.findAll();
        for(Medication m:allMeds){
            if(m.getName().equalsIgnoreCase(name.trim()))
                throw new ValidationException("Medication '"+name+"' already exists in inventory.");
        }
        String newId="M-"+(1001+allMeds.size());
        Medication med=new Medication(newId,name,category,initialStock,reorderLevel,unitPrice);
        medicationRepo.save(med);
        return med;
    }
    public Medication getMedicationById(String medicationId) throws HospitalException{
        Optional<Medication> found=medicationRepo.findByID(medicationId);
        if(found.isEmpty())
            throw new EntityNotFound("Medication with ID: "+medicationId+" not found.");
        return found.get();
    }
    public void restockMedication(UserAccess user,String medicationId,int qty) throws HospitalException{
        user.checkCanDispense();
        Medication med=getMedicationById(medicationId);
        med.addStock(qty);
        medicationRepo.save(med);
    }
    public List<Medication> getAllMedications() throws StorageException{
        return medicationRepo.findAll();
    }
    public List<Medication> getLowStockMedications() throws StorageException{
        List<Medication> result=new ArrayList<>();
        for(Medication m: medicationRepo.findAll()) {
            if(m.isLowStock()||m.isOutOfStock()) {
                result.add(m);
            }
        }
        return result;
    }
    
    public List<Prescription> getPendingPrescriptions() throws StorageException{
        List<Prescription> result=new ArrayList<>();
        for(Prescription rx:prescriptionRepo.findAll()){
            if(rx.getStatus()==PrescriptionStatus.PENDING||rx.getStatus()==PrescriptionStatus.PARTIALLY_DISPENSED)
                result.add(rx);
        }
        return result;
    }
    public synchronized Prescription dispenseItem(UserAccess user,String prescriptionId,String medicationId,int qtyToDispense) throws HospitalException{
        user.checkCanDispense();
        Optional<Prescription> foundRx=prescriptionRepo.findByID(prescriptionId);
        if(foundRx.isEmpty()){
            throw new EntityNotFound("Prescription with ID: "+prescriptionId+" not found.");
        }
        Prescription rx=foundRx.get();
        if(rx.getStatus()==PrescriptionStatus.DISPENSED||rx.getStatus()==PrescriptionStatus.REJECTED) {
            throw new ValidationException("Prescription is already "+rx.getStatus()+".");
        }
        PrescriptionItem targetItem=null;
        for(PrescriptionItem item:rx.getItems()){
            if(item.getMedicationId().equals(medicationId)){
                targetItem=item;
                break;
            }
        }
        if(targetItem==null)
            throw new EntityNotFound("Medication "+medicationId+" is not on this prescription.");
        Medication med=getMedicationById(medicationId);
        med.dispenseStock(qtyToDispense);
        targetItem.recordDispensed(qtyToDispense);
        rx.updateStatusAfterDispensing();
        medicationRepo.save(med);
        prescriptionRepo.save(rx);
        return rx;
    }
    public Prescription rejectPrescription(UserAccess user,String prescriptionId, String reason) throws HospitalException{
        user.checkCanDispense();
        Optional<Prescription> foundRx=prescriptionRepo.findByID(prescriptionId);
        if(foundRx.isEmpty())
            throw new EntityNotFound("Prescription with ID: "+prescriptionId+" not found.");
        Prescription rx=foundRx.get();
        rx.reject(reason);
        prescriptionRepo.save(rx);
        return rx;
        
    }
    
    
    
    
}
