package com.example.uno.Model;

public interface RoundState {
    Card getTopCard();
    Color getActiveColor();
    int getPendingPenalty();
    int getDeckRemaining();
    int getDrawnCardIndex();
    boolean isAwaitingColorChoice();
    boolean isPlayable(Card card);
    default boolean hasPendingPenalty() {
        return getPendingPenalty() > 0;
    }
}
