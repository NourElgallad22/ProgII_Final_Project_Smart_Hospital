package edu.alexu.smart_hospital.Appointment;

import java.util.EnumSet;
import java.util.Set;

public enum AppointmentStatus {
    BOOKED, CHECKED_IN, IN_PROGRESS, COMPLETED, CANCELLED, NO_SHOW;
    
    private static final long serialVersionUID = 1L;
    
   public boolean nextReady(AppointmentStatus next){
       if(next == null || this == next){
           return false;
       }
       return transitionNextSatus().contains(next);
   } 
   private Set<AppointmentStatus> transitionNextSatus(){
       switch(this){
           case BOOKED:
               return EnumSet.of(CHECKED_IN, CANCELLED, NO_SHOW);
           case CHECKED_IN:
               return EnumSet.of(IN_PROGRESS, CANCELLED, NO_SHOW);
           case IN_PROGRESS:
              return EnumSet.of(COMPLETED);
           case COMPLETED:
           case CANCELLED:
           case NO_SHOW:
           default:
               return EnumSet.noneOf(AppointmentStatus.class);

               
       }
   }
    
}
//IN_PROGRESS = consultation started