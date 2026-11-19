package com.example.uno.Model;
import com.example.uno.Model.DataStructures.SinglyLinkedList;

public abstract class Player {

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
        hand.sort(hand);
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