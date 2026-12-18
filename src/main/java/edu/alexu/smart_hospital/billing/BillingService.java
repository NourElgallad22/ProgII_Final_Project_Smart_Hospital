/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.alexu.smart_hospital.billing;

import edu.alexu.smart_hospital.exception.*;
import edu.alexu.smart_hospital.pattern.UserAccess;
import edu.alexu.smart_hospital.repository.Repository;

public class BillingService {
    //single entry point for every billing operation
    //invoice, payment... never has anything to do with the gui... this one handles this
    //permission check → validate input → load invoice → apply the business rule → save → handle failure
    private final Repository<Invoice, String> invoiceRepo;

    public BillingService(Repository<Invoice, String> invoiceRepo) {
        this.invoiceRepo = invoiceRepo;
    }

    public Payment recordPayment(UserAccess user, String invoiceId, String paymentId,
                                 double amount, PaymentMethod method) throws HospitalException {
        user.checkCanManageBilling(); //permission check
        //validate input
        if (method == null) {
            throw new ValidationException("Payment method must be selected.");
        }
        if (paymentId == null || paymentId.isBlank()) {
            throw new ValidationException("Payment ID is missing.");
        }
        //load invoice
        Invoice inv = invoiceRepo.findByID(invoiceId)
                .orElseThrow(() -> new EntityNotFound("Invoice " + invoiceId + " not found."));
        
        Payment payment = new Payment(paymentId, amount, method);
        PaymentResult result = inv.addPayment(payment);
        
       //apply business rules
        switch (result) {
            case DUPLICATE:       throw new ValidationException("This payment was already recorded.");
            case INVALID_AMOUNT:  throw new ValidationException("Amount must be greater than zero.");
            case EXCEEDS_BALANCE: throw new ValidationException("Amount exceeds the remaining balance.");
            default: break;
        }
        
        //handle failure
        try {
            invoiceRepo.save(inv);
        } catch (StorageException e) {
            inv.removePayment(payment);   // roll back so memory matches the file
            throw e;
        }
        return payment;
    }
}