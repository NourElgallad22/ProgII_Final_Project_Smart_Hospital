/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.alexu.smart_hospital.billing;

import edu.alexu.smart_hospital.exception.ValidationException;


public class MedicalServiceItem extends InvoiceItem{

    public MedicalServiceItem(String serviceName, double unitPrice) throws ValidationException {
        super(serviceName, 1, unitPrice);
    }

    @Override
    public String getType() {
        return "SERVICE";
    }
       
}
