package com.example.uno.Model;

public class PlayerAction {
    private static PlayerAction DRAW = new PlayerAction(ActionType.DRAW, -1, Color.NONE);
    private static PlayerAction PASS = new PlayerAction(ActionType.PASS, -1, Color.NONE);
    private static PlayerAction USE_MACHINE = new PlayerAction(ActionType.USE_MACHINE, -1, Color.NONE);
    private static PlayerAction WAIT = new PlayerAction(ActionType.WAIT, -1, Color.NONE);
    private ActionType type;
    private int cardIndex;
    private Color color;

    private PlayerAction(ActionType type, int cardIndex, Color color) {
        this.type = type;
        this.cardIndex = cardIndex;
        this.color = color;
    }

    public static PlayerAction play(int cardIndex, Color color) {
        return new PlayerAction(ActionType.PLAY, cardIndex, color);
    }

    public static PlayerAction playDrawn(Color color) {
        return new PlayerAction(ActionType.PLAY_DRAWN, -1, color);
    }

    public static PlayerAction chooseColor(Color color) {
        return new PlayerAction(ActionType.CHOOSE_COLOR, -1, color);
    }

    public static PlayerAction draw() {
        return DRAW;
    }

    public static PlayerAction pass() {
        return PASS;
    }

    public static PlayerAction useMachine() {
        return USE_MACHINE;
    }

    public static PlayerAction waiting() {
        return WAIT;
    }

    public ActionType getType() {
        return type;
    }

    public int getCardIndex() {
        return cardIndex;
    }

    public Color getColor() {
        return color;
    }
}
