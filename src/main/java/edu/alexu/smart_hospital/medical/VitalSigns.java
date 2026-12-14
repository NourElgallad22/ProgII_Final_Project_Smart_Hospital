package edu.alexu.smart_hospital.medical;

import edu.alexu.smart_hospital.exception.ValidationException;
import java.io.Serializable;

public class VitalSigns implements Serializable {
    private static final long serialVersionUID=1L;
    
    private String bloodPressure;
    private int heartRate;
    private double temperature;
    private int oxygenSaturation;
    
    public VitalSigns(String bloodPressure, int heartRate,double temperature,int oxygenSaturation) throws ValidationException {
        setBloodPressure(bloodPressure);
        setHeartRate(heartRate);
        setTemperature(temperature);
        setOxygenSaturation(oxygenSaturation);
    }
    
    public void setBloodPressure(String bloodPressure) throws ValidationException {
        if(bloodPressure==null||bloodPressure.isBlank())
            throw new ValidationException("Blood pressure is required.");
        this.bloodPressure=bloodPressure;
    }
    public String getBloodPressure(){ return bloodPressure;}
    
    public void setHeartRate(int heartRate) throws ValidationException {
        if(heartRate<=0||heartRate>300)
            throw new ValidationException("Heart rate must be between 1 and 300 bpm.");
        this.heartRate=heartRate;
    }
    public int getHeartRate(){ return heartRate;}
    
    public void setTemperature(double temperature) throws ValidationException {
        if(temperature<30.0||temperature>45.0)
            throw new ValidationException("Temperature must be between 30.0 and 45.0 °C.");
        this.temperature=temperature;
    }
    public double getTemperature(){ return temperature;}
    
    public void setOxygenSaturation(int oxygenSaturation) throws ValidationException {
        if(oxygenSaturation<50||oxygenSaturation>100)
            throw new ValidationException("Oxygen saturation must be between 50% and 100%.");
        this.oxygenSaturation=oxygenSaturation;
    }
    public int getOxygenSaturation(){ return oxygenSaturation;}
    
    @Override
    public String toString(){
        return "BP: "+bloodPressure+", HR: "+heartRate+" bpm, Temperature: "+temperature+" °C, SpO2: "+oxygenSaturation+"%";
    }
    
    
    
}
