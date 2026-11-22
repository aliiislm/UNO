package com.example.uno.Controller;

import com.example.uno.Model.Card;
import com.example.uno.Model.CardType;
import com.example.uno.Model.Color;
import com.example.uno.Model.DataStructures.CustomStack;
import com.example.uno.Model.DataStructures.Node;
import com.example.uno.Model.DataStructures.SinglyLinkedList;
import com.example.uno.Model.GameVariant;

public class RuleManager {

    public GameVariant getVariant() {
        return GameVariant.CLASSIC;
    }

    public boolean includesSpecialCards() {
        return false;
    }

    public int getHandLimit() {
        return 0;
    }

    public int getPenaltyMultiplier() {
        return 1;
    }

    public boolean isValidPlay(Card card, Card topCard, Color activeColor, SinglyLinkedList<Card> hand, int pendingPenalty) {
        if (card == null || topCard == null) {
            return false;
        }
        CardType type = card.getType();

        if (pendingPenalty > 0) {
            return type.isDraw();
        }
        if (type == CardType.WILD) {
            return true;
        }
        if (type == CardType.WILD_DRAW_FOUR) {
            return !hasColorInHand(hand, activeColor);
        }
        if (activeColor != null && activeColor != Color.NONE && card.getColor() == activeColor) {
            return true;
        }
        if (type == CardType.NUMBER && topCard.getType() == CardType.NUMBER) {
            return card.getValue() == topCard.getValue();
        }
        return type != CardType.NUMBER && type == topCard.getType();
    }

    public boolean hasColorInHand(SinglyLinkedList<Card> hand, Color targetColor) {
        if (hand == null || targetColor == null || targetColor == Color.NONE) {
            return false;
        }
        Node<Card> current = hand.getHead();
        while (current != null) {
            Card c = current.getData();
            if (c != null && c.getColor() == targetColor) {
                return true;
            }
            current = current.getNext();
        }
        return false;
    }

    public Color applyCardEffect(
            Card card,
            Color chosenColor,
            TurnManager turnManager,
            CustomStack<Integer> penaltyStack) {
        return applyCardEffect(card, chosenColor, turnManager, penaltyStack, null);
    }

    public Color applyCardEffect(
            Card card,
            Color chosenColor,
            TurnManager turnManager,
            CustomStack<Integer> penaltyStack,
            Card previousTopCard) {
        if (card == null) {
            return chosenColor != null ? chosenColor : Color.NONE;
        }
        CardType type = card.getType();
        Color nextActiveColor = card.isWild()
                ? (chosenColor != null && chosenColor != Color.NONE ? chosenColor : Color.RED)
                : card.getColor();

        if (type.isDraw()) {
            if (penaltyStack != null) {
                penaltyStack.push(type.penaltyValue() * getPenaltyMultiplier());
            }
            if (turnManager != null) {
                turnManager.advanceTurn(1);
            }
        } else if (type == CardType.SKIP) {
            if (turnManager != null) {
                turnManager.advanceTurn(2);
            }
        } else if (type == CardType.REVERSE) {
            if (turnManager != null) {
                turnManager.applyReverse();
            }
        } else {
            if (turnManager != null) {
                turnManager.advanceTurn(1);
            }
        }
        return nextActiveColor;
    }

    public Color applyOpeningCardEffect(
            Card startingCard,
            TurnManager turnManager,
            CustomStack<Integer> penaltyStack) {
        if (startingCard == null) {
            return Color.NONE;
        }
        CardType type = startingCard.getType();
        if (type == CardType.SKIP) {
            if (turnManager != null) {
                turnManager.advanceTurn(1);
            }
            return startingCard.getColor();
        }
        if (type == CardType.REVERSE) {
            if (turnManager != null) {
                turnManager.applyReverse();
            }
            return startingCard.getColor();
        }
        if (type == CardType.DRAW_TWO) {
            if (penaltyStack != null) {
                penaltyStack.push(type.penaltyValue() * getPenaltyMultiplier());
            }
            return startingCard.getColor();
        }
        if (type == CardType.WILD) {
            return Color.NONE;
        }
        return startingCard.getColor();
    }
}