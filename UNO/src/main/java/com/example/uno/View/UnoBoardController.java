package com.example.uno.View;

import com.example.uno.Controller.Game;
import com.example.uno.Controller.Round;
import com.example.uno.Controller.TurnManager;
import com.example.uno.Model.Card;
import com.example.uno.Model.CardType;
import com.example.uno.Model.Color;
import com.example.uno.Model.DataStructures.SinglyLinkedList;
import com.example.uno.Model.GameVariant;
import com.example.uno.Model.GeminiBotPlayer;
import com.example.uno.Model.HumanPlayer;
import com.example.uno.Model.Player;
import com.example.uno.Model.PlayerAction;
import com.example.uno.Model.RoundState;
import java.io.IOException;
import java.net.URL;
import java.util.Comparator;
import javafx.animation.PauseTransition;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.*;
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
    private Button undoButton;

    @FXML
    private Button redoButton;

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
    private final Comparator<Card> cardComparator;
    private Game game;
    private Round round;
    private RoundFinishedListener roundFinishedListener;
    private int pendingPlayCardIndex;
    private boolean pendingPlayIsDrawn;
    private boolean roundNotified;
    private Card lastDrawnCardRef;

    public UnoBoardController() {
        this.botTimer = new PauseTransition(Duration.millis(450));
        this.cardComparator = createCardComparator();
        this.pendingPlayCardIndex = -1;
        this.pendingPlayIsDrawn = false;
        this.roundNotified = false;
        this.lastDrawnCardRef = null;
    }

    private Comparator<Card> createCardComparator() {
        return new Comparator<Card>() {
            @Override
            public int compare(Card first, Card second) {
                if (first == second) {
                    return 0;
                }
                if (first == null) {
                    return 1;
                }
                if (second == null) {
                    return -1;
                }
                int colorDiff = rankColor(first.getColor()) - rankColor(second.getColor());
                if (colorDiff != 0) {
                    return colorDiff;
                }
                int typeDiff = rankType(first.getType()) - rankType(second.getType());
                if (typeDiff != 0) {
                    return typeDiff;
                }
                return Integer.compare(first.getValue(), second.getValue());
            }
        };
    }

    private int rankColor(Color color) {
        if (color == Color.RED) {
            return 0;
        }
        if (color == Color.BLUE) {
            return 1;
        }
        if (color == Color.GREEN) {
            return 2;
        }
        if (color == Color.YELLOW) {
            return 3;
        }
        return 4;
    }

    private int rankType(CardType type) {
        if (type == CardType.NUMBER) {
            return 0;
        }
        if (type == CardType.SKIP) {
            return 1;
        }
        if (type == CardType.REVERSE) {
            return 2;
        }
        if (type == CardType.DRAW_TWO) {
            return 3;
        }
        if (type == CardType.WILD) {
            return 4;
        }
        if (type == CardType.WILD_DRAW_FOUR) {
            return 5;
        }
        return 6;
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
                    sortAllHands();
                    if (logArea != null) {
                        if (current instanceof GeminiBotPlayer) {
                            GeminiBotPlayer gBot = (GeminiBotPlayer) current;
                            logArea.appendText("[" + gBot.getName() + " -> " + gBot.getLastDecisionInfo() + "]\n");
                        } else {
                            logArea.appendText("[" + current.getName() + " -> LOCAL_BOT]\n");
                        }
                    }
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
        this.lastDrawnCardRef = null;
        setColorPickerVisible(false);
        if (logArea != null) {
            logArea.clear();
        }
        sortAllHands();
        refreshBoard();
    }

    public void stopTimers() {
        botTimer.stop();
    }

    private GameVariant resolveActiveVariant() {
        if (round != null && round.getVariant() != null) {
            return round.getVariant();
        }
        if (game != null && game.getVariant() != null) {
            return game.getVariant();
        }
        return GameVariant.CLASSIC;
    }

    private void sortAllHands() {
        if (round == null || round.getPlayers() == null) {
            return;
        }
        Player[] players = round.getPlayers();
        for (int i = 0; i < players.length; i++) {
            if (players[i] != null && players[i].getHand() != null) {
                players[i].getHand().sort(cardComparator);
            }
        }
    }

    private int findCardIndexInHand(SinglyLinkedList<Card> hand, Card target) {
        if (hand == null || target == null) {
            return -1;
        }
        com.example.uno.Model.DataStructures.Node<Card> curr = hand.getHead();
        int idx = 0;
        while (curr != null) {
            if (curr.getData() == target) {
                return idx;
            }
            curr = curr.getNext();
            idx++;
        }
        return -1;
    }

    public void refreshBoard() {
        if (boardRoot == null || game == null || round == null) {
            return;
        }
        sortAllHands();
        GameVariant activeVariant = resolveActiveVariant();
        int roundNumber = game.getRoundsPlayed() + 1;
        TurnManager turnManager = round.getTurnManager();
        Player current = turnManager.getCurrentPlayer();

        roundTitleLabel.setText("ROUND #" + roundNumber + " [" + activeVariant + "] (" + game.getMode() + ": " + game.getTargetLimit() + ")");
        turnDirectionLabel.setText("Direction: " + (turnManager.isClockwise() ? "CLOCKWISE" : "COUNTER-CLOCKWISE"));
        deckCountLabel.setText("Deck: " + round.getDeckRemaining());
        penaltyLabel.setText("Penalty: " + round.getPendingPenalty());
        currentTurnLabel.setText("Turn: " + (current != null ? current.getName() : "-"));

        updateActiveColorBadge(round.getActiveColor());
        renderPlayersStrip(round.getPlayers(), current);
        renderDeckPile(activeVariant);
        renderDiscardPile(round.getTopCard(), activeVariant);
        renderHand(current, activeVariant);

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

        if (undoButton != null) {
            undoButton.setDisable(!round.canUndo());
        }
        if (redoButton != null) {
            redoButton.setDisable(!round.canRedo());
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

    private void renderDeckPile(GameVariant activeVariant) {
        deckContainer.getChildren().clear();
        CardController.CardClickListener deckListener = new CardController.CardClickListener() {
            @Override
            public void onCardClicked(int cardIndex, Card card) {
                captureDrawnCardAndSubmit(PlayerAction.draw());
            }
        };
        Node deckNode = createCardNode(null, -1, true, true, deckListener, true, activeVariant);
        if (deckNode != null) {
            deckContainer.getChildren().add(deckNode);
        }
    }

    private void renderDiscardPile(Card topCard, GameVariant activeVariant) {
        discardContainer.getChildren().clear();
        if (topCard == null) {
            return;
        }
        Node discardNode = createCardNode(topCard, -1, false, false, null, false, activeVariant);
        if (discardNode != null) {
            discardContainer.getChildren().add(discardNode);
        }
    }

    private void renderHand(Player current, GameVariant activeVariant) {
        handPane.getChildren().clear();
        if (current == null) {
            return;
        }
        current.getHand().sort(cardComparator);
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
            Node cardNode = createCardNode(card, idx, canPlay, hideFace, handListener, false, activeVariant);
            if (cardNode != null) {
                handPane.getChildren().add(cardNode);
            }
            listNode = listNode.getNext();
            idx++;
        }
    }

    private Node createCardNode(
            Card card,
            int index,
            boolean playable,
            boolean faceDown,
            CardController.CardClickListener listener,
            boolean backOnly,
            GameVariant activeVariant) {
        URL fxmlUrl = UnoBoardController.class.getResource(CARD_FXML_PATH);
        if (fxmlUrl == null) {
            return null;
        }
        try {
            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Node rootNode = loader.load();
            CardController controller = loader.getController();
            if (controller != null) {
                if (backOnly) {
                    controller.showCardBack(listener, activeVariant);
                } else {
                    controller.setCard(card, index, playable, faceDown, listener, activeVariant);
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
        captureDrawnCardAndSubmit(PlayerAction.draw());
    }

    private void captureDrawnCardAndSubmit(PlayerAction action) {
        if (round == null || round.isRoundOver()) {
            return;
        }
        Player current = round.getTurnManager().getCurrentPlayer();
        if (current instanceof HumanPlayer) {
            submitHuman(action);
            int drawnIdx = round.getDrawnCardIndex();
            if (drawnIdx >= 0 && drawnIdx < current.getHand().getSize()) {
                this.lastDrawnCardRef = current.getHand().get(drawnIdx);
            } else {
                this.lastDrawnCardRef = null;
            }
            current.getHand().sort(cardComparator);
            refreshBoard();
        }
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
        current.getHand().sort(cardComparator);
        int drawnIdx = findCardIndexInHand(current.getHand(), lastDrawnCardRef);
        if (drawnIdx < 0) {
            drawnIdx = round.getDrawnCardIndex();
        }
        if (drawnIdx >= 0 && drawnIdx < current.getHand().getSize()) {
            Card drawnCard = current.getHand().get(drawnIdx);
            if (drawnCard != null && drawnCard.isWild()) {
                this.pendingPlayCardIndex = drawnIdx;
                this.pendingPlayIsDrawn = true;
                setColorPickerVisible(true);
                return;
            }
        }
        this.lastDrawnCardRef = null;
        submitHuman(PlayerAction.playDrawn(Color.NONE));
    }

    @FXML
    private void handlePassAction() {
        this.lastDrawnCardRef = null;
        submitHuman(PlayerAction.pass());
    }

    @FXML
    private void handleUseMachineAction() {
        this.lastDrawnCardRef = null;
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
            lastDrawnCardRef = null;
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
        sortAllHands();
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
            sortAllHands();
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

    @FXML
    private void handleUndoAction() {
        if (round == null) {
            return;
        }
        botTimer.stop();
        this.pendingPlayCardIndex = -1;
        this.pendingPlayIsDrawn = false;
        this.lastDrawnCardRef = null;
        setColorPickerVisible(false);
        if (round.undo()) {
            sortAllHands();
            appendStatusMessage();
            refreshBoard();
        }
    }

    @FXML
    private void handleRedoAction() {
        if (round == null) {
            return;
        }
        botTimer.stop();
        this.pendingPlayCardIndex = -1;
        this.pendingPlayIsDrawn = false;
        this.lastDrawnCardRef = null;
        setColorPickerVisible(false);
        if (round.redo()) {
            sortAllHands();
            appendStatusMessage();
            refreshBoard();
        }
    }
}