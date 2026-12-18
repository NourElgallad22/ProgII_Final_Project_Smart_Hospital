
package edu.alexu.smart_hospital.Queue;

import java.util.EnumSet;
import java.util.Set;

public enum QueueStatus {
    WAITING,
    CALLED,
    IN_CONSULTATION,
    NO_SHOW,
    COMPLETED;
    
    private static final long serialVersionUID = 1L;

    public boolean nextReady(QueueStatus next){
        if(next == null || this == next ){
            return false;
        }
        return transitionNextStatus().contains(next);
}
    
    public boolean isTerminal() {
        switch (this) {
        case NO_SHOW:
        case COMPLETED:
            return true;
        case WAITING:
        case CALLED:
        case IN_CONSULTATION:
        default:
            return false;
    }
    }
    public boolean isActiveInWaitingRoom() {
        switch (this) {
        case WAITING:
        case CALLED:
            return true;
        case IN_CONSULTATION:
        case NO_SHOW:
        case COMPLETED:
        default:
            return false;
    }
    }

    public void validateTransitionTo(QueueStatus next) {
        if (!nextReady(next)) {
            throw new IllegalStateException("Invalid QueueStatus transition: " + this + " -> " + next);
        }
    }
    
    private Set<QueueStatus> transitionNextStatus(){
        switch(this){
            case WAITING:
                return EnumSet.of(CALLED, NO_SHOW);
            case CALLED:
                return EnumSet.of(IN_CONSULTATION,WAITING,NO_SHOW);
            case IN_CONSULTATION:
                return EnumSet.of(COMPLETED);
            case NO_SHOW:
            case COMPLETED:
            default:
                return EnumSet.noneOf(QueueStatus.class);
        }
        
    }
}
