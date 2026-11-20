package com.example.uno.Controller;

import com.example.uno.Model.DataStructures.CustomStack;

public class PenaltyManager {
    private CustomStack<Integer> penaltyStack;

    public PenaltyManager() {
        this.penaltyStack = new CustomStack<>();
    }

    public void addPenalty(int amount) {
        if (amount > 0) {
            penaltyStack.push(amount);
        }
    }

    public int consumeAndSumPenalty() {
        return sumPenalty(this.penaltyStack);
    }

    public int sumPenalty(CustomStack<Integer> stack) {
        if (stack == null || stack.isEmpty()) {
            return 0;
        }
        Integer topValue = stack.pop();
        int value = topValue != null ? topValue : 0;
        return value + sumPenalty(stack);
    }

    public int peekTotalPenalty() {
        if (penaltyStack.isEmpty()) {
            return 0;
        }
        CustomStack<Integer> temp = new CustomStack<>();
        int total = 0;
        while (!penaltyStack.isEmpty()) {
            Integer val = penaltyStack.pop();
            int amount = val != null ? val : 0;
            total += amount;
            temp.push(amount);
        }
        while (!temp.isEmpty()) {
            penaltyStack.push(temp.pop());
        }
        return total;
    }

    public boolean hasPendingPenalty() {
        return !penaltyStack.isEmpty();
    }

    public void clear() {
        this.penaltyStack = new CustomStack<>();
    }

    public CustomStack<Integer> getPenaltyStack() {
        return penaltyStack;
    }
}