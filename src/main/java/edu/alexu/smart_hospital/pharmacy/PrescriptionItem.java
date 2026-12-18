package edu.alexu.smart_hospital.pharmacy;


import edu.alexu.smart_hospital.exception.ValidationException;
import java.io.Serializable;

public class PrescriptionItem implements Serializable{
    private static final long serialVersionUID=1L;
    
    private final String medicationId;
    private final String medicationName;
    private final String dosage;
    private final String frequency;
    private final String duration;
    private final String instructions;
    private final int prescribedQty;
    private int dispensedQty;
    private final double price;
    
    public PrescriptionItem(String medicationId,String medicationName,String dosage,String frequency,String duration,String instructions,int prescribedQty, double price) throws ValidationException{
        if(prescribedQty<=0) {
            throw new ValidationException("Prescribed quantity must be at least 1.");
        }
        if(medicationId==null||medicationId.isBlank())
            throw new ValidationException("Medication ID required.");
        this.medicationId=medicationId;
        if(medicationName==null||medicationName.isBlank())
            throw new ValidationException("Medication name required.");
        if(price<=0){
            throw new ValidationException("Price must be positive amount.");
        }
        this.medicationName=medicationName;
        this.dosage=dosage;
        this.frequency=frequency;
        this.duration=duration;
        this.instructions=instructions;
        this.prescribedQty=prescribedQty;
        this.dispensedQty=0;
        this.price = price;
    }
    public String getMedicationId() {
        return medicationId;
    }
    public String getMedicationName() {
        return medicationName;
    }
    public String getDosage() {
        return dosage;
    }
    public String getFrequency() {
        return frequency;
    }
    public String getDuration() {
        return duration;
    }
    public String getInstructions() {
        return instructions;
    }
    public int getPrescribedQty() {
        return prescribedQty;
    }
    public int getDispensedQty() {
        return dispensedQty;
    }
    public int getRemainingQty() {
        return prescribedQty-dispensedQty;
    }

    public double getPrice() {
        return price;
    }
    
    public void recordDispensed(int qty) throws ValidationException{
        if(qty<=0||qty>getRemainingQty())
            throw new ValidationException("Invalid dispense quantity for "+medicationName);
        this.dispensedQty+=qty;
    }
    
}
