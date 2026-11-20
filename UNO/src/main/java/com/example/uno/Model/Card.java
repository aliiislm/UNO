package com.example.uno.Model;

public class Card {
    private CardType type;
    private Color color;
    private int value;

    public Card(CardType type, Color color, int value) {
        this.type = type;
        this.color = color;
        this.value = value;
    }

    public CardType getType() {
        return type;
    }

    public void setType(CardType type) {
        this.type = type;
    }

    public Color getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public int getValue() {
        return value;
    }

    public void setValue(int value) {
        this.value = value;
    }

    public boolean isWild() {
        return this.type.isWild();
    }

    @Override
    public String toString() {
        if (type == CardType.NUMBER) {
            return color + " " + value;
        }
        if (type == CardType.WILD) {
            return color == Color.NONE ? "WILD" : "WILD (" + color + ")";
        }
        if (type == CardType.WILD_DRAW_FOUR) {
            return color == Color.NONE ? "WILD DRAW FOUR (+4)" : "WILD DRAW FOUR (" + color + ")";
        }
        return color + " " + type;
    }
}