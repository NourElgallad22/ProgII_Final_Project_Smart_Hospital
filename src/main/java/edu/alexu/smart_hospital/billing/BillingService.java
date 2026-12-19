/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.alexu.smart_hospital.billing;

import edu.alexu.smart_hospital.exception.*;
import edu.alexu.smart_hospital.pattern.UserAccess;
import edu.alexu.smart_hospital.repository.Repository;
import edu.alexu.smart_hospital.roles.Patient; 
import java.time.LocalDate; 
import java.util.List;

public class BillingService {
    //single entry point for every billing operation
    //invoice, payment... never has anything to do with the gui... this one handles this
    //permission check → validate input → load invoice → apply the business rule → save → handle failure
    private final Repository<Invoice, String> invoiceRepo;
    private final Repository<Patient, String> patientRepo;

    public BillingService(Repository<Invoice, String> invoiceRepo,
                          Repository<Patient, String> patientRepo) {
        this.invoiceRepo = invoiceRepo;
        this.patientRepo = patientRepo;
    }

    public List<Invoice> getAllInvoices() throws HospitalException {
    return invoiceRepo.findAll();
}

    public Invoice createInvoice(UserAccess user, String patientId, String consultationId,
                                 String doctorName, double fee) throws HospitalException {
        user.checkCanManageBilling();
        if (patientId == null || patientId.isBlank())
            throw new ValidationException("Patient ID is required.");
        if (doctorName == null || doctorName.isBlank())
            throw new ValidationException("Doctor name is required.");
        if (fee < 0)
            throw new ValidationException("Consultation fee cannot be negative.");
        patientRepo.findByID(patientId.trim())
                .orElseThrow(() -> new EntityNotFound("Patient " + patientId + " not found."));

        String id = String.format("INV-%d-%04d", LocalDate.now().getYear(), invoiceRepo.findAll().size() + 1);
        Invoice inv = new Invoice(id, patientId.trim(), consultationId, doctorName.trim());
        inv.addItem(new ConsultationItem(doctorName.trim(), fee));
        invoiceRepo.save(inv);
        return inv;
    }

    public void addService(UserAccess user, String invoiceId, PriceCatalogEntry entry) throws HospitalException {
        user.checkCanManageBilling();
        Invoice inv = invoiceRepo.findByID(invoiceId)
                .orElseThrow(() -> new EntityNotFound("Invoice " + invoiceId + " not found."));
        if (!inv.addItem(new MedicalServiceItem(entry)))
            throw new ValidationException("Invoice is already paid and closed.");
        invoiceRepo.save(inv);
    }

    public void applyDiscount(UserAccess user, String invoiceId, String type) throws HospitalException {
        user.checkCanManageBilling();
        Invoice inv = invoiceRepo.findByID(invoiceId)
                .orElseThrow(() -> new EntityNotFound("Invoice " + invoiceId + " not found."));
        DiscountStrategy chosen;
        switch (type) {
            case "SENIOR":    chosen = new SeniorDiscount();    break;   // age check: see notes
            case "EMERGENCY": chosen = new EmergencyDiscount(); break;
            default:          chosen = new NoDiscount();
        }
        if (!inv.setDiscount(chosen))
            throw new ValidationException("Discount would make the total lower than the amount already paid.");
        invoiceRepo.save(inv);
    }
    
    public Payment recordPayment(UserAccess user, String invoiceId, String paymentId,
                             double amount, PaymentMethod method) throws HospitalException {
        user.checkCanManageBilling();
        if (method == null) {
            throw new ValidationException("Payment method must be selected.");
        }
        if (paymentId == null || paymentId.isBlank()) {
            throw new ValidationException("Payment ID is missing.");
        }
        Invoice inv = invoiceRepo.findByID(invoiceId)
                .orElseThrow(() -> new EntityNotFound("Invoice " + invoiceId + " not found."));

        Payment payment = new Payment(paymentId, amount, method);
        PaymentResult result = inv.addPayment(payment);

        switch (result) {
            case DUPLICATE:       throw new ValidationException("This payment was already recorded.");
            case INVALID_AMOUNT:  throw new ValidationException("Amount must be greater than zero.");
            case EXCEEDS_BALANCE: throw new ValidationException("Amount exceeds the remaining balance.");
            default: break;
        }

        try {
            invoiceRepo.save(inv);
        } catch (StorageException e) {
            inv.removePayment(payment);   // roll back so memory matches the file
            throw e;
        }
        return payment;
}
}