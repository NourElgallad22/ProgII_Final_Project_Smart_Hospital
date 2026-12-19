/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.alexu.smart_hospital.billing;

import java.time.LocalDateTime;

import java.io.Serializable;

public class Payment implements Serializable{
    private final String id;              // generated when the payment dialog opens
    private final double amount;
    private final PaymentMethod method;
    private final LocalDateTime timestamp;

    //already created
    public Payment(String id, double amount, PaymentMethod method, LocalDateTime timestamp) {
        this.id = id;
        this.amount = amount;
        this.method = method;
        this.timestamp = timestamp;
    }
    
    //new
    public Payment(String id, double amount, PaymentMethod method) {
        this(id, amount, method, LocalDateTime.now());
    }

    public String getId() {
        return id;
    }

    public double getAmount() {
        return amount;
    }

    public PaymentMethod getMethod() {
        return method;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

}
