/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.alexu.smart_hospital.billing;


import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.*;


public class Invoice implements Serializable {
    
    //allowance when doing range
    private static final double EPS = 0.005;
    
    private final String id;   //invoice id             
    private final String patientId;
    private final String consultationId;
    private final LocalDateTime createdAt;

    private final List<InvoiceItem> items = new ArrayList<>();
    private final List<Payment> payments = new ArrayList<>();
    private final Set<String> processedPaymentIds = new HashSet<>();

    private DiscountStrategy discount = new NoDiscount();
    private InvoiceState state = InvoiceState.UNPAID;
    
    public Invoice(String id, String patiendId, String patientId, String consultationId){
        this(id, patientId, consultationId, LocalDateTime.now());
    }

    //when reading from file
    public Invoice(String id, String patientId, String consultationId, LocalDateTime createdAt) {
        this.id = id;
        this.patientId = patientId;
        this.consultationId = consultationId;
        this.createdAt = createdAt;
    }
    
    //items of the invoice
    public boolean addItem(InvoiceItem item){
        if(state == InvoiceState.PAID)
            return false; //if invoice is already paid, cannot add more items
        items.add(item);
        updateState();
        return true;
    }
    
    public List<InvoiceItem> getItems() { return List.copyOf(items); }

    // disccount
    public boolean setDiscount(DiscountStrategy newDiscount) {
        DiscountStrategy old = this.discount;
        this.discount = Objects.requireNonNull(newDiscount);
        if (getTotal() < getPaid() - EPS) {      // would create a negative balance
            this.discount = old;
            return false;
        }
        updateState();
        return true;
    }

    public DiscountStrategy getDiscountStrategy() { return discount; }
    
    //math
    
    public double getSubtotal() {
        return round2(items.stream().mapToDouble(InvoiceItem::getAmount).sum());
    }

    public double getDiscount() {
        double d = round2(discount.calculate(this));
        return Math.max(0, Math.min(d, getSubtotal()));   // never negative, never above subtotal
    }

    public double getTotal()     { return round2(getSubtotal() - getDiscount()); }

    public double getPaid() {
        return round2(payments.stream().mapToDouble(Payment::getAmount).sum());
    }

    public double getRemaining() { return round2(getTotal() - getPaid()); }

    //  payments

    public PaymentResult addPayment(Payment p) {
        if (processedPaymentIds.contains(p.getId())) return PaymentResult.DUPLICATE;
        if (p.getAmount() <= 0)                      return PaymentResult.INVALID_AMOUNT;
        if (p.getAmount() > getRemaining() + EPS)    return PaymentResult.EXCEEDS_BALANCE;

        payments.add(p);
        processedPaymentIds.add(p.getId());
        updateState();
        return PaymentResult.ACCEPTED;
    }

    // used by billingservice to ccancel payment if saving fails
    public void removePayment(Payment p) {
        payments.remove(p);
        processedPaymentIds.remove(p.getId());
        updateState();
    }

    // stores payment without proper validation
    public void restorePayment(Payment p) {
        payments.add(p);
        processedPaymentIds.add(p.getId());
        updateState();
    }

    public List<Payment> getPayments() { return List.copyOf(payments); }

    //state of payment

    private void updateState() {
        state = InvoiceState.from(getTotal(), getPaid());
    }

    public InvoiceState getState() { return state; }

    //plain getters 

    public String getId()               { return id; }
    public String getPatientId()        { return patientId; }
    public String getConsultationId()   { return consultationId; }
    public LocalDateTime getCreatedAt() { return createdAt; }

    private static double round2(double v) { return Math.round(v * 100.0) / 100.0; }

    
}