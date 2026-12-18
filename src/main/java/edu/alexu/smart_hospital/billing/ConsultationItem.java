/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.alexu.smart_hospital.billing;

import edu.alexu.smart_hospital.exception.ValidationException;

/**
 *
 * @author layla-bahey
 */
public class ConsultationItem extends InvoiceItem{
    
    public ConsultationItem(String doctorName, double consultationFee) throws ValidationException {
        super("Consultation - Dr. " + doctorName, 1, consultationFee);
    }

    @Override
    public String getType() {
        return "CONSULTATION";
    }
       
}
