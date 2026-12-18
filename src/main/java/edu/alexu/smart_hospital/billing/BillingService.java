/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.alexu.smart_hospital.billing;

import edu.alexu.smart_hospital.exception.*;
import edu.alexu.smart_hospital.pattern.UserAccess;
import edu.alexu.smart_hospital.repository.Repository;

public class BillingService {

    private final Repository<Invoice, String> invoiceRepo;

    public BillingService(Repository<Invoice, String> invoiceRepo) {
        this.invoiceRepo = invoiceRepo;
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