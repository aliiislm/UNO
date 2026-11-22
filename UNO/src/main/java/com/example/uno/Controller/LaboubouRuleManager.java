package com.example.uno.Controller;

import com.example.uno.Model.Card;
import com.example.uno.Model.CardType;
import com.example.uno.Model.Color;
import com.example.uno.Model.DataStructures.CustomStack;
import com.example.uno.Model.GameVariant;

public class LaboubouRuleManager extends RuleManager {

    @Override
    public GameVariant getVariant() {
        return GameVariant.LABOUBOU;
    }

    @Override
    public boolean includesSpecialCards() {
        return true;
    }

    @Override
    public int getPenaltyMultiplier() {
        return 2;
    }

    @Override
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

        boolean exactMatchBonus = false;
        if (!card.isWild() && previousTopCard != null) {
            boolean sameColor = previousTopCard.getColor() == card.getColor();
            boolean sameTypeOrValue = (previousTopCard.getType() == type)
                    && (type != CardType.NUMBER || previousTopCard.getValue() == card.getValue());
            if (sameColor && sameTypeOrValue) {
                exactMatchBonus = true;
            }
        }

        if (type.isDraw()) {
            if (penaltyStack != null) {
                penaltyStack.push(type.penaltyValue() * getPenaltyMultiplier());
            }
            if (turnManager != null) {
                turnManager.advanceTurn(1);
            }
        } else if (type == CardType.SKIP) {
            if (turnManager != null) {
                turnManager.advanceTurn(exactMatchBonus ? 1 : 2);
            }
        } else if (type == CardType.REVERSE) {
            if (turnManager != null) {
                turnManager.applyReverse();
                if (exactMatchBonus) {
                    turnManager.advanceTurn(0);
                }
            }
        } else {
            if (turnManager != null) {
                turnManager.advanceTurn(exactMatchBonus ? 0 : 1);
            }
        }
        return nextActiveColor;
    }
}