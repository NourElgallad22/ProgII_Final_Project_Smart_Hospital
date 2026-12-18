
package edu.alexu.smart_hospital.Queue;

public class TokenGenerator {
    
    private int currentNumber;
    
    public TokenGenerator(){
        this.currentNumber = 0;
    }
    public String nextToken(){
        currentNumber++;
        return"A-" + String.format("%03d", currentNumber);
    }
    
    public void reset(){
        currentNumber = 0;
    }
}
