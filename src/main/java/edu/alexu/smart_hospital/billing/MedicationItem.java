/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.alexu.smart_hospital.billing;


import edu.alexu.smart_hospital.exception.ValidationException;
import edu.alexu.smart_hospital.pharmacy.PrescriptionItem;
        
        
public class MedicationItem extends InvoiceItem{
    
    public MedicationItem(PrescriptionItem p, int dispensedQty, double unitPrice) throws ValidationException{
        super(p.getMedicationName(), dispensedQty, p.getPrice() unitPrice);  
    }
    
    @Override
    public String getType() {
        return "PRESCRIPTION ITEM";
    }
    
}
