package com.example.uno.View;

import com.example.uno.Controller.Game;
import com.example.uno.Controller.Round;
import com.example.uno.Controller.TurnManager;
import com.example.uno.Model.Card;
import com.example.uno.Model.CardType;
import com.example.uno.Model.Color;
import com.example.uno.Model.DataStructures.Node;
import com.example.uno.Model.DataStructures.SinglyLinkedList;
import com.example.uno.Model.HumanPlayer;
import com.example.uno.Model.Player;
import com.example.uno.Model.PlayerAction;
import com.example.uno.Model.RoundState;
import javafx.animation.PauseTransition;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public class GameTableView {

    public interface RoundFinishedListener {
        void onRoundFinished(Game game, Round finishedRound);
    }

    private final RoundFinishedListener roundFinishedListener;
    private final BorderPane root;
    private final PauseTransition botTimer;

    private Game game;
    private Round round;
    private int pendingPlayCardIndex;
    private boolean pendingPlayIsDrawn;

    private Label roundHeaderLabel;
    private Label stateInfoLabel;
    private Label topCardLabel;
    private Label activeColorLabel;
    private HBox playersBox;
    private FlowPane handPane;
    private HBox actionControlsBox;
    private HBox colorPickerBox;
    private VBox cheatBox;
    private TextArea logArea;
    private TextField cheatValueField;
    private ComboBox<CardType> cheatTypeCombo;
    private ComboBox<Color> cheatColorCombo;

    public GameTableView(RoundFinishedListener roundFinishedListener) {
        this.roundFinishedListener = roundFinishedListener;
        this.root = new BorderPane();
        this.botTimer = new PauseTransition(Duration.millis(450));
        this.pendingPlayCardIndex = -1;
        this.pendingPlayIsDrawn = false;
        buildLayout();
        configureBotTimer();
    }

    public Parent getRoot() {
        return root;
    }

    public void setGame(Game game) {
        this.game = game;
        this.round = game != null ? game.getCurrentRound() : null;
        this.pendingPlayCardIndex = -1;
        this.pendingPlayIsDrawn = false;
        if (logArea != null) {
            logArea.clear();
        }
        refreshTable();
    }

    public void stopTimers() {
        botTimer.stop();
    }

    private void configureBotTimer() {
        botTimer.setOnFinished(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                if (round == null || round.isRoundOver()) {
                    checkRoundEnd();
                    return;
                }
                Player current = round.getTurnManager().getCurrentPlayer();
                if (current != null && !current.isHuman()) {
                    round.stepTurn();
                    appendStatusLog();
                    refreshTable();
                }
            }
        });
    }

    private void buildLayout() {
        root.setPadding(new Insets(16));

        roundHeaderLabel = new Label("UNO Table");
        roundHeaderLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        stateInfoLabel = new Label();
        stateInfoLabel.setStyle("-fx-font-size: 13px;");

        playersBox = new HBox(10);
        playersBox.setPadding(new Insets(8, 0, 8, 0));

        VBox topSection = new VBox(6, roundHeaderLabel, stateInfoLabel, playersBox);
        root.setTop(topSection);

        topCardLabel = new Label("Top Card: -");
        topCardLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-padding: 12; -fx-border-color: #444444; -fx-border-radius: 6;");

        activeColorLabel = new Label("Active Color: NONE");
        activeColorLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        HBox centerInfo = new HBox(20, topCardLabel, activeColorLabel);
        centerInfo.setAlignment(Pos.CENTER);

        colorPickerBox = buildColorPickerBox();
        colorPickerBox.setVisible(false);
        colorPickerBox.setManaged(false);

        actionControlsBox = buildActionControlsBox();

        handPane = new FlowPane(8, 8);
        handPane.setPadding(new Insets(10));
        ScrollPane handScroll = new ScrollPane(handPane);
        handScroll.setFitToWidth(true);
        handScroll.setPrefHeight(130);

        cheatBox = buildCheatBox();

        logArea = new TextArea();
        logArea.setEditable(false);
        logArea.setPrefRowCount(4);

        VBox centerSection = new VBox(10, centerInfo, colorPickerBox, actionControlsBox, handScroll, cheatBox, logArea);
        centerSection.setPadding(new Insets(10, 0, 0, 0));
        root.setCenter(centerSection);
    }

    private HBox buildActionControlsBox() {
        Button drawButton = new Button("Draw");
        drawButton.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                submitIfHuman(PlayerAction.draw());
            }
        });

        Button playDrawnButton = new Button("Play Drawn");
        playDrawnButton.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                handlePlayDrawnClicked();
            }
        });

        Button passButton = new Button("Pass");
        passButton.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                submitIfHuman(PlayerAction.pass());
            }
        });

        Button machineButton = new Button("Draw Machine");
        machineButton.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                submitIfHuman(PlayerAction.useMachine());
            }
        });

        HBox box = new HBox(10, drawButton, playDrawnButton, passButton, machineButton);
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    private HBox buildColorPickerBox() {
        HBox box = new HBox(8);
        box.setAlignment(Pos.CENTER);
        box.getChildren().add(new Label("Choose Color:"));

        Color[] colors = {Color.RED, Color.BLUE, Color.GREEN, Color.YELLOW};
        for (int i = 0; i < colors.length; i++) {
            final Color c = colors[i];
            Button btn = new Button(c.name());
            btn.setOnAction(new EventHandler<ActionEvent>() {
                @Override
                public void handle(ActionEvent event) {
                    applyColorSelection(c);
                }
            });
            box.getChildren().add(btn);
        }
        return box;
    }

    private VBox buildCheatBox() {
        Label cheatTitle = new Label("Debug / Cheat Controls");
        cheatTitle.setStyle("-fx-font-weight: bold;");

        cheatTypeCombo = new ComboBox<>();
        cheatTypeCombo.getItems().addAll(CardType.values());
        cheatTypeCombo.setValue(CardType.NUMBER);

        cheatColorCombo = new ComboBox<>();
        cheatColorCombo.getItems().addAll(Color.values());
        cheatColorCombo.setValue(Color.RED);

        cheatValueField = new TextField("7");
        cheatValueField.setPrefWidth(55);

        Button giveBtn = new Button("cheat_give");
        giveBtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                if (round != null && !round.isRoundOver()) {
                    round.cheatGiveCard(buildCheatCard());
                    refreshTable();
                }
            }
        });

        Button topBtn = new Button("cheat_top");
        topBtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                if (round != null && !round.isRoundOver()) {
                    Card c = buildCheatCard();
                    Color chosen = cheatColorCombo.getValue();
                    round.cheatSetTopCard(c, chosen);
                    refreshTable();
                }
            }
        });

        Button emptyDeckBtn = new Button("cheat_empty_deck");
        emptyDeckBtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                if (round != null && !round.isRoundOver()) {
                    round.cheatEmptyDeckToOne();
                    refreshTable();
                }
            }
        });

        Button winRoundBtn = new Button("cheat_win_round");
        winRoundBtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                if (round != null && !round.isRoundOver()) {
                    round.cheatWinRound();
                    appendStatusLog();
                    refreshTable();
                }
            }
        });

        HBox row = new HBox(8, cheatTypeCombo, cheatColorCombo, cheatValueField, giveBtn, topBtn, emptyDeckBtn, winRoundBtn);
        row.setAlignment(Pos.CENTER_LEFT);

        VBox box = new VBox(6, cheatTitle, row);
        box.setPadding(new Insets(8));
        box.setStyle("-fx-border-color: #dddddd; -fx-border-radius: 5;");
        return box;
    }

    private Card buildCheatCard() {
        CardType type = cheatTypeCombo.getValue() != null ? cheatTypeCombo.getValue() : CardType.NUMBER;
        Color color = cheatColorCombo.getValue() != null ? cheatColorCombo.getValue() : Color.RED;
        int val = 0;
        if (type == CardType.NUMBER) {
            try {
                val = Integer.parseInt(cheatValueField.getText().trim());
                if (val < 0 || val > 9) {
                    val = 0;
                }
            } catch (NumberFormatException ex) {
                val = 0;
            }
        }
        return new Card(type, color, val);
    }

    private void handleCardClicked(int cardIndex, Card card) {
        if (round == null || round.isRoundOver()) {
            return;
        }
        Player current = round.getTurnManager().getCurrentPlayer();
        if (!(current instanceof HumanPlayer)) {
            return;
        }
        if (card != null && card.isWild()) {
            this.pendingPlayCardIndex = cardIndex;
            this.pendingPlayIsDrawn = false;
            setColorPickerVisible(true);
            return;
        }
        submitIfHuman(PlayerAction.play(cardIndex, Color.NONE));
    }

    private void handlePlayDrawnClicked() {
        if (round == null || round.isRoundOver()) {
            return;
        }
        Player current = round.getTurnManager().getCurrentPlayer();
        if (!(current instanceof HumanPlayer)) {
            return;
        }
        int drawnIdx = round.getDrawnCardIndex();
        if (drawnIdx >= 0) {
            Card drawnCard = current.getHand().get(drawnIdx);
            if (drawnCard != null && drawnCard.isWild()) {
                this.pendingPlayCardIndex = drawnIdx;
                this.pendingPlayIsDrawn = true;
                setColorPickerVisible(true);
                return;
            }
        }
        submitIfHuman(PlayerAction.playDrawn(Color.NONE));
    }

    private void applyColorSelection(Color chosenColor) {
        setColorPickerVisible(false);
        if (round == null) {
            return;
        }
        if (round.isAwaitingColorChoice()) {
            submitIfHuman(PlayerAction.chooseColor(chosenColor));
            return;
        }
        if (pendingPlayIsDrawn) {
            pendingPlayCardIndex = -1;
            pendingPlayIsDrawn = false;
            submitIfHuman(PlayerAction.playDrawn(chosenColor));
            return;
        }
        int idx = pendingPlayCardIndex;
        pendingPlayCardIndex = -1;
        pendingPlayIsDrawn = false;
        submitIfHuman(PlayerAction.play(idx, chosenColor));
    }

    private void setColorPickerVisible(boolean visible) {
        colorPickerBox.setVisible(visible);
        colorPickerBox.setManaged(visible);
    }

    private void submitIfHuman(PlayerAction action) {
        if (round == null) {
            return;
        }
        round.submitHumanAction(action);
        appendStatusLog();
        refreshTable();
    }

    private void appendStatusLog() {
        if (round != null && round.getStatusMessage() != null && !round.getStatusMessage().isEmpty()) {
            logArea.appendText(round.getStatusMessage() + "\n");
        }
    }

    public void refreshTable() {
        if (game == null || round == null) {
            return;
        }
        int roundNum = game.getRoundsPlayed() + 1;
        TurnManager tm = round.getTurnManager();
        String dirText = tm.isClockwise() ? "CLOCKWISE" : "COUNTER-CLOCKWISE";
        Player current = tm.getCurrentPlayer();

        roundHeaderLabel.setText("ROUND #" + roundNum + " | Direction: " + dirText + " | Target: " + game.getTargetLimit() + " (" + game.getMode() + ")");
        stateInfoLabel.setText(
                "Current Turn: " + (current != null ? current.getName() : "-")
                        + " | Deck Remaining: " + round.getDeckRemaining()
                        + " | Pending Draw Penalty: " + round.getPendingPenalty()
        );

        Card top = round.getTopCard();
        topCardLabel.setText("Top Card: " + (top != null ? top.toString() : "NONE"));
        activeColorLabel.setText("Active Color: " + round.getActiveColor());

        playersBox.getChildren().clear();
        Player[] allPlayers = round.getPlayers();
        for (int i = 0; i < allPlayers.length; i++) {
            Player p = allPlayers[i];
            String marker = (p == current) ? "* " : "";
            Label pLabel = new Label(marker + p.getName() + ": " + p.getHand().getSize() + " cards (" + p.getCurrentGameScore() + " pts)");
            pLabel.setStyle("-fx-padding: 6; -fx-border-color: #bbbbbb; -fx-border-radius: 4;");
            playersBox.getChildren().add(pLabel);
        }

        handPane.getChildren().clear();
        if (current != null) {
            RoundState state = round.createRoundState();
            SinglyLinkedList<Card> hand = current.getHand();
            Node<Card> node = hand.getHead();
            int index = 0;
            while (node != null) {
                final int idx = index;
                final Card card = node.getData();
                Button cardBtn = new Button("[" + idx + "] " + card.toString());
                cardBtn.setDisable(!current.isHuman() || !state.isPlayable(card));
                cardBtn.setOnAction(new EventHandler<ActionEvent>() {
                    @Override
                    public void handle(ActionEvent event) {
                        handleCardClicked(idx, card);
                    }
                });
                handPane.getChildren().add(cardBtn);
                node = node.getNext();
                index++;
            }
        }

        if (round.isAwaitingColorChoice() && current != null && current.isHuman()) {
            setColorPickerVisible(true);
        } else if (!round.isAwaitingColorChoice() && pendingPlayCardIndex < 0) {
            setColorPickerVisible(false);
        }

        if (round.isRoundOver()) {
            botTimer.stop();
            checkRoundEnd();
            return;
        }

        if (current != null && !current.isHuman()) {
            botTimer.playFromStart();
        } else {
            botTimer.stop();
        }
    }

    private void checkRoundEnd() {
        if (round != null && round.isRoundOver() && game != null) {
            game.onRoundCompleted();
            if (roundFinishedListener != null) {
                roundFinishedListener.onRoundFinished(game, round);
            }
        }
    }
}