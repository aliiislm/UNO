package com.example.uno.Controller;

import com.example.uno.Model.Card;
import com.example.uno.Model.CardType;
import com.example.uno.Model.Color;
import com.example.uno.Model.DataStructures.CustomQueue;
import com.example.uno.Model.DataStructures.CustomStack;
import com.example.uno.Model.GameVariant;
import java.util.Random;

public class DeckManager {
    private static final Color[] MAIN_COLORS = {Color.RED, Color.YELLOW, Color.GREEN, Color.BLUE};
    private static final int STANDARD_DECK_SIZE = 108;
    private static final int EXTRA_VARIANT_CARDS = 32;

    private CustomQueue<Card> drawQueue;
    private CustomStack<Card> discardPile;
    private final Random random;

    public DeckManager() {
        this(new Random());
    }

    public DeckManager(Random random) {
        this.random = random != null ? random : new Random();
        this.drawQueue = new CustomQueue<>();
        this.discardPile = new CustomStack<>();
    }

    public void resetAndShuffleDeck() {
        resetAndShuffleDeck(new RuleManager());
    }

    public void resetAndShuffleDeck(GameVariant variant) {
        resetAndShuffleDeck(ruleManagerFor(variant));
    }

    public void resetAndShuffleDeck(RuleManager ruleManager) {
        this.drawQueue = new CustomQueue<>();
        this.discardPile = new CustomStack<>();
        Card[] cards = buildDeckArray(ruleManager);
        shuffle(cards);
        for (int i = 0; i < cards.length; i++) {
            drawQueue.enqueue(cards[i]);
        }
    }

    public Card[] buildStandardDeckArray() {
        return buildDeckArray(new RuleManager());
    }

    public Card[] buildDeckArray(GameVariant variant) {
        return buildDeckArray(ruleManagerFor(variant));
    }

    public Card[] buildDeckArray(RuleManager ruleManager) {
        RuleManager activeRules = ruleManager != null ? ruleManager : new RuleManager();
        boolean includeSpecials = activeRules.includesSpecialCards();
        int totalSize = STANDARD_DECK_SIZE + (includeSpecials ? EXTRA_VARIANT_CARDS : 0);
        Card[] cards = new Card[totalSize];
        int index = 0;

        for (int c = 0; c < MAIN_COLORS.length; c++) {
            Color color = MAIN_COLORS[c];
            cards[index++] = new Card(CardType.NUMBER, color, 0);

            for (int value = 1; value <= 9; value++) {
                cards[index++] = new Card(CardType.NUMBER, color, value);
                cards[index++] = new Card(CardType.NUMBER, color, value);
            }

            for (int copy = 0; copy < 2; copy++) {
                cards[index++] = new Card(CardType.SKIP, color, 0);
                cards[index++] = new Card(CardType.REVERSE, color, 0);
                cards[index++] = new Card(CardType.DRAW_TWO, color, 0);
            }
        }

        for (int i = 0; i < 4; i++) {
            cards[index++] = new Card(CardType.WILD, Color.NONE, 0);
            cards[index++] = new Card(CardType.WILD_DRAW_FOUR, Color.NONE, 0);
        }

        if (includeSpecials) {
            for (int c = 0; c < MAIN_COLORS.length; c++) {
                Color color = MAIN_COLORS[c];
                cards[index++] = new Card(CardType.DISCARD_ALL, color, 0);
                cards[index++] = new Card(CardType.SKIP_EVERYONE, color, 0);
            }

            for (int i = 0; i < 2; i++) {
                cards[index++] = new Card(CardType.WILD_COLOR_ROULETTE, Color.NONE, 0);
                cards[index++] = new Card(CardType.WILD_DRAW_SIX, Color.NONE, 0);
                cards[index++] = new Card(CardType.WILD_DRAW_TEN, Color.NONE, 0);
                cards[index++] = new Card(CardType.WILD_SWAP_HANDS, Color.NONE, 0);
            }
        }

        return cards;
    }

    private RuleManager ruleManagerFor(GameVariant variant) {
        if (variant == GameVariant.NO_MERCY) {
            return new NoMercyRuleManager();
        }
        if (variant == GameVariant.LABOUBOU) {
            return new LaboubouRuleManager();
        }
        return new RuleManager();
    }

    public void shuffle(Card[] cards) {
        if (cards == null || cards.length <= 1) {
            return;
        }
        for (int i = cards.length - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            Card temp = cards[i];
            cards[i] = cards[j];
            cards[j] = temp;
        }
    }

    public void rebuildDeckFromDiscard() {
        if (discardPile.size() <= 1) {
            return;
        }
        Card topCard = discardPile.pop();
        int count = discardPile.size();
        Card[] pool = new Card[count];
        int actualCount = 0;

        while (!discardPile.isEmpty()) {
            Card card = discardPile.pop();
            if (card != null) {
                if (card.isWild()) {
                    card.setColor(Color.NONE);
                }
                pool[actualCount++] = card;
            }
        }

        Card[] trimmed = new Card[actualCount];
        for (int i = 0; i < actualCount; i++) {
            trimmed[i] = pool[i];
        }

        shuffle(trimmed);
        for (int i = 0; i < trimmed.length; i++) {
            drawQueue.enqueue(trimmed[i]);
        }

        if (topCard != null) {
            discardPile.push(topCard);
        }
    }

    public Card drawCard() {
        if (drawQueue.isEmpty()) {
            rebuildDeckFromDiscard();
        }
        if (drawQueue.isEmpty()) {
            return null;
        }
        return drawQueue.dequeue();
    }

    public void discardCard(Card card) {
        if (card != null) {
            discardPile.push(card);
        }
    }

    public Card getTopCard() {
        return discardPile.top();
    }

    public int getDeckRemaining() {
        return drawQueue.size();
    }

    public CustomQueue<Card> getDrawQueue() {
        return drawQueue;
    }

    public CustomStack<Card> getDiscardPile() {
        return discardPile;
    }
}