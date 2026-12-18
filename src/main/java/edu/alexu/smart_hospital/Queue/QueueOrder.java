
package edu.alexu.smart_hospital.Queue;

import java.util.Comparator;

@FunctionalInterface
public interface QueueOrder {
   Comparator<QueueEntry> comparator(); 
    
    
}
