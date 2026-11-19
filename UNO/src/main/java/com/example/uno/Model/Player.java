package com.example.uno.Model;

import com.example.uno.Model.DataStructures.SinglyLinkedList;
import java.util.Comparator;

public abstract class Player {

    private static Comparator<Card> CARD_COMPARATOR = new Comparator<Card>() {
        @Override
        public int compare(Card c1, Card c2) {
            return compareCards(c1, c2);
        }
    };
    private final Account account;
    private final String name;
    private SinglyLinkedList<Card> hand;
    private final SinglyLinkedList<Integer> roundScores;
    private int currentGameScore;

    protected Player(Account account, String name) {
        this.account = account;
        this.name = name;
        this.hand = new SinglyLinkedList<>();
        this.roundScores = new SinglyLinkedList<>();
    }

    public abstract PlayerAction chooseAction(RoundState state);

    public abstract boolean isHuman();

    public void addCard(Card card) {
        hand.addLast(card);
    }

    public Card removeCard(int index) {
        return hand.removeAt(index);
    }

    public void resetHand() {
        hand = new SinglyLinkedList<>();
    }

    public void sortHand() {
        hand.sort(CARD_COMPARATOR);
    }

    private static int compareCards(Card c1, Card c2) {
        int colorComparison = c1.getColor().compareTo(c2.getColor());
        if (colorComparison != 0) {
            return colorComparison;
        }
        int typeComparison = c1.getType().compareTo(c2.getType());
        if (typeComparison != 0) {
            return typeComparison;
        }
        return Integer.compare(c1.getValue(), c2.getValue());
    }

    public void addRoundScore(int points) {
        roundScores.addLast(points);
        currentGameScore += points;
    }

    public Account getAccount() {
        return account;
    }

    public String getName() {
        return name;
    }

    public SinglyLinkedList<Card> getHand() {
        return hand;
    }

    public SinglyLinkedList<Integer> getRoundScores() {
        return roundScores;
    }

    public int getCurrentGameScore() {
        return currentGameScore;
    }
}