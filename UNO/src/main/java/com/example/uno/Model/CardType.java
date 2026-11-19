package com.example.uno.Model;

public enum CardType {
    NUMBER( 0),
    SKIP( 20),
    REVERSE( 20),
    DRAW_TWO( 20),
    WILD( 50),
    WILD_DRAW_FOUR( 50);

    private int points;

    CardType(int points) {
        this.points = points;
    }


    public int getPoints() {
        return points;
    }

    public boolean isWild() {
        return this == WILD || this == WILD_DRAW_FOUR;
    }

    public boolean isDraw() {
        return this == DRAW_TWO || this == WILD_DRAW_FOUR;
    }

    public int penaltyValue() {
        if (this == DRAW_TWO) {
            return 2;
        }
        if (this == WILD_DRAW_FOUR) {
            return 4;
        }
        return 0;
    }
}
