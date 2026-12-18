/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


package edu.alexu.smart_hospital.billing;


public enum InvoiceState {
    UNPAID, PARTIALLY_PAID, PAID;

    private static final double EPS = 0.005;

    public static InvoiceState from(double total, double paid) {
        if (paid <= EPS) return UNPAID;
        if (paid >= total - EPS) return PAID;
        return PARTIALLY_PAID;
    }
}

