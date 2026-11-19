package com.example.uno.Model;

import com.example.uno.Model.DataStructures.Node;
import com.example.uno.Model.DataStructures.SinglyLinkedList;

public class BotPlayer extends Player {

    private static final Color[] COLOR_PRIORITY = {Color.RED, Color.BLUE, Color.GREEN, Color.YELLOW};

    public BotPlayer(String name) {
        super(null, name);
    }

    @Override
    public PlayerAction chooseAction(RoundState state) {
        SinglyLinkedList<Card> hand = getHand();
        if (state.isAwaitingColorChoice()) {
            return PlayerAction.chooseColor(pickBestColor(hand, -1));
        }
        int drawnIndex = state.getDrawnCardIndex();
        if (drawnIndex >= 0) {
            Card drawn = hand.get(drawnIndex);
            if (state.isPlayable(drawn)) {
                return PlayerAction.playDrawn(colorChoiceFor(drawn, hand, drawnIndex));
            }
            return PlayerAction.pass();
        }
        if (state.hasPendingPenalty()) {
            int penaltyCard = findFirstDrawCard(hand);
            if (penaltyCard >= 0) {
                return PlayerAction.play(penaltyCard, colorChoiceFor(hand.get(penaltyCard), hand, penaltyCard));
            }
            return PlayerAction.draw();
        }
        int chosen = findBestPlayable(hand, state);
        if (chosen >= 0) {
            return PlayerAction.play(chosen, colorChoiceFor(hand.get(chosen), hand, chosen));
        }
        return PlayerAction.draw();
    }

    @Override
    public boolean isHuman() {
        return false;
    }

    private int findFirstDrawCard(SinglyLinkedList<Card> hand) {
        Node<Card> current = hand.getHead();
        int index = 0;
        while (current != null) {
            if (current.getData().getType().isDraw()) {
                return index;
            }
            current = current.getNext();
            index++;
        }
        return -1;
    }

    private int findBestPlayable(SinglyLinkedList<Card> hand, RoundState state) {
        int wildIndex = -1;
        int wildFourIndex = -1;
        Node<Card> current = hand.getHead();
        int index = 0;
        while (current != null) {
            Card card = current.getData();
            if (state.isPlayable(card)) {
                if (card.getType() == CardType.WILD) {
                    wildIndex = wildIndex < 0 ? index : wildIndex;
                } else if (card.getType() == CardType.WILD_DRAW_FOUR) {
                    wildFourIndex = wildFourIndex < 0 ? index : wildFourIndex;
                } else {
                    return index;
                }
            }
            current = current.getNext();
            index++;
        }
        return wildIndex >= 0 ? wildIndex : wildFourIndex;
    }

    private Color colorChoiceFor(Card card, SinglyLinkedList<Card> hand, int cardIndex) {
        if (card.isWild()) {
            return pickBestColor(hand, cardIndex);
        }
        return Color.NONE;
    }

    private Color pickBestColor(SinglyLinkedList<Card> hand, int cardIndex) {
        int red = 0;
        int blue = 0;
        int green = 0;
        int yellow = 0;
        Node<Card> current = hand.getHead();
        int index = 0;
        while (current != null) {
            if (index != cardIndex) {
                Color color = current.getData().getColor();
                if (color == Color.RED) {
                    red++;
                } else if (color == Color.BLUE) {
                    blue++;
                } else if (color == Color.GREEN) {
                    green++;
                } else if (color == Color.YELLOW) {
                    yellow++;
                }
            }
            current = current.getNext();
            index++;
        }

        Color bestColor = COLOR_PRIORITY[0];
        int bestCount = red;
        for (int i = 1; i < COLOR_PRIORITY.length; i++) {
            Color candidate = COLOR_PRIORITY[i];
            int count = countForColor(candidate, red, blue, green, yellow);
            if (count > bestCount) {
                bestCount = count;
                bestColor = candidate;
            }
        }
        return bestColor;
    }

    private int countForColor(Color color, int red, int blue, int green, int yellow) {
        if (color == Color.RED) {
            return red;
        }
        if (color == Color.BLUE) {
            return blue;
        }
        if (color == Color.GREEN) {
            return green;
        }
        if (color == Color.YELLOW) {
            return yellow;
        }
        return 0;
    }
}