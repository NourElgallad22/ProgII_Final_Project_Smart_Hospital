package edu.alexu.smart_hospital.pharmacy;

import java.util.EnumSet;
import java.util.Set;

public enum PrescriptionStatus {
    PENDING,
    PARTIALLY_DISPENSED,
    DISPENSED,
    REJECTED;
    
    public boolean canTransitionTo(PrescriptionStatus next) {
        if(next==null||this==next) return false;
        return allowedNextStatus().contains(next);
    }
    private Set<PrescriptionStatus> allowedNextStatus() {
        switch(this) {
            case PENDING:
                return EnumSet.of(PARTIALLY_DISPENSED,DISPENSED,REJECTED);
            case PARTIALLY_DISPENSED:
                return EnumSet.of(DISPENSED,REJECTED);
            case DISPENSED:
            case REJECTED:
            default: return EnumSet.noneOf(PrescriptionStatus.class);
        }
    }

}
