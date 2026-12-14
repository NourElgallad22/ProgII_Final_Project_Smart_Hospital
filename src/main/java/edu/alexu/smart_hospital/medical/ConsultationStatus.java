package edu.alexu.smart_hospital.medical;

import java.util.EnumSet;
import java.util.Set;

public enum ConsultationStatus {
    IN_PROGRESS,
    COMPLETED;
    
    public boolean canTransitionTo(ConsultationStatus next) {
        if(next==null||this==next) return false;
        return allowedNextStatus().contains(next);
    }
    private Set<ConsultationStatus> allowedNextStatus() {
        switch(this) {
            case IN_PROGRESS:
                return EnumSet.of(COMPLETED);
            case COMPLETED:
            default: return EnumSet.noneOf(ConsultationStatus.class);
        }
    }
          
}
