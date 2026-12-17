package edu.alexu.smart_hospital.pharmacy;

import edu.alexu.smart_hospital.exception.ValidationException;
import java.io.Serializable;

public class Medication implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private final String medicationId;
    private String name;
    private String category;
    private int stockQty;
    private int reorderLevel; //threshold to get flagged as low stock
    private double unitPrice;
    
    public Medication(String medicationId,String name,String category,int stockQty,int reorderLevel,double unitPrice) throws ValidationException {
        this.medicationId=medicationId;
        setName(name);
        setCategory(category);
        if(stockQty<0) throw new ValidationException("Initial stock cannot be negative.");
        if(reorderLevel<0) throw new ValidationException("Reorder level cannot be negative.");
        if(unitPrice<0.0) throw new ValidationException("Unit price cannot be negative.");
        this.stockQty=stockQty;
        this.reorderLevel=reorderLevel;
        this.unitPrice=unitPrice;
    }
    
    public String getMedicationId() { return medicationId; }
    public String getName() { return name; }
    public void setName(String name) throws ValidationException{
        if(name==null||name.isBlank()) throw new ValidationException("Medication name required.");
        this.name=name.trim();
    }
    public String getCategory() {return category;}
    public void setCategory(String category) {
        this.category=(category==null||category.isBlank())?"General":category.trim();
    }
    public int getStockQty() {return stockQty;}
    public int getReorderLevel() {return reorderLevel;}
    public void setReorderLevel(int reorderLevel) throws ValidationException {
        if(reorderLevel<0) throw new ValidationException("Reorder level cannot be negative.");
        this.reorderLevel=reorderLevel;
    }
    public double getUnitPrice() {return unitPrice;}
    public void setUnitPrice(double unitPrice) throws ValidationException {
        if(unitPrice<0) throw new ValidationException("Unit price cannot be negative.");
        this.unitPrice=unitPrice;
    }
    public void addStock(int qty) throws ValidationException {
        if(qty<=0) throw new ValidationException("Restock quantity must be positive.");
        this.stockQty+=qty;
    }
    public void dispenseStock(int qty) throws ValidationException {
        if(qty<=0) throw new ValidationException("Dispense quantity must be positive.");
        if(qty>this.stockQty) {
            throw new ValidationException("Insufficient stock for "+name+". Available: "+stockQty+", Requested: "+qty); 
        }
        this.stockQty-=qty;
    }
    public boolean isLowStock(){
        return stockQty>0 && stockQty<=reorderLevel;
    }
    public boolean isOutOfStock(){
        return stockQty==0;
    }
    public String getStockStatusLabel() {
        if(isOutOfStock()) return "Out of Stock";
        if(isLowStock()) return "Low Stock";
        return "In Stock";
    }
    
}
