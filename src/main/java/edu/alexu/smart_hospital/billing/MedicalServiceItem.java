/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.alexu.smart_hospital.billing;

import edu.alexu.smart_hospital.exception.ValidationException;


public class MedicalServiceItem extends InvoiceItem{
    
    private final String serviceId;

    public MedicalServiceItem(PriceCatalogEntry entry) throws ValidationException {
        super(entry.getName(), 1, entry.getPrice());   // price snapshot copied here
        this.serviceId = entry.getId();
    }

     public MedicalServiceItem(String serviceId, String name, double price) throws ValidationException {
        super(name, 1, price);
        this.serviceId = serviceId;
    }

    public String getServiceId() { return serviceId; }

    @Override
    public String getType() { return "SERVICE"; }
}
       

