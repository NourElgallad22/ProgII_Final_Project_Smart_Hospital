/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.alexu.smart_hospital.billing;

/**
 *
 * @author layla-bahey
 */
public class EmergencyDiscount implements DiscountStrategy {

    public double calculate(Invoice inv) {
        double waived = 0;
        for (InvoiceItem item : inv.getItems()) {
            if (item.getType().equals("CONSULTATION")) waived += item.getAmount();
        }
        return waived;
    }
    public String describe()     { return "Emergency (consultation waived)"; }
    public String getType()      { return "EMERGENCY"; }
    public double getParameter() { return 0; }
}
