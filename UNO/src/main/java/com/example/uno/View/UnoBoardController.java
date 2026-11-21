package com.example.uno.View;

import com.example.uno.Controller.Game;
import com.example.uno.Controller.Round;
import com.example.uno.Controller.TurnManager;
import com.example.uno.Model.Card;
import com.example.uno.Model.CardType;
import com.example.uno.Model.Color;
import com.example.uno.Model.DataStructures.SinglyLinkedList;
import com.example.uno.Model.HumanPlayer;
import com.example.uno.Model.Player;
import com.example.uno.Model.PlayerAction;
import com.example.uno.Model.RoundState;
import java.io.IOException;
import java.net.URL;
import javafx.animation.PauseTransition;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public class UnoBoardController {

    public interface RoundFinishedListener {
        void onRoundFinished(Game game, Round finishedRound);
    }

    private static final String CARD_FXML_PATH = "/com/example/uno/uno-card.fxml";

    @FXML
    private BorderPane boardRoot;

    @FXML
    private Label roundTitleLabel;

    @FXML
    private Label turnDirectionLabel;

    @FXML
    private Label deckCountLabel;

    @FXML
    private Label penaltyLabel;

    @FXML
    private HBox playersStrip;

    @FXML
    private StackPane deckContainer;

    @FXML
    private StackPane discardContainer;

    @FXML
    private Label activeColorBadge;

    @FXML
    private Label currentTurnLabel;

    @FXML
    private HBox colorPickerBox;

    @FXML
    private FlowPane handPane;

    @FXML
    private ComboBox<CardType> cheatTypeCombo;

    @FXML
    private ComboBox<Color> cheatColorCombo;

    @FXML
    private TextField cheatValueField;

    @FXML
    private TextArea logArea;

    private final PauseTransition botTimer;
    private Game game;
    private Round round;
    private RoundFinishedListener roundFinishedListener;
    private int pendingPlayCardIndex;
    private boolean pendingPlayIsDrawn;
    private boolean roundNotified;

    public UnoBoardController() {
        this.botTimer = new PauseTransition(Duration.millis(450));
        this.pendingPlayCardIndex = -1;
        this.pendingPlayIsDrawn = false;
        this.roundNotified = false;
    }

    @FXML
    public void initialize() {
        if (cheatTypeCombo != null) {
            cheatTypeCombo.getItems().addAll(CardType.values());
            cheatTypeCombo.setValue(CardType.NUMBER);
        }
        if (cheatColorCombo != null) {
            cheatColorCombo.getItems().addAll(Color.values());
            cheatColorCombo.setValue(Color.RED);
        }
        botTimer.setOnFinished(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                if (round == null || round.isRoundOver()) {
                    notifyRoundFinishedIfNeeded();
                    return;
                }
                Player current = round.getTurnManager().getCurrentPlayer();
                if (current != null && !current.isHuman()) {
                    round.stepTurn();
                    appendStatusMessage();
                    refreshBoard();
                }
            }
        });
    }

    public void configure(RoundFinishedListener listener) {
        this.roundFinishedListener = listener;
    }

    public void setGame(Game game) {
        this.game = game;
        this.round = game != null ? game.getCurrentRound() : null;
        this.pendingPlayCardIndex = -1;
        this.pendingPlayIsDrawn = false;
        this.roundNotified = false;
        setColorPickerVisible(false);
        if (logArea != null) {
            logArea.clear();
        }
        refreshBoard();
    }

    public void stopTimers() {
        botTimer.stop();
    }

    public void refreshBoard() {
        if (boardRoot == null || game == null || round == null) {
            return;
        }
        int roundNumber = game.getRoundsPlayed() + 1;
        TurnManager turnManager = round.getTurnManager();
        Player current = turnManager.getCurrentPlayer();

        roundTitleLabel.setText("ROUND #" + roundNumber + " (" + game.getMode() + ": " + game.getTargetLimit() + ")");
        turnDirectionLabel.setText("Direction: " + (turnManager.isClockwise() ? "CLOCKWISE" : "COUNTER-CLOCKWISE"));
        deckCountLabel.setText("Deck: " + round.getDeckRemaining());
        penaltyLabel.setText("Penalty: " + round.getPendingPenalty());
        currentTurnLabel.setText("Turn: " + (current != null ? current.getName() : "-"));

        updateActiveColorBadge(round.getActiveColor());
        renderPlayersStrip(round.getPlayers(), current);
        renderDeckPile();
        renderDiscardPile(round.getTopCard());
        renderHand(current);

        if (round.isAwaitingColorChoice() && current != null && current.isHuman()) {
            setColorPickerVisible(true);
        } else if (!round.isAwaitingColorChoice() && pendingPlayCardIndex < 0) {
            setColorPickerVisible(false);
        }

        if (round.isRoundOver()) {
            botTimer.stop();
            notifyRoundFinishedIfNeeded();
            return;
        }

        if (current != null && !current.isHuman()) {
            botTimer.playFromStart();
        } else {
            botTimer.stop();
        }
    }

    private void updateActiveColorBadge(Color color) {
        if (activeColorBadge == null) {
            return;
        }
        Color target = color != null ? color : Color.NONE;
        activeColorBadge.setText(target.name());
        if (target == Color.RED) {
            activeColorBadge.setStyle("-fx-background-color: #e53935; -fx-text-fill: #ffffff; -fx-font-weight: bold; -fx-font-size: 14px; -fx-background-radius: 8; -fx-padding: 6 14 6 14;");
        } else if (target == Color.BLUE) {
            activeColorBadge.setStyle("-fx-background-color: #1e88e5; -fx-text-fill: #ffffff; -fx-font-weight: bold; -fx-font-size: 14px; -fx-background-radius: 8; -fx-padding: 6 14 6 14;");
        } else if (target == Color.GREEN) {
            activeColorBadge.setStyle("-fx-background-color: #43a047; -fx-text-fill: #ffffff; -fx-font-weight: bold; -fx-font-size: 14px; -fx-background-radius: 8; -fx-padding: 6 14 6 14;");
        } else if (target == Color.YELLOW) {
            activeColorBadge.setStyle("-fx-background-color: #fbc02d; -fx-text-fill: #111111; -fx-font-weight: bold; -fx-font-size: 14px; -fx-background-radius: 8; -fx-padding: 6 14 6 14;");
        } else {
            activeColorBadge.setStyle("-fx-background-color: #455a64; -fx-text-fill: #ffffff; -fx-font-weight: bold; -fx-font-size: 14px; -fx-background-radius: 8; -fx-padding: 6 14 6 14;");
        }
    }

    private void renderPlayersStrip(Player[] players, Player current) {
        playersStrip.getChildren().clear();
        if (players == null) {
            return;
        }
        for (int i = 0; i < players.length; i++) {
            Player p = players[i];
            boolean active = (p == current);
            Label nameLbl = new Label((active ? "▶ " : "") + p.getName());
            nameLbl.setStyle(active
                    ? "-fx-text-fill: #ffde59; -fx-font-weight: bold; -fx-font-size: 12px;"
                    : "-fx-text-fill: #ffffff; -fx-font-weight: bold; -fx-font-size: 12px;");
            Label statsLbl = new Label("Cards: " + p.getHand().getSize() + " | Pts: " + p.getCurrentGameScore());
            statsLbl.setStyle("-fx-text-fill: #cfd8dc; -fx-font-size: 11px;");

            VBox seat = new VBox(2, nameLbl, statsLbl);
            seat.setStyle(active
                    ? "-fx-background-color: rgba(255, 222, 89, 0.22); -fx-background-radius: 10; -fx-border-color: #ffde59; -fx-border-width: 2; -fx-border-radius: 10; -fx-padding: 6 10 6 10;"
                    : "-fx-background-color: rgba(255, 255, 255, 0.08); -fx-background-radius: 10; -fx-border-color: rgba(255, 255, 255, 0.20); -fx-border-width: 1; -fx-border-radius: 10; -fx-padding: 6 10 6 10;");
            playersStrip.getChildren().add(seat);
        }
    }

    private void renderDeckPile() {
        deckContainer.getChildren().clear();
        CardController.CardClickListener deckListener = new CardController.CardClickListener() {
            @Override
            public void onCardClicked(int cardIndex, Card card) {
                submitHuman(PlayerAction.draw());
            }
        };
        javafx.scene.Node deckNode = createCardNode(null, -1, true, true, deckListener, true);
        if (deckNode != null) {
            deckContainer.getChildren().add(deckNode);
        }
    }

    private void renderDiscardPile(Card topCard) {
        discardContainer.getChildren().clear();
        if (topCard == null) {
            return;
        }
        javafx.scene.Node discardNode = createCardNode(topCard, -1, false, false, null, false);
        if (discardNode != null) {
            discardContainer.getChildren().add(discardNode);
        }
    }

    private void renderHand(Player current) {
        handPane.getChildren().clear();
        if (current == null) {
            return;
        }
        RoundState state = round.createRoundState();
        boolean humanTurn = (current instanceof HumanPlayer) && !round.isRoundOver();
        SinglyLinkedList<Card> hand = current.getHand();
        com.example.uno.Model.DataStructures.Node<Card> listNode = hand.getHead();
        int idx = 0;

        CardController.CardClickListener handListener = new CardController.CardClickListener() {
            @Override
            public void onCardClicked(int cardIndex, Card card) {
                handleHandCardClick(cardIndex, card);
            }
        };

        while (listNode != null) {
            Card card = listNode.getData();
            boolean canPlay = humanTurn && state.isPlayable(card);
            boolean hideFace = !current.isHuman();
            javafx.scene.Node cardNode = createCardNode(card, idx, canPlay, hideFace, handListener, false);
            if (cardNode != null) {
                handPane.getChildren().add(cardNode);
            }
            listNode = listNode.getNext();
            idx++;
        }
    }

    private javafx.scene.Node createCardNode(
            Card card,
            int index,
            boolean playable,
            boolean faceDown,
            CardController.CardClickListener listener,
            boolean backOnly) {
        URL fxmlUrl = UnoBoardController.class.getResource(CARD_FXML_PATH);
        if (fxmlUrl == null) {
            return null;
        }
        try {
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            javafx.scene.Node rootNode = loader.load();
            CardController controller = loader.getController();
            if (controller != null) {
                if (backOnly) {
                    controller.showCardBack(listener);
                } else {
                    controller.setCard(card, index, playable, faceDown, listener);
                }
            }
            return rootNode;
        } catch (IOException ex) {
            return null;
        }
    }

    private void handleHandCardClick(int cardIndex, Card card) {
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
        submitHuman(PlayerAction.play(cardIndex, Color.NONE));
    }

    @FXML
    private void handleDrawAction() {
        submitHuman(PlayerAction.draw());
    }

    @FXML
    private void handlePlayDrawnAction() {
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
        submitHuman(PlayerAction.playDrawn(Color.NONE));
    }

    @FXML
    private void handlePassAction() {
        submitHuman(PlayerAction.pass());
    }

    @FXML
    private void handleUseMachineAction() {
        submitHuman(PlayerAction.useMachine());
    }

    @FXML
    private void handlePickRed() {
        applyChosenColor(Color.RED);
    }

    @FXML
    private void handlePickBlue() {
        applyChosenColor(Color.BLUE);
    }

    @FXML
    private void handlePickGreen() {
        applyChosenColor(Color.GREEN);
    }

    @FXML
    private void handlePickYellow() {
        applyChosenColor(Color.YELLOW);
    }

    private void applyChosenColor(Color chosenColor) {
        setColorPickerVisible(false);
        if (round == null) {
            return;
        }
        if (round.isAwaitingColorChoice()) {
            submitHuman(PlayerAction.chooseColor(chosenColor));
            return;
        }
        if (pendingPlayIsDrawn) {
            pendingPlayCardIndex = -1;
            pendingPlayIsDrawn = false;
            submitHuman(PlayerAction.playDrawn(chosenColor));
            return;
        }
        int idx = pendingPlayCardIndex;
        pendingPlayCardIndex = -1;
        pendingPlayIsDrawn = false;
        submitHuman(PlayerAction.play(idx, chosenColor));
    }

    private void setColorPickerVisible(boolean visible) {
        if (colorPickerBox != null) {
            colorPickerBox.setVisible(visible);
            colorPickerBox.setManaged(visible);
        }
    }

    private void submitHuman(PlayerAction action) {
        if (round == null) {
            return;
        }
        round.submitHumanAction(action);
        appendStatusMessage();
        refreshBoard();
    }

    private void appendStatusMessage() {
        if (round != null && logArea != null && round.getStatusMessage() != null && !round.getStatusMessage().isEmpty()) {
            logArea.appendText(round.getStatusMessage() + "\n");
        }
    }

    private void notifyRoundFinishedIfNeeded() {
        if (roundNotified || round == null || !round.isRoundOver() || game == null) {
            return;
        }
        roundNotified = true;
        game.onRoundCompleted();
        if (roundFinishedListener != null) {
            roundFinishedListener.onRoundFinished(game, round);
        }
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

    @FXML
    private void handleCheatGive() {
        if (round != null && !round.isRoundOver()) {
            round.cheatGiveCard(buildCheatCard());
            refreshBoard();
        }
    }

    @FXML
    private void handleCheatTop() {
        if (round != null && !round.isRoundOver()) {
            round.cheatSetTopCard(buildCheatCard(), cheatColorCombo.getValue());
            refreshBoard();
        }
    }

    @FXML
    private void handleCheatEmptyDeck() {
        if (round != null && !round.isRoundOver()) {
            round.cheatEmptyDeckToOne();
            refreshBoard();
        }
    }

    @FXML
    private void handleCheatWinRound() {
        if (round != null && !round.isRoundOver()) {
            round.cheatWinRound();
            appendStatusMessage();
            refreshBoard();
        }
    }
}