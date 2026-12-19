/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.alexu.smart_hospital.service;

import edu.alexu.smart_hospital.billing.Invoice;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public interface ReportSortStrategy {

    List<Invoice> sort(List<Invoice> invoices);
    String getLabel();   // text shown in the "Sort by" combo box

    class SortByDate implements ReportSortStrategy {
        public List<Invoice> sort(List<Invoice> l) {
            List<Invoice> c = new ArrayList<>(l);
            c.sort(Comparator.comparing(Invoice::getCreatedAt).reversed());   // newest first
            return c;
        }
        public String getLabel() { return "Date (newest first)"; }
    }

    class SortByAmount implements ReportSortStrategy {
        public List<Invoice> sort(List<Invoice> l) {
            List<Invoice> c = new ArrayList<>(l);
            c.sort(Comparator.comparingDouble(Invoice::getTotal).reversed());  // biggest first
            return c;
        }
        public String getLabel() { return "Amount (highest first)"; }
    }

    class SortByStatus implements ReportSortStrategy {
        public List<Invoice> sort(List<Invoice> l) {
            List<Invoice> c = new ArrayList<>(l);
            c.sort(Comparator.comparing(Invoice::getState));   // enum order: UNPAID, PARTIALLY_PAID, PAID
            return c;
        }
        public String getLabel() { return "Status (unpaid first)"; }
    }

    class SortByPatient implements ReportSortStrategy {
        public List<Invoice> sort(List<Invoice> l) {
            List<Invoice> c = new ArrayList<>(l);
            c.sort(Comparator.comparing(Invoice::getPatientId));
            return c;
        }
        public String getLabel() { return "Patient ID"; }
    }
}