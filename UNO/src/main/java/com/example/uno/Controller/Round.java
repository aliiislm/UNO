package com.example.uno.Controller;

import com.example.uno.Model.ActionType;
import com.example.uno.Model.Card;
import com.example.uno.Model.CardType;
import com.example.uno.Model.Color;
import com.example.uno.Model.DataStructures.CustomQueue;
import com.example.uno.Model.DataStructures.Node;
import com.example.uno.Model.DataStructures.SinglyLinkedList;
import com.example.uno.Model.GameVariant;
import com.example.uno.Model.HumanPlayer;
import com.example.uno.Model.Player;
import com.example.uno.Model.PlayerAction;
import com.example.uno.Model.RoundState;
import java.util.Comparator;

public class Round {
    private static Color[] MAIN_COLORS = {Color.RED, Color.YELLOW, Color.GREEN, Color.BLUE};
    private static int INITIAL_CARDS_PER_PLAYER = 7;
    private static int NO_MERCY_HAND_LIMIT = 25;
    private Player[] players;
    private TurnManager turnManager;
    private RuleManager ruleManager;
    private DeckManager deckManager;
    private PenaltyManager penaltyManager;
    private ScoreManager scoreManager;
    private DrawMachine drawMachine;
    private GameVariant variant;
    private Comparator<Card> cardComparator;
    private Color activeColor;
    private int drawnCardIndex;
    private Card drawnCardRef;
    private boolean awaitingColorChoice;
    private boolean openingWildChoice;
    private Card pendingWildCard;
    private Player roundWinner;
    private int lastRoundPointsAwarded;
    private String statusMessage;

    public Round(Player[] players, RuleManager ruleManager, DeckManager deckManager, PenaltyManager penaltyManager, ScoreManager scoreManager, DrawMachine drawMachine) {
        this(players, ruleManager, deckManager, penaltyManager, scoreManager, drawMachine, GameVariant.CLASSIC);
    }

    public Round(Player[] players, RuleManager ruleManager, DeckManager deckManager, PenaltyManager penaltyManager, ScoreManager scoreManager, DrawMachine drawMachine, GameVariant variant) {
        this.players = players;
        this.turnManager = new TurnManager();
        for (int i = 0; i < players.length; i++) {
            this.turnManager.addPlayer(players[i]);
        }
        this.ruleManager = ruleManager;
        this.deckManager = deckManager;
        this.penaltyManager = penaltyManager;
        this.scoreManager = scoreManager;
        this.drawMachine = drawMachine;
        this.variant = variant != null ? variant : GameVariant.CLASSIC;
        this.cardComparator = buildCardComparator();
        this.activeColor = Color.NONE;
        this.drawnCardIndex = -1;
        this.drawnCardRef = null;
        this.awaitingColorChoice = false;
        this.openingWildChoice = false;
        this.pendingWildCard = null;
        this.roundWinner = null;
        this.lastRoundPointsAwarded = 0;
        this.statusMessage = "";
    }

    private Comparator<Card> buildCardComparator() {
        return new Comparator<Card>() {
            @Override
            public int compare(Card c1, Card c2) {
                if (c1 == c2) {
                    return 0;
                }
                if (c1 == null) {
                    return 1;
                }
                if (c2 == null) {
                    return -1;
                }
                int colorCmp = colorOrder(c1.getColor()) - colorOrder(c2.getColor());
                if (colorCmp != 0) {
                    return colorCmp;
                }
                int typeCmp = typeOrder(c1.getType()) - typeOrder(c2.getType());
                if (typeCmp != 0) {
                    return typeCmp;
                }
                return Integer.compare(c1.getValue(), c2.getValue());
            }
        };
    }

