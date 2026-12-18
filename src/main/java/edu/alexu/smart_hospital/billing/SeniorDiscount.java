/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.alexu.smart_hospital.billing;

/**
 *
 * @author layla-bahey
 */
public class SeniorDiscount implements DiscountStrategy {
    private static final double PERCENT = 20;   // team decision

    public double calculate(Invoice inv) {
        return inv.getSubtotal() * PERCENT / 100.0;
    }
    public String describe()     { return "Senior " + PERCENT + "%"; }
    public String getType()      { return "SENIOR"; }
    public double getParameter() { return PERCENT; }
}