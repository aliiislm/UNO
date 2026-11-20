package com.example.uno.Controller;

import com.example.uno.Model.Account;
import com.example.uno.Model.Card;
import com.example.uno.Model.CardType;
import com.example.uno.Model.DataStructures.Node;
import com.example.uno.Model.Player;

public class ScoreManager {

    public int calculateCardPoints(Card card) {
        if (card == null) {
            return 0;
        }
        if (card.getType() == CardType.NUMBER) {
            return card.getValue();
        }
        return card.getType().getPoints();
    }

    public int calculateHandScore(Node<Card> node) {
        if (node == null) {
            return 0;
        }
        return calculateCardPoints(node.getData()) + calculateHandScore(node.getNext());
    }

    public int awardRoundWinner(Player[] players, Player winner) {
        if (players == null || winner == null) {
            return 0;
        }
        int totalPoints = 0;
        for (int i = 0; i < players.length; i++) {
            Player player = players[i];
            if (player != null && player != winner) {
                totalPoints += calculateHandScore(player.getHand().getHead());
            }
        }
        winner.addRoundScore(totalPoints);
        return totalPoints;
    }

    public boolean isGameOver(Player[] players, String mode, int limit, int roundsPlayed) {
        if (players == null || mode == null) {
            return false;
        }
        if ("rounds".equalsIgnoreCase(mode)) {
            return roundsPlayed >= limit;
        }
        for (int i = 0; i < players.length; i++) {
            if (players[i] != null && players[i].getCurrentGameScore() >= limit) {
                return true;
            }
        }
        return false;
    }

    public Player determineGameWinner(Player[] players) {
        if (players == null || players.length == 0) {
            return null;
        }
        Player best = players[0];
        for (int i = 1; i < players.length; i++) {
            if (players[i] != null && (best == null || players[i].getCurrentGameScore() > best.getCurrentGameScore())) {
                best = players[i];
            }
        }
        return best;
    }

    public void recordGameResults(Player[] players, Player gameWinner) {
        if (players == null) {
            return;
        }
        for (int i = 0; i < players.length; i++) {
            Player player = players[i];
            if (player != null && player.getAccount() != null) {
                Account account = player.getAccount();
                account.setGamesPlayed(account.getGamesPlayed() + 1);
                account.setTotalScore(account.getTotalScore() + player.getCurrentGameScore());
                if (player == gameWinner) {
                    account.setWins(account.getWins() + 1);
                }
            }
        }
    }
}