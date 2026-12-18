/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.alexu.smart_hospital.billing;

/**
 *
 * @author layla-bahey
 */
public class InsuranceDiscount implements DiscountStrategy {
    private final double coveragePercent;   // e.g. 80
    private final double coverageCap;       // max EGP the insurer pays

    public InsuranceDiscount(double coveragePercent, double coverageCap) {
        this.coveragePercent = coveragePercent;
        this.coverageCap = coverageCap;
    }

    public double calculate(Invoice inv) {
        double covered = inv.getSubtotal() * coveragePercent / 100.0;
        return Math.min(covered, coverageCap);
    }
    public String describe()     { return "Insurance " + coveragePercent + "% (cap EGP " + coverageCap + ")"; }
    public String getType()      { return "INSURANCE"; }
    public double getParameter() { return coveragePercent; }
}
