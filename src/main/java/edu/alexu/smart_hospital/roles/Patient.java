package edu.alexu.smart_hospital.roles;

import java.time.LocalDate;

public class Patient extends Users{
    private String address;
    private LocalDate DOB;
    private String emergencyContact;

    public Patient(String id, String name, String phone, String address, LocalDate DOB, String emergencyContact) {
        super(id,name,phone,null,null,Roles.PATIENT);
        this.address = address;
        this.DOB = DOB;
        this.emergencyContact = emergencyContact;
    }

    public String getAddress() {
        return address;
    }

    public LocalDate getDOB() {
        return DOB;
    }

    public String getEmergencyContact() {
        return emergencyContact;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public void setDOB(LocalDate DOB) {
        this.DOB = DOB;
    }

    public void setEmergencyContact(String emergencyContact) {
        this.emergencyContact = emergencyContact;
    }

    @Override
    public boolean canLogin() {
        return false;
    }
}
