package com.example.uno.Controller;

import com.example.uno.Model.DataStructures.DoublyCircularLinkedList;
import com.example.uno.Model.DataStructures.Node;
import com.example.uno.Model.Player;

public class TurnManager {
    private final DoublyCircularLinkedList<Player> players;
    private Node<Player> currentNode;
    private boolean isClockwise;

    public TurnManager() {
        this.players = new DoublyCircularLinkedList<>();
        this.currentNode = null;
        this.isClockwise = true;
    }

    public void addPlayer(Player p) {
        if (p == null) {
            return;
        }
        players.addLast(p);
        if (currentNode == null) {
            currentNode = players.getHead();
        }
    }

    public Player getCurrentPlayer() {
        if (currentNode == null) {
            return null;
        }
        return currentNode.getData();
    }

    public int getCurrentPlayerIndex() {
        if (currentNode == null || players.isEmpty()) {
            return -1;
        }
        Node<Player> runner = players.getHead();
        int size = players.size();
        for (int i = 0; i < size; i++) {
            if (runner == currentNode) {
                return i;
            }
            runner = runner.getNext();
        }
        return -1;
    }

    public void restoreState(int targetIndex, boolean clockwise) {
        this.isClockwise = clockwise;
        if (players.isEmpty() || targetIndex < 0 || targetIndex >= players.size()) {
            this.currentNode = players.isEmpty() ? null : players.getHead();
            return;
        }
        Node<Player> runner = players.getHead();
        for (int i = 0; i < targetIndex; i++) {
            runner = runner.getNext();
        }
        this.currentNode = runner;
    }

    public Player peekNextPlayer() {
        if (currentNode == null || players.isEmpty()) {
            return null;
        }
        Node<Player> nextNode = isClockwise ? currentNode.getNext() : currentNode.getPrevious();
        return nextNode != null ? nextNode.getData() : null;
    }

    public void advanceTurn(int steps) {
        if (currentNode == null || players.isEmpty() || steps <= 0) {
            return;
        }
        int size = players.size();
        int effectiveSteps = steps % size;
        for (int i = 0; i < effectiveSteps; i++) {
            currentNode = isClockwise ? currentNode.getNext() : currentNode.getPrevious();
        }
    }

    public void reverseDirection() {
        isClockwise = !isClockwise;
    }

    public void applyReverse() {
        if (currentNode == null || players.isEmpty()) {
            return;
        }
        if (players.size() == 2) {
            advanceTurn(2);
        } else {
            reverseDirection();
            advanceTurn(1);
        }
    }

    public boolean removePlayer(Player target) {
        if (target == null || players.isEmpty() || currentNode == null) {
            return false;
        }
        Node<Player> runner = players.getHead();
        int count = players.size();
        for (int i = 0; i < count; i++) {
            if (runner.getData() == target) {
                Node<Player> replacement = isClockwise ? runner.getNext() : runner.getPrevious();
                if (runner == currentNode) {
                    currentNode = (count == 1) ? null : (replacement == runner ? null : replacement);
                }
                players.removeAt(i);
                if (players.isEmpty()) {
                    currentNode = null;
                }
                return true;
            }
            runner = runner.getNext();
        }
        return false;
    }

    public boolean isClockwise() {
        return isClockwise;
    }

    public int getPlayerCount() {
        return players.size();
    }
}