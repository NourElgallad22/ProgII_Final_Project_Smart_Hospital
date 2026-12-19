/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.alexu.smart_hospital.billing;

import java.io.Serializable;
import edu.alexu.smart_hospital.exception.*;

public abstract class InvoiceItem implements Serializable {
    private final String description;
    private final int quantity;
    private final double unitPrice;

    public InvoiceItem(String description, int quantity, double unitPrice) throws ValidationException {
        if(description == null || description.isBlank()){
            throw new ValidationException("Description cannot be left blank.");
        }
        if(quantity <= 0){
            throw new ValidationException("Quantity must be a positive number.");
        }
        if(unitPrice <=0){
            throw new ValidationException("Unit price must be a positive number.");
        }
        
        this.description = description;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }
    
    public double getAmount() {
        return Math.round(unitPrice * quantity * 100.0) / 100.0;
    }
    
    public abstract String getType();

    public String getDescription() { return description; }
    public int getQuantity()       { return quantity; }
    public double getUnitPrice()   { return unitPrice; }
}
    
    
    
