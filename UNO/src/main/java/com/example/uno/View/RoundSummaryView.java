package com.example.uno.View;

import com.example.uno.Controller.Game;
import com.example.uno.Controller.Round;
import com.example.uno.Model.Card;
import com.example.uno.Model.DataStructures.Node;
import com.example.uno.Model.DataStructures.SinglyLinkedList;
import com.example.uno.Model.Player;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class RoundSummaryView {

    public interface NextRoundListener {
        void onNextRound();
    }

    public interface ReturnToMenuListener {
        void onReturnToMenu();
    }

    private final NextRoundListener nextRoundListener;
    private final ReturnToMenuListener returnToMenuListener;
    private final VBox root;

    private Label titleLabel;
    private TextArea summaryArea;
    private Button nextRoundButton;
    private Button backToMenuButton;

    public RoundSummaryView(NextRoundListener nextRoundListener, ReturnToMenuListener returnToMenuListener) {
        this.nextRoundListener = nextRoundListener;
        this.returnToMenuListener = returnToMenuListener;
        this.root = new VBox(14);
        buildLayout();
    }

    public Parent getRoot() {
        return root;
    }

    public void setSummary(Game game, Round finishedRound) {
        if (game == null || finishedRound == null) {
            return;
        }
        Player winner = finishedRound.getRoundWinner();
        int pointsEarned = finishedRound.getLastRoundPointsAwarded();

        titleLabel.setText(game.isGameOver() ? "Match Complete!" : "Round #" + game.getRoundsPlayed() + " Summary");

        StringBuilder sb = new StringBuilder();
        sb.append("Round Winner: ").append(winner != null ? winner.getName() : "None")
                .append(" (+").append(pointsEarned).append(" pts)\n\n");

        sb.append("Remaining Cards:\n");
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
            sb.append(" | Total Game Score: ").append(p.getCurrentGameScore()).append("\n");
        }

        if (game.isGameOver()) {
            Player champ = game.getGameWinner();
            sb.append("\nFinal Game Winner: ").append(champ != null ? champ.getName() : "None")
                    .append(" (").append(champ != null ? champ.getCurrentGameScore() : 0).append(" pts)\n");
            nextRoundButton.setDisable(true);
        } else {
            nextRoundButton.setDisable(false);
        }

        summaryArea.setText(sb.toString());
    }

    private void buildLayout() {
        root.setPadding(new Insets(20));

        titleLabel = new Label("Round Summary");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        summaryArea = new TextArea();
        summaryArea.setEditable(false);
        summaryArea.setPrefRowCount(14);

        nextRoundButton = new Button("Next Round");
        nextRoundButton.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                if (nextRoundListener != null) {
                    nextRoundListener.onNextRound();
                }
            }
        });

        backToMenuButton = new Button("Back to Menu");
        backToMenuButton.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                if (returnToMenuListener != null) {
                    returnToMenuListener.onReturnToMenu();
                }
            }
        });

        HBox buttons = new HBox(12, nextRoundButton, backToMenuButton);
        root.getChildren().addAll(titleLabel, summaryArea, buttons);
    }
}