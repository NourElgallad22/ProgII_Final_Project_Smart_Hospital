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
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class DashboardService {

    private static class Entry {
        final LocalDateTime time;
        final String text;
        Entry(LocalDateTime time, String text) {
            this.time = time;
            this.text = text;
        }
    }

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

        computeRevenueAndActivity(m, today);
        computeAppointments(m, today);
        m.waitingCount = queueRepo.findAll().size();
        m.registeredPatients = patientRepo.findAll().size();
        return m;
    }

    // revenue, weekly chart and recent activity all come from invoice payments
    private void computeRevenueAndActivity(DashboardMetrics m, LocalDate today) throws StorageException {
        LocalDate monday = today.with(DayOfWeek.MONDAY);
        LocalDate sunday = monday.plusDays(6);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("d MMM, HH:mm");
        List<Entry> entries = new ArrayList<>();

        for (Invoice inv : invoiceRepo.findAll()) {
            for (Payment p : inv.getPayments()) {
                LocalDate d = p.getTimestamp().toLocalDate();
                if (d.equals(today)) {
                    m.revenueToday += p.getAmount();
                }
                if (!d.isBefore(monday) && !d.isAfter(sunday)) {
                    m.weeklyRevenue[d.getDayOfWeek().getValue() - 1] += p.getAmount();
                }
                entries.add(new Entry(p.getTimestamp(),
                        String.format("Payment of EGP %,.2f on %s  (%s)",
                                p.getAmount(), inv.getId(), p.getTimestamp().format(fmt))));
            }
        }

        entries.sort(Comparator.comparing((Entry e) -> e.time).reversed());
        for (int i = 0; i < Math.min(6, entries.size()); i++) {
            m.recentActivity.add(entries.get(i).text);
        }
    }

    // depends on the appointment owner's getters: getDate(), getStatus(), getAppointmentId()
    private void computeAppointments(DashboardMetrics m, LocalDate today) throws StorageException {
        for (Appointment a : appointmentRepo.findAll()) {
            if (!a.getDate().equals(today)) continue;
            m.appointmentsToday++;
            String status = String.valueOf(a.getStatus());
            if (status.equals("COMPLETED")) m.completedToday++;
            if (status.equals("CANCELLED")) m.cancelledToday++;
            m.todaySchedule.add(new String[] { String.valueOf(a.getAppointmentId()), status });
        }
    }
}