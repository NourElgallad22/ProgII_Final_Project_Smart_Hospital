/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.alexu.smart_hospital.billing;

/**
 *
 * @author layla-bahey
 */
public class NoDiscount implements DiscountStrategy {
    @Override
    public double calculate(Invoice inv) { return 0; }
    @Override
    public String describe()             { return "No discount"; }
    @Override
    public String getType()              { return "NONE"; }
    @Override
    public double getParameter()         { return 0; }
}
