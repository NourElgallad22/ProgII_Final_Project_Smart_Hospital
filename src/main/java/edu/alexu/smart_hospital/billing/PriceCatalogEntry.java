/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.alexu.smart_hospital.billing;

import java.io.Serializable;

public class PriceCatalogEntry implements Serializable{

    private final String id;       // e.g. SV-101
    private String name;           // e.g. ECG
    private String category;       // e.g. Cardiac Test, Imaging, Lab
    private double price;
    private boolean active = true;

    public PriceCatalogEntry(String id, String name, String category, double price) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.price = price;
    }

    public String getId()       { return id; }
    public String getName()     { return name; }
    public String getCategory() { return category; }
    public double getPrice()    { return price; }
    public boolean isActive()   { return active; }

    public void setName(String name)         { this.name = name; }
    public void setCategory(String category) { this.category = category; }
    public void setPrice(double price)       { this.price = price; }
    public void setActive(boolean active)    { this.active = active; }
}
