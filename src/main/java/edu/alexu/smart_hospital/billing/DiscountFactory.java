/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.alexu.smart_hospital.billing;

/**
 *
 * @author layla-bahey
 */
public class DiscountFactory {
    public static DiscountStrategy create(String type, double percent, double cap) {
        switch (type) {
            case "SENIOR":    return new SeniorDiscount();
            case "EMERGENCY": return new EmergencyDiscount();
            case "INSURANCE": return new InsuranceDiscount(percent, cap);
            default:          return new NoDiscount();
        }
}
}
