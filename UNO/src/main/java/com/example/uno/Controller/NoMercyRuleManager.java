package com.example.uno.Controller;

import com.example.uno.Model.Card;
import com.example.uno.Model.CardType;
import com.example.uno.Model.Color;
import com.example.uno.Model.DataStructures.SinglyLinkedList;
import com.example.uno.Model.GameVariant;

public class NoMercyRuleManager extends RuleManager {

    private static final int MERCY_LIMIT = 25;

    @Override
    public GameVariant getVariant() {
        return GameVariant.NO_MERCY;
    }

    @Override
    public boolean includesSpecialCards() {
        return true;
    }

    @Override
    public int getHandLimit() {
        return MERCY_LIMIT;
    }

    @Override
    public boolean isValidPlay(Card card, Card topCard, Color activeColor, SinglyLinkedList<Card> hand, int pendingPenalty) {
        if (card == null || topCard == null) {
            return false;
        }
        CardType type = card.getType();
        if (pendingPenalty > 0) {
            return type.isDraw();
        }
        if (type == CardType.WILD_DRAW_FOUR || type.isWild()) {
            return true;
        }
        return super.isValidPlay(card, topCard, activeColor, hand, pendingPenalty);
    }
}