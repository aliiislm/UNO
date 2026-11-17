package com.example.uno.Model;

public abstract class Player {
    private Account account;
    private String name;
    private SinglyLinkedList<Card> hand;
    private SinglyLinkedList<Integer> roundScore;
    private int currentGameScore;

    public abstract void chooseAction();
    public void addCard(Card card){
        hand.addLast(card);
    }
    private Card removeCard(int index){
        return hand.removeAt(index);
    }
}
