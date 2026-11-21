package com.example.uno.View;

import com.example.uno.Controller.Game;
import com.example.uno.Controller.Round;
import com.example.uno.Model.Card;
import com.example.uno.Model.DataStructures.Node;
import com.example.uno.Model.DataStructures.SinglyLinkedList;
import com.example.uno.Model.Player;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;

public class UnoSummaryController {

    public interface NextRoundListener {
        void onNextRound();
    }

    public interface ReturnToMenuListener {
        void onReturnToMenu();
    }

    @FXML
    private VBox summaryRoot;

    @FXML
    private Label summaryTitleLabel;

    @FXML
    private TextArea summaryDetailsArea;

    @FXML
    private Button nextRoundButton;

    @FXML
    private Button backToMenuButton;

    private NextRoundListener nextRoundListener;
    private ReturnToMenuListener returnToMenuListener;

    public void configure(NextRoundListener nextListener, ReturnToMenuListener menuListener) {
        this.nextRoundListener = nextListener;
        this.returnToMenuListener = menuListener;
    }

    public void setSummary(Game game, Round finishedRound) {
        if (game == null || finishedRound == null) {
            return;
        }
        Player winner = finishedRound.getRoundWinner();
        int pointsEarned = finishedRound.getLastRoundPointsAwarded();

        summaryTitleLabel.setText(game.isGameOver()
                ? "MATCH COMPLETE"
                : "ROUND #" + game.getRoundsPlayed() + " SUMMARY");

        StringBuilder sb = new StringBuilder();
        sb.append("Round Winner: ").append(winner != null ? winner.getName() : "None")
                .append(" (+").append(pointsEarned).append(" pts)\n\n");

        sb.append("Players & Remaining Hands:\n");
        Player[] players = game.getPlayers();
        for (int i = 0; i < players.length; i++) {
            Player p = players[i];
            sb.append(" - ").append(p.getName()).append(": ");
            SinglyLinkedList<Card> hand = p.getHand();
            if (hand.isEmpty()) {
                sb.append("Empty");
            } else {
                Node<Card> curr = hand.getHead();
                while (curr != null) {
                    sb.append(curr.getData().toString());
                    if (curr.getNext() != null) {
                        sb.append(", ");
                    }
                    curr = curr.getNext();
                }
            }
            sb.append(" | Total Score: ").append(p.getCurrentGameScore()).append("\n");
        }

        if (game.isGameOver()) {
            Player champ = game.getGameWinner();
            sb.append("\nFinal Match Winner: ").append(champ != null ? champ.getName() : "None")
                    .append(" (").append(champ != null ? champ.getCurrentGameScore() : 0).append(" pts)\n");
            nextRoundButton.setDisable(true);
        } else {
            nextRoundButton.setDisable(false);
        }

        summaryDetailsArea.setText(sb.toString());
    }

    @FXML
    private void handleNextRound() {
        if (nextRoundListener != null) {
            nextRoundListener.onNextRound();
        }
    }

    @FXML
    private void handleBackToMenu() {
        if (returnToMenuListener != null) {
            returnToMenuListener.onReturnToMenu();
        }
    }
}