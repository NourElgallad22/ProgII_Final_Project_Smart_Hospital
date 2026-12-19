/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.alexu.smart_hospital.billing;


import java.io.Serializable;
public interface DiscountStrategy extends Serializable {

    double calculate(Invoice invoice);

    String describe();   // shown in the GUI, e.g. "Senior 20%"
    String getType();    // saved to the file: NONE, SENIOR, EMERGENCY, INSURANCE
    double getParameter(); // saved to the file: the percent, or 0 if unused
}

