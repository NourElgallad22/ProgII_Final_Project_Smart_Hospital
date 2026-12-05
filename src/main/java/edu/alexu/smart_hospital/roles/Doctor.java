package edu.alexu.smart_hospital.roles;

import edu.alexu.smart_hospital.Departments.Department;
import java.time.LocalTime;

public class Doctor extends Users {
    private Department department;
    private String specialty;
    private double consultationFee;
    private int appointmentDuration;
    private LocalTime startTime;
    private LocalTime endTime;
    private boolean active;

    public Doctor(Department department, String specialty, double consultationFee, int appointmentDuration, LocalTime startTime, LocalTime endTime, String id, String name, String phone, String username, String password, Roles role) {
        super(id, name, phone, username, password, Roles.DOCTOR);
        this.department = department;
        this.specialty = specialty;
        this.consultationFee = consultationFee;
        this.appointmentDuration = appointmentDuration;
        this.startTime = startTime;
        this.endTime = endTime;
        this.active = true;
    }

    @Override
    public boolean canLogin() {
        return active;
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }

    public String getSpecialty() {
        return specialty;
    }

    public void setSpecialty(String specialty) {
        this.specialty = specialty;
    }

    public double getConsultationFee() {
        return consultationFee;
    }

    public void setConsultationFee(double consultationFee) {
        this.consultationFee = consultationFee;
    }

    public int getAppointmentDuration() {
        return appointmentDuration;
    }

    public void setAppointmentDuration(int appointmentDuration) {
        this.appointmentDuration = appointmentDuration;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
    
}