    private int colorOrder(Color color) {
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

    private int typeOrder(CardType type) {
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

    private void sortHand(Player player) {
        if (player != null && player.getHand() != null) {
            player.getHand().sort(cardComparator);
        }
    }

    private int indexOfCard(SinglyLinkedList<Card> hand, Card target) {
        if (hand == null || target == null) {
            return -1;
        }
        Node<Card> curr = hand.getHead();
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

    public void startRound() {
        this.drawnCardIndex = -1;
        this.drawnCardRef = null;
        this.awaitingColorChoice = false;
        this.openingWildChoice = false;
        this.pendingWildCard = null;
        this.roundWinner = null;
        this.lastRoundPointsAwarded = 0;
        penaltyManager.clear();
        deckManager.resetAndShuffleDeck(variant);

        for (int i = 0; i < players.length; i++) {
            players[i].resetHand();
        }
        for (int c = 0; c < INITIAL_CARDS_PER_PLAYER; c++) {
            for (int p = 0; p < players.length; p++) {
                Card drawn = deckManager.drawCard();
                if (drawn != null) {
                    players[p].addCard(drawn);
                }
            }
        }
        for (int i = 0; i < players.length; i++) {
            sortHand(players[i]);
        }
        Card openingCard = deckManager.drawCard();
        while (openingCard != null && openingCard.getType() == CardType.WILD_DRAW_FOUR) {
            openingCard.setColor(Color.NONE);
            deckManager.getDrawQueue().enqueue(openingCard);
            Card[] temp = drainQueueToArray(deckManager.getDrawQueue());
            deckManager.shuffle(temp);
            for (int i = 0; i < temp.length; i++) {
                deckManager.getDrawQueue().enqueue(temp[i]);
            }
            openingCard = deckManager.drawCard();
        }
        if (openingCard != null) {
            deckManager.discardCard(openingCard);
            if (openingCard.getType() == CardType.WILD) {
                this.activeColor = Color.NONE;
                this.pendingWildCard = openingCard;
                this.awaitingColorChoice = true;
                this.openingWildChoice = true;
                this.statusMessage = "Opening card is WILD. " + turnManager.getCurrentPlayer().getName() + " must choose a color.";
            } else {
                this.activeColor = ruleManager.applyOpeningCardEffect(openingCard, turnManager, penaltyManager.getPenaltyStack());
                this.statusMessage = "Round started (" + variant + "). Opening card: " + openingCard;
            }
        }
    }

    public boolean submitHumanAction(PlayerAction action) {
        Player current = turnManager.getCurrentPlayer();
        if (current instanceof HumanPlayer) {
            ((HumanPlayer) current).submit(action);
            return stepTurn();
        }
        return false;
    }

    public boolean stepTurn() {
        if (isRoundOver()) {
            return false;
        }
        Player current = turnManager.getCurrentPlayer();
        if (current == null) {
            return false;
        }

        PlayerAction action = current.chooseAction(createRoundState());
        if (action == null || action.getType() == ActionType.WAIT) {
            return false;
        }

        ActionType type = action.getType();
        if (type == ActionType.CHOOSE_COLOR) {
            return handleChooseColor(current, action.getColor());
        }
        if (awaitingColorChoice) {
            this.statusMessage = "Choose a color first.";
            return false;
        }
        if (type == ActionType.PLAY) {
            return handlePlay(current, action.getCardIndex(), action.getColor());
        }
        if (type == ActionType.DRAW) {
            return handleDraw(current);
        }
        if (type == ActionType.PLAY_DRAWN) {
            return handlePlayDrawn(current, action.getColor());
        }
        if (type == ActionType.PASS) {
            return handlePass(current);
        }
        if (type == ActionType.USE_MACHINE) {
            return handleUseMachine(current);
        }
        return false;
    }

    private boolean handleChooseColor(Player current, Color chosenColor) {
        if (!awaitingColorChoice || pendingWildCard == null) {
            return false;
        }
        Color resolved = normalizeMainColor(chosenColor);
        pendingWildCard.setColor(resolved);
        this.activeColor = resolved;
        boolean wasOpening = this.openingWildChoice;
        this.awaitingColorChoice = false;
        this.openingWildChoice = false;
        this.pendingWildCard = null;
        this.drawnCardIndex = -1;
        this.drawnCardRef = null;
        this.statusMessage = current.getName() + " chose color " + resolved + ".";
        if (!wasOpening) {
            turnManager.advanceTurn(1);
        }
        return true;
    }

    private boolean handlePlay(Player current, int cardIndex, Color chosenColor) {
        if (drawnCardIndex >= 0) {
            this.statusMessage = "You already drew a card this turn; use play_drawn or pass.";
            return false;
        }
        sortHand(current);
        SinglyLinkedList<Card> hand = current.getHand();
        Card card = hand.get(cardIndex);
        if (card == null) {
            this.statusMessage = "Invalid card index.";
            return false;
        }
        Card previousTop = getTopCard();
        int pending = penaltyManager.peekTotalPenalty();
        if (!ruleManager.isValidPlay(card, previousTop, activeColor, hand, pending, variant)) {
            this.statusMessage = "Illegal move.";
            return false;
        }

        Card played = hand.removeAt(cardIndex);
        deckManager.discardCard(played);
        this.drawnCardIndex = -1;
        this.drawnCardRef = null;
        sortHand(current);

        if (checkAndFinishRoundIfEmpty(current)) {
            return true;
        }

        if (played.isWild()) {
            Color resolved = normalizeMainColor(chosenColor);
            played.setColor(resolved);
            this.activeColor = resolved;
            if (played.getType() == CardType.WILD_DRAW_FOUR) {
                int mult = (variant == GameVariant.LABOUBOU) ? 2 : 1;
                penaltyManager.addPenalty(played.getType().penaltyValue() * mult);
            }
            turnManager.advanceTurn(1);
        } else {
            this.activeColor = ruleManager.applyCardEffect(played, chosenColor, turnManager, penaltyManager.getPenaltyStack(), variant, previousTop);
        }
        this.statusMessage = current.getName() + " played " + played + ".";
        return true;
    }

    private boolean handleDraw(Player current) {
        if (drawnCardIndex >= 0) {
            this.statusMessage = "Already drew a card this turn.";
            return false;
        }
        if (penaltyManager.hasPendingPenalty()) {
            int totalPenalty = penaltyManager.consumeAndSumPenalty();
            drawMultipleCards(current, totalPenalty);
            sortHand(current);
            this.drawnCardIndex = -1;
            this.drawnCardRef = null;
            if (checkMercyKnockoutIfNeeded(current)) {
                return true;
            }
            this.statusMessage = current.getName() + " drew " + totalPenalty + " penalty cards.";
            turnManager.advanceTurn(1);
            return true;
        }

        Card drawn = deckManager.drawCard();
        if (drawn == null) {
            this.drawnCardIndex = -1;
            this.drawnCardRef = null;
            this.statusMessage = "No cards available to draw; turn passes.";
            turnManager.advanceTurn(1);
            return true;
        }
        current.addCard(drawn);
        sortHand(current);
        if (checkMercyKnockoutIfNeeded(current)) {
            return true;
        }
        this.drawnCardRef = drawn;
        this.drawnCardIndex = indexOfCard(current.getHand(), drawn);
        this.statusMessage = current.getName() + " drew a card.";
        return true;
    }

    private boolean handlePlayDrawn(Player current, Color chosenColor) {
        if (drawnCardIndex < 0 && drawnCardRef == null) {
            this.statusMessage = "No drawn card available to play.";
            return false;
        }
        sortHand(current);
        SinglyLinkedList<Card> hand = current.getHand();
        int actualIndex = indexOfCard(hand, drawnCardRef);
        if (actualIndex < 0) {
            actualIndex = drawnCardIndex;
        }
        Card drawn = hand.get(actualIndex);
        if (drawn == null) {
            this.drawnCardIndex = -1;
            this.drawnCardRef = null;
            return false;
        }
        Card previousTop = getTopCard();
        int pending = penaltyManager.peekTotalPenalty();
        if (!ruleManager.isValidPlay(drawn, previousTop, activeColor, hand, pending, variant)) {
            this.statusMessage = "Drawn card is not playable.";
            return false;
        }

        Card played = hand.removeAt(actualIndex);
        deckManager.discardCard(played);
        this.drawnCardIndex = -1;
        this.drawnCardRef = null;
        sortHand(current);

        if (checkAndFinishRoundIfEmpty(current)) {
            return true;
        }

        if (played.isWild()) {
            Color resolved = normalizeMainColor(chosenColor);
            played.setColor(resolved);
            this.activeColor = resolved;
            if (played.getType() == CardType.WILD_DRAW_FOUR) {
                int mult = (variant == GameVariant.LABOUBOU) ? 2 : 1;
                penaltyManager.addPenalty(played.getType().penaltyValue() * mult);
            }
            turnManager.advanceTurn(1);
        } else {
            this.activeColor = ruleManager.applyCardEffect(played, chosenColor, turnManager, penaltyManager.getPenaltyStack(), variant, previousTop);
        }
        this.statusMessage = current.getName() + " played drawn card " + played + ".";
        return true;
    }

    private boolean handlePass(Player current) {
        if (drawnCardIndex < 0 && drawnCardRef == null) {
            this.statusMessage = "Cannot pass before drawing.";
            return false;
        }
        this.drawnCardIndex = -1;
        this.drawnCardRef = null;
        this.statusMessage = current.getName() + " passed.";
        turnManager.advanceTurn(1);
        return true;
    }

    private boolean handleUseMachine(Player current) {
        if (!penaltyManager.hasPendingPenalty()) {
            this.statusMessage = "No active draw penalty for Draw Machine.";
            return false;
        }
        penaltyManager.clear();
        this.drawnCardIndex = -1;
        this.drawnCardRef = null;
        DrawMachine.SpinResult result = drawMachine.spin();
        if (result.getType() == DrawMachine.OutcomeType.DRAW_CARDS) {
            drawMultipleCards(current, result.getCardsToDraw());
            sortHand(current);
            if (checkMercyKnockoutIfNeeded(current)) {
                return true;
            }
            this.statusMessage = current.getName() + " used Draw Machine and drew " + result.getCardsToDraw() + " cards.";
            turnManager.advanceTurn(1);
        } else if (result.getType() == DrawMachine.OutcomeType.LOSE_TURN) {
            this.statusMessage = current.getName() + " used Draw Machine and lost turn.";
            turnManager.advanceTurn(1);
        } else {
            this.statusMessage = current.getName() + " used Draw Machine with no penalty.";
            turnManager.advanceTurn(1);
        }
        return true;
    }

    private void drawMultipleCards(Player player, int count) {
        for (int i = 0; i < count; i++) {
            Card c = deckManager.drawCard();
            if (c != null) {
                player.addCard(c);
            }
        }
    }

    private boolean checkMercyKnockoutIfNeeded(Player player) {
        if (variant != GameVariant.NO_MERCY || player == null || isRoundOver()) {
            return false;
        }
        if (player.getHand().getSize() >= NO_MERCY_HAND_LIMIT) {
            while (!player.getHand().isEmpty()) {
                Card discarded = player.getHand().removeAt(0);
                if (discarded != null) {
                    deckManager.discardCard(discarded);
                }
            }
            Player survivingLeader = null;
            int activeHands = 0;
            for (int i = 0; i < players.length; i++) {
                if (players[i] != null && !players[i].getHand().isEmpty()) {
                    activeHands++;
                    survivingLeader = players[i];
                }
            }
            if (activeHands == 1 && survivingLeader != null) {
                this.roundWinner = survivingLeader;
                this.lastRoundPointsAwarded = scoreManager.awardRoundWinner(players, survivingLeader);
                this.statusMessage = player.getName() + " hit 25+ cards (No Mercy knockout)! " + survivingLeader.getName() + " wins the round for +" + this.lastRoundPointsAwarded + " points!";
                return true;
            }
            this.statusMessage = player.getName() + " hit 25+ cards and was knocked out of the round!";
            turnManager.advanceTurn(1);
            return true;
        }
        return false;
    }

    private boolean checkAndFinishRoundIfEmpty(Player player) {
        if (player.getHand().isEmpty()) {
            this.roundWinner = player;
            this.lastRoundPointsAwarded = scoreManager.awardRoundWinner(players, player);
            this.statusMessage = player.getName() + " won the round for +" + this.lastRoundPointsAwarded + " points!";
            return true;
        }
        return false;
    }

    private Color normalizeMainColor(Color color) {
        if (color != null && color != Color.NONE) {
            return color;
        }
        return MAIN_COLORS[0];
    }

    private Card[] drainQueueToArray(CustomQueue<Card> queue) {
        int size = queue.size();
        Card[] arr = new Card[size];
        int idx = 0;
        while (!queue.isEmpty()) {
            arr[idx++] = queue.dequeue();
        }
        return arr;
    }

    public void cheatGiveCard(Card card) {
        Player current = turnManager.getCurrentPlayer();
        if (current != null && card != null) {
            current.addCard(card);
            sortHand(current);
        }
    }

    public void cheatSetTopCard(Card card, Color newColor) {
        if (card != null) {
            deckManager.discardCard(card);
            if (newColor != null && newColor != Color.NONE) {
                this.activeColor = newColor;
            } else if (!card.isWild()) {
                this.activeColor = card.getColor();
            }
        }
    }

    public void cheatEmptyDeckToOne() {
        CustomQueue<Card> queue = deckManager.getDrawQueue();
        while (queue.size() > 1) {
            queue.dequeue();
        }
    }

    public void cheatWinRound() {
        Player current = turnManager.getCurrentPlayer();
        if (current == null || isRoundOver()) {
            return;
        }
        SinglyLinkedList<Card> hand = current.getHand();
        while (hand.getSize() > 1) {
            hand.removeAt(hand.getSize() - 1);
        }
        if (hand.getSize() == 1) {
            Card last = hand.removeAt(0);
            deckManager.discardCard(last);
        }
        checkAndFinishRoundIfEmpty(current);
    }

    public RoundState createRoundState() {
        Player current = turnManager.getCurrentPlayer();
        SinglyLinkedList<Card> hand = current != null ? current.getHand() : new SinglyLinkedList<>();
        Card top = getTopCard();
        Color currentActiveColor = this.activeColor;
        int pending = penaltyManager.peekTotalPenalty();
        int remaining = deckManager.getDeckRemaining();
        int drawnIdx = this.drawnCardIndex;
        boolean waitingColor = this.awaitingColorChoice;
        GameVariant activeVariant = this.variant;

        return new RoundState() {
            @Override
            public Card getTopCard() {
                return top;
            }

            @Override
            public Color getActiveColor() {
                return currentActiveColor;
            }

            @Override
            public int getPendingPenalty() {
                return pending;
            }

            @Override
            public int getDeckRemaining() {
                return remaining;
            }

            @Override
            public int getDrawnCardIndex() {
                return drawnIdx;
            }

            @Override
            public boolean isAwaitingColorChoice() {
                return waitingColor;
            }

            @Override
            public boolean isPlayable(Card card) {
                return ruleManager.isValidPlay(card, top, currentActiveColor, hand, pending, activeVariant);
            }
        };
    }

    public boolean isRoundOver() {
        return roundWinner != null;
    }

    public Player getRoundWinner() {
        return roundWinner;
    }

    public int getLastRoundPointsAwarded() {
        return lastRoundPointsAwarded;
    }

    public Color getActiveColor() {
        return activeColor;
    }

    public Card getTopCard() {
        return deckManager.getTopCard();
    }

    public int getPendingPenalty() {
        return penaltyManager.peekTotalPenalty();
    }

    public int getDeckRemaining() {
        return deckManager.getDeckRemaining();
    }

    public TurnManager getTurnManager() {
        return turnManager;
    }

    public Player[] getPlayers() {
        return players;
    }

    public GameVariant getVariant() {
        return variant;
    }

    public String getStatusMessage() {
        return statusMessage;
    }

    public boolean isAwaitingColorChoice() {
        return awaitingColorChoice;
    }

    public int getDrawnCardIndex() {
        return drawnCardIndex;
    }
}