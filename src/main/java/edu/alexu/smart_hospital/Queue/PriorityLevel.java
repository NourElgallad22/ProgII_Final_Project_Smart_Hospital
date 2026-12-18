
package edu.alexu.smart_hospital.Queue;

public enum PriorityLevel {
    NORMAL(0),
    URGENT(1),
    EMERGENCY(2);
    
    private final int rank;
    
    PriorityLevel(int rank){
        this.rank = rank;
        
    }
    public int getRank(){
        return rank;
    }
    public boolean isHigherThan(PriorityLevel other){
        if(other == null){
            return true;
        }
        return this.rank > other.rank;
    }
}
