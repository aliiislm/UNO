package com.example.uno.Controller;

import java.util.Random;

public class DrawMachine {

    public enum OutcomeType {
        DRAW_CARDS,
        LOSE_TURN,
        NO_PENALTY
    }

    public static class SpinResult {
        private OutcomeType type;
        private int cardsToDraw;

        public SpinResult(OutcomeType type, int cardsToDraw) {
            this.type = type;
            this.cardsToDraw = cardsToDraw;
        }

        public OutcomeType getType() {
            return type;
        }

        public int getCardsToDraw() {
            return cardsToDraw;
        }
    }

    private int[] weights;
    private int[] prefixSums;
    private SpinResult[] results;
    private int totalWeight;
    private Random random;

    public DrawMachine() {
        this(new int[]{1, 2, 2}, new SpinResult[]{new SpinResult(OutcomeType.DRAW_CARDS, 2), new SpinResult(OutcomeType.LOSE_TURN, 0), new SpinResult(OutcomeType.NO_PENALTY, 0)}, new Random());
    }

    public DrawMachine(int[] weights, SpinResult[] results, Random random) {
        if (weights == null || results == null || weights.length == 0 || weights.length != results.length) {
            throw new IllegalArgumentException("Invalid weights or results configuration");
        }
        this.weights = new int[weights.length];
        this.prefixSums = new int[weights.length];
        this.results = new SpinResult[results.length];
        this.random = random != null ? random : new Random();
        int running = 0;
        for (int i = 0; i < weights.length; i++) {
            this.weights[i] = weights[i];
            this.results[i] = results[i];
            running += weights[i];
            this.prefixSums[i] = running;
        }
        this.totalWeight = running;
    }

    public SpinResult spin() {
        int r = random.nextInt(totalWeight);
        for (int i = 0; i < prefixSums.length; i++) {
            if (weights[i] > 0 && r < prefixSums[i]) {
                return results[i];
            }
        }
        return results[results.length - 1];
    }

    public int getTotalWeight() {
        return totalWeight;
    }

    public int[] getPrefixSums() {
        int[] copy = new int[prefixSums.length];
        for (int i = 0; i < prefixSums.length; i++) {
            copy[i] = prefixSums[i];
        }
        return copy;
    }
}