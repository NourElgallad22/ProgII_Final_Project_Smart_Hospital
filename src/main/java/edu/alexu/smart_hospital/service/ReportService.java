/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.alexu.smart_hospital.service;

import edu.alexu.smart_hospital.billing.Invoice;
import edu.alexu.smart_hospital.billing.InvoiceState;
import edu.alexu.smart_hospital.exception.StorageException;
import edu.alexu.smart_hospital.repository.Repository;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ReportService {

    public static class Summary {
        public int count;
        public double billed, collected, outstanding;
    }

    private final Repository<Invoice, String> invoiceRepo;

    public ReportService(Repository<Invoice, String> invoiceRepo) {
        this.invoiceRepo = invoiceRepo;
    }

    /** Any filter may be null, meaning "no filter". */
    public List<Invoice> generate(LocalDate from, LocalDate to, InvoiceState status,
                                  ReportSortStrategy sort) throws StorageException {
        List<Invoice> out = new ArrayList<>();
        for (Invoice inv : invoiceRepo.findAll()) {
            LocalDate d = inv.getCreatedAt().toLocalDate();
            if (from != null && d.isBefore(from)) continue;
            if (to != null && d.isAfter(to)) continue;
            if (status != null && inv.getState() != status) continue;
            out.add(inv);
        }
        return sort.sort(out);
    }

    public Summary summarize(List<Invoice> invoices) {
        Summary s = new Summary();
        s.count = invoices.size();
        for (Invoice inv : invoices) {
            s.billed += inv.getTotal();
            s.collected += inv.getPaid();
            s.outstanding += inv.getRemaining();
        }
        return s;
    }
}
