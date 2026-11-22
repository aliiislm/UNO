package com.example.uno.Model;

public enum CardType {
    NUMBER(0),
    SKIP(20),
    REVERSE(20),
    DRAW_TWO(20),
    DISCARD_ALL(30),
    SKIP_EVERYONE(30),
    WILD(50),
    WILD_DRAW_FOUR(50),
    WILD_COLOR_ROULETTE(50),
    WILD_DRAW_SIX(50),
    WILD_DRAW_TEN(50),
    WILD_SWAP_HANDS(50);

    private int points;

    CardType(int points) {
        this.points = points;
    }

    public int getPoints() {
        return points;
    }

    public boolean isWild() {
        return this == WILD
                || this == WILD_DRAW_FOUR
                || this == WILD_COLOR_ROULETTE
                || this == WILD_DRAW_SIX
                || this == WILD_DRAW_TEN
                || this == WILD_SWAP_HANDS;
    }

    public boolean isDraw() {
        return this == DRAW_TWO
                || this == WILD_DRAW_FOUR
                || this == WILD_DRAW_SIX
                || this == WILD_DRAW_TEN;
    }

    public int penaltyValue() {
        if (this == DRAW_TWO) {
            return 2;
        }
        if (this == WILD_DRAW_FOUR) {
            return 4;
        }
        if (this == WILD_DRAW_SIX) {
            return 6;
        }
        if (this == WILD_DRAW_TEN) {
            return 10;
        }
        return 0;
    }
}