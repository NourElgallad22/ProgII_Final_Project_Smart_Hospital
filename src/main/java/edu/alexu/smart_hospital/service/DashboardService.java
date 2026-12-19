/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.alexu.smart_hospital.service;


import edu.alexu.smart_hospital.Appointment.Appointment;
import edu.alexu.smart_hospital.Queue.QueueEntry;
import edu.alexu.smart_hospital.billing.Invoice;
import edu.alexu.smart_hospital.billing.Payment;
import edu.alexu.smart_hospital.exception.StorageException;
import edu.alexu.smart_hospital.repository.Repository;
import edu.alexu.smart_hospital.roles.Patient;
import java.time.DayOfWeek;
import java.time.LocalDate;

public class DashboardService {

    private final Repository<Invoice, String> invoiceRepo;
    private final Repository<Appointment, String> appointmentRepo;
    private final Repository<QueueEntry, String> queueRepo;
    private final Repository<Patient, String> patientRepo;

    public DashboardService(Repository<Invoice, String> invoiceRepo,
                            Repository<Appointment, String> appointmentRepo,
                            Repository<QueueEntry, String> queueRepo,
                            Repository<Patient, String> patientRepo) {
        this.invoiceRepo = invoiceRepo;
        this.appointmentRepo = appointmentRepo;
        this.queueRepo = queueRepo;
        this.patientRepo = patientRepo;
    }

    public DashboardMetrics compute() throws StorageException {
        DashboardMetrics m = new DashboardMetrics();
        LocalDate today = LocalDate.now();

        computeRevenue(m, today);
        computeAppointments(m, today);
        m.waitingCount = queueRepo.findAll().size();     
        m.registeredPatients = patientRepo.findAll().size();
        return m;
    }

    // billing classes 
    private void computeRevenue(DashboardMetrics m, LocalDate today) throws StorageException {
        LocalDate monday = today.with(DayOfWeek.MONDAY);
        LocalDate sunday = monday.plusDays(6);

        for (Invoice inv : invoiceRepo.findAll()) {
            for (Payment p : inv.getPayments()) {
                LocalDate d = p.getTimestamp().toLocalDate();
                if (d.equals(today)) {
                    m.revenueToday += p.getAmount();
                }
                if (!d.isBefore(monday) && !d.isAfter(sunday)) {
                    m.weeklyRevenue[d.getDayOfWeek().getValue() - 1] += p.getAmount();
                }
            }
        }
    }

    //depends on a teammate's Appointment class
    private void computeAppointments(DashboardMetrics m, LocalDate today) throws StorageException {
        for (Appointment a : appointmentRepo.findAll()) {
            if (!a.getDate().equals(today)) continue;
            m.appointmentsToday++;
            String status = String.valueOf(a.getStatus());
            if (status.equals("COMPLETED")) m.completedToday++;
            if (status.equals("CANCELLED")) m.cancelledToday++;
        }
    }
}