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

    public int getNumber() {
        return value;
    }

    public void setNumber(int value) {
        this.value = value;
    }
}
