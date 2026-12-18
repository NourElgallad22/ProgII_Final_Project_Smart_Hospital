package edu.alexu.smart_hospital.Queue;

public class TokenGenerator {
    private int currentNumber;

    public TokenGenerator(int lastIssuedNumber) {
        this.currentNumber = lastIssuedNumber < 0 ? 0 : lastIssuedNumber;
    }

    public String nextToken() {
        currentNumber++;
        return "A-" + String.format("%03d", currentNumber);
    }
}