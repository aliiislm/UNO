package com.example.uno.Controller;

import com.example.uno.Model.ActionType;
import com.example.uno.Model.Card;
import com.example.uno.Model.CardType;
import com.example.uno.Model.Color;
import com.example.uno.Model.DataStructures.CustomQueue;
import com.example.uno.Model.DataStructures.CustomStack;
import com.example.uno.Model.DataStructures.Node;
import com.example.uno.Model.DataStructures.SinglyLinkedList;
import com.example.uno.Model.GameVariant;
import com.example.uno.Model.HumanPlayer;
import com.example.uno.Model.Player;
import com.example.uno.Model.PlayerAction;
import com.example.uno.Model.RoundState;
import java.util.Comparator;
import java.util.Random;

public class Round {
    private static final Color[] MAIN_COLORS = {Color.RED, Color.YELLOW, Color.GREEN, Color.BLUE};
    private static final int INITIAL_CARDS_PER_PLAYER = 7;

    private static final class RoundSnapshot {
        private final Card[][] playerHands;
        private final Card[] drawQueueCards;
        private final Card[] discardPileBottomToTop;
        private final int[] penaltyValuesBottomToTop;
        private final int turnPlayerIndex;
        private final boolean turnClockwise;
        private final Color activeColor;
        private final int drawnCardIndex;
        private final Card drawnCardRef;
        private final boolean awaitingColorChoice;
        private final boolean openingWildChoice;
        private final Card pendingWildCard;
        private final Player roundWinner;
        private final int lastRoundPointsAwarded;
        private final String statusMessage;

        private RoundSnapshot(
                Card[][] playerHands,
                Card[] drawQueueCards,
                Card[] discardPileBottomToTop,
                int[] penaltyValuesBottomToTop,
                int turnPlayerIndex,
                boolean turnClockwise,
                Color activeColor,
                int drawnCardIndex,
                Card drawnCardRef,
                boolean awaitingColorChoice,
                boolean openingWildChoice,
                Card pendingWildCard,
                Player roundWinner,
                int lastRoundPointsAwarded,
                String statusMessage) {
            this.playerHands = playerHands;
            this.drawQueueCards = drawQueueCards;
            this.discardPileBottomToTop = discardPileBottomToTop;
            this.penaltyValuesBottomToTop = penaltyValuesBottomToTop;
            this.turnPlayerIndex = turnPlayerIndex;
            this.turnClockwise = turnClockwise;
            this.activeColor = activeColor;
            this.drawnCardIndex = drawnCardIndex;
            this.drawnCardRef = drawnCardRef;
            this.awaitingColorChoice = awaitingColorChoice;
            this.openingWildChoice = openingWildChoice;
            this.pendingWildCard = pendingWildCard;
            this.roundWinner = roundWinner;
            this.lastRoundPointsAwarded = lastRoundPointsAwarded;
            this.statusMessage = statusMessage;
        }
    }

    private Player[] players;
    private TurnManager turnManager;
    private RuleManager ruleManager;
    private DeckManager deckManager;
    private PenaltyManager penaltyManager;
    private ScoreManager scoreManager;
    private DrawMachine drawMachine;
    private GameVariant variant;
    private Comparator<Card> cardComparator;
    private Random random;
    private CustomStack<RoundSnapshot> undoStack;
    private CustomStack<RoundSnapshot> redoStack;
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
        this(players, ruleManager, deckManager, penaltyManager, scoreManager, drawMachine, resolveVariantFromRuleManager(ruleManager));
    }

    public Round(Player[] players, RuleManager ruleManager, DeckManager deckManager, PenaltyManager penaltyManager, ScoreManager scoreManager, DrawMachine drawMachine, GameVariant variant) {
        this.players = players;
        this.turnManager = new TurnManager();
        for (int i = 0; i < players.length; i++) {
            this.turnManager.addPlayer(players[i]);
        }
        this.ruleManager = resolveRuleManager(ruleManager, variant);
        this.deckManager = deckManager;
        this.penaltyManager = penaltyManager;
        this.scoreManager = scoreManager;
        this.drawMachine = drawMachine;
        this.variant = variant != null ? variant : this.ruleManager.getVariant();
        this.cardComparator = buildCardComparator();
        this.random = new Random();
        this.undoStack = new CustomStack<>();
        this.redoStack = new CustomStack<>();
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

    private static GameVariant resolveVariantFromRuleManager(RuleManager rules) {
        if (rules != null && rules.getVariant() != null) {
            return rules.getVariant();
        }
        return GameVariant.CLASSIC;
    }

    private static RuleManager resolveRuleManager(RuleManager provided, GameVariant targetVariant) {
        if (provided != null) {
            return provided;
        }
        if (targetVariant == GameVariant.NO_MERCY) {
            return new NoMercyRuleManager();
        }
        if (targetVariant == GameVariant.LABOUBOU) {
            return new LaboubouRuleManager();
        }
        return new RuleManager();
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

    private Card cloneCard(Card source) {
        if (source == null) {
            return null;
        }
        return new Card(source.getType(), source.getColor(), source.getValue());
    }

    private Card[] cloneCardArray(Card[] source) {
        if (source == null) {
            return new Card[0];
        }
        Card[] copy = new Card[source.length];
        for (int i = 0; i < source.length; i++) {
            copy[i] = cloneCard(source[i]);
        }
        return copy;
    }

    private RoundSnapshot captureSnapshot() {
        Card[][] handsCopy = new Card[players.length][];
        for (int i = 0; i < players.length; i++) {
            SinglyLinkedList<Card> hand = players[i] != null ? players[i].getHand() : null;
            int size = hand != null ? hand.getSize() : 0;
            handsCopy[i] = new Card[size];
            for (int j = 0; j < size; j++) {
                handsCopy[i][j] = cloneCard(hand.get(j));
            }
        }

        CustomQueue<Card> queue = deckManager.getDrawQueue();
        Card[] queueCopy = new Card[queue.size()];
        CustomQueue<Card> tempQueue = new CustomQueue<>();
        int qIdx = 0;
        while (!queue.isEmpty()) {
            Card c = queue.dequeue();
            queueCopy[qIdx++] = cloneCard(c);
            tempQueue.enqueue(c);
        }
        while (!tempQueue.isEmpty()) {
            queue.enqueue(tempQueue.dequeue());
        }

        CustomStack<Card> discard = deckManager.getDiscardPile();
        Card[] discardTopToBottom = new Card[discard.size()];
        CustomStack<Card> tempDiscard = new CustomStack<>();
        int dIdx = 0;
        while (!discard.isEmpty()) {
            Card c = discard.pop();
            discardTopToBottom[dIdx++] = cloneCard(c);
            tempDiscard.push(c);
        }
        while (!tempDiscard.isEmpty()) {
            discard.push(tempDiscard.pop());
        }
        Card[] discardBottomToTop = new Card[discardTopToBottom.length];
        for (int i = 0; i < discardTopToBottom.length; i++) {
            discardBottomToTop[i] = discardTopToBottom[discardTopToBottom.length - 1 - i];
        }

        CustomStack<Integer> pStack = penaltyManager.getPenaltyStack();
        int[] penaltiesTopToBottom = new int[pStack.size()];
        CustomStack<Integer> tempPen = new CustomStack<>();
        int pIdx = 0;
        while (!pStack.isEmpty()) {
            Integer val = pStack.pop();
            int amt = val != null ? val : 0;
            penaltiesTopToBottom[pIdx++] = amt;
            tempPen.push(amt);
        }
        while (!tempPen.isEmpty()) {
            pStack.push(tempPen.pop());
        }
        int[] penaltiesBottomToTop = new int[penaltiesTopToBottom.length];
        for (int i = 0; i < penaltiesTopToBottom.length; i++) {
            penaltiesBottomToTop[i] = penaltiesTopToBottom[penaltiesTopToBottom.length - 1 - i];
        }

        return new RoundSnapshot(
                handsCopy,
                queueCopy,
                discardBottomToTop,
                penaltiesBottomToTop,
                turnManager.getCurrentPlayerIndex(),
                turnManager.isClockwise(),
                this.activeColor,
                this.drawnCardIndex,
                cloneCard(this.drawnCardRef),
                this.awaitingColorChoice,
                this.openingWildChoice,
                cloneCard(this.pendingWildCard),
                this.roundWinner,
                this.lastRoundPointsAwarded,
                this.statusMessage);
    }

    private void restoreSnapshot(RoundSnapshot snap) {
        if (snap == null) {
            return;
        }
        for (int i = 0; i < players.length; i++) {
            players[i].resetHand();
            Card[] handCards = snap.playerHands[i];
            for (int j = 0; j < handCards.length; j++) {
                players[i].addCard(cloneCard(handCards[j]));
            }
            sortHand(players[i]);
        }

        CustomQueue<Card> queue = deckManager.getDrawQueue();
        while (!queue.isEmpty()) {
            queue.dequeue();
        }
        Card[] qCards = cloneCardArray(snap.drawQueueCards);
        for (int i = 0; i < qCards.length; i++) {
            queue.enqueue(qCards[i]);
        }

        CustomStack<Card> discard = deckManager.getDiscardPile();
        while (!discard.isEmpty()) {
            discard.pop();
        }
        Card[] dCards = cloneCardArray(snap.discardPileBottomToTop);
        for (int i = 0; i < dCards.length; i++) {
            discard.push(dCards[i]);
        }

        penaltyManager.clear();
        for (int i = 0; i < snap.penaltyValuesBottomToTop.length; i++) {
            penaltyManager.addPenalty(snap.penaltyValuesBottomToTop[i]);
        }

        turnManager.restoreState(snap.turnPlayerIndex, snap.turnClockwise);
        this.activeColor = snap.activeColor;
        this.drawnCardIndex = snap.drawnCardIndex;
        this.drawnCardRef = cloneCard(snap.drawnCardRef);
        this.awaitingColorChoice = snap.awaitingColorChoice;
        this.openingWildChoice = snap.openingWildChoice;
        this.pendingWildCard = cloneCard(snap.pendingWildCard);
        this.roundWinner = snap.roundWinner;
        this.lastRoundPointsAwarded = snap.lastRoundPointsAwarded;
        this.statusMessage = snap.statusMessage;
    }

    public boolean canUndo() {
        return undoStack != null && !undoStack.isEmpty();
    }

    public boolean canRedo() {
        return redoStack != null && !redoStack.isEmpty();
    }

    public boolean undo() {
        if (!canUndo()) {
            return false;
        }
        redoStack.push(captureSnapshot());
        RoundSnapshot previous = undoStack.pop();
        restoreSnapshot(previous);
        this.statusMessage = "Undid last move.";
        return true;
    }

    public boolean redo() {
        if (!canRedo()) {
            return false;
        }
        undoStack.push(captureSnapshot());
        RoundSnapshot next = redoStack.pop();
        restoreSnapshot(next);
        this.statusMessage = "Redid move.";
        return true;
    }

    public void startRound() {
        this.undoStack = new CustomStack<>();
        this.redoStack = new CustomStack<>();
        this.drawnCardIndex = -1;
        this.drawnCardRef = null;
        this.awaitingColorChoice = false;
        this.openingWildChoice = false;
        this.pendingWildCard = null;
        this.roundWinner = null;
        this.lastRoundPointsAwarded = 0;
        penaltyManager.clear();
        deckManager.resetAndShuffleDeck(ruleManager);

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

        RoundSnapshot beforeMove = captureSnapshot();
        boolean applied = false;

        ActionType type = action.getType();
        if (type == ActionType.CHOOSE_COLOR) {
            applied = handleChooseColor(current, action.getColor());
        } else if (awaitingColorChoice) {
            this.statusMessage = "Choose a color first.";
            return false;
        } else if (type == ActionType.PLAY) {
            applied = handlePlay(current, action.getCardIndex(), action.getColor());
        } else if (type == ActionType.DRAW) {
            applied = handleDraw(current);
        } else if (type == ActionType.PLAY_DRAWN) {
            applied = handlePlayDrawn(current, action.getColor());
        } else if (type == ActionType.PASS) {
            applied = handlePass(current);
        } else if (type == ActionType.USE_MACHINE) {
            applied = handleUseMachine(current);
        }

        if (applied) {
            undoStack.push(beforeMove);
            redoStack = new CustomStack<>();
        }
        return applied;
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
        if (!ruleManager.isValidPlay(card, previousTop, activeColor, hand, pending)) {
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

        String extraNote = applyPlayedCardResolution(current, played, chosenColor, previousTop);
        if (isRoundOver()) {
            return true;
        }
        this.statusMessage = current.getName() + " played " + played + "." + extraNote;
        return true;
    }

    private String applyPlayedCardResolution(Player current, Card played, Color chosenColor, Card previousTop) {
        CardType type = played.getType();
        if (type == CardType.DISCARD_ALL) {
            Color targetColor = played.getColor();
            this.activeColor = targetColor;
            int removedCount = discardAllOfColor(current, targetColor);
            sortHand(current);
            if (checkAndFinishRoundIfEmpty(current)) {
                return "";
            }
            turnManager.advanceTurn(1);
            return " Discarded " + removedCount + " extra " + targetColor + " cards.";
        }
        if (type == CardType.SKIP_EVERYONE) {
            this.activeColor = played.getColor();
            int steps = players != null ? players.length : 1;
            turnManager.advanceTurn(steps);
            return " Skipped everyone and took another turn!";
        }
        if (type == CardType.WILD_COLOR_ROULETTE) {
            Color rouletteColor = MAIN_COLORS[random.nextInt(MAIN_COLORS.length)];
            played.setColor(rouletteColor);
            this.activeColor = rouletteColor;
            turnManager.advanceTurn(1);
            Player victim = turnManager.getCurrentPlayer();
            int drawnCount = 0;
            int maxDraws = Math.max(1, deckManager.getDeckRemaining() + deckManager.getDiscardPile().size());
            while (victim != null && drawnCount < maxDraws) {
                Card pulled = deckManager.drawCard();
                if (pulled == null) {
                    break;
                }
                victim.addCard(pulled);
                drawnCount++;
                if (pulled.getColor() == rouletteColor) {
                    break;
                }
            }
            if (victim != null) {
                sortHand(victim);
                if (checkHandLimitKnockoutIfNeeded(victim)) {
                    return "";
                }
            }
            turnManager.advanceTurn(1);
            String victimName = victim != null ? victim.getName() : "Next player";
            return " Roulette picked " + rouletteColor + "; " + victimName + " drew " + drawnCount + " cards.";
        }
        if (type == CardType.WILD_SWAP_HANDS) {
            Color resolved = normalizeMainColor(chosenColor);
            played.setColor(resolved);
            this.activeColor = resolved;
            turnManager.advanceTurn(1);
            Player target = turnManager.getCurrentPlayer();
            String swappedNote = "";
            if (target != null && target != current) {
                swapHands(current, target);
                sortHand(current);
                sortHand(target);
                swappedNote = " Swapped hands with " + target.getName() + ".";
            }
            return swappedNote;
        }
        if (played.isWild()) {
            Color resolved = normalizeMainColor(chosenColor);
            played.setColor(resolved);
            this.activeColor = resolved;
            if (type.isDraw()) {
                penaltyManager.addPenalty(type.penaltyValue() * ruleManager.getPenaltyMultiplier());
            }
            turnManager.advanceTurn(1);
            return "";
        }
        this.activeColor = ruleManager.applyCardEffect(played, chosenColor, turnManager, penaltyManager.getPenaltyStack(), previousTop);
        return "";
    }

    private int discardAllOfColor(Player player, Color targetColor) {
        if (player == null || player.getHand() == null || targetColor == null || targetColor == Color.NONE) {
            return 0;
        }
        SinglyLinkedList<Card> hand = player.getHand();
        int removed = 0;
        int i = 0;
        while (i < hand.getSize()) {
            Card c = hand.get(i);
            if (c != null && c.getColor() == targetColor) {
                Card extracted = hand.removeAt(i);
                deckManager.discardCard(extracted);
                removed++;
            } else {
                i++;
            }
        }
        return removed;
    }

    private void swapHands(Player first, Player second) {
        if (first == null || second == null) {
            return;
        }
        SinglyLinkedList<Card> handA = first.getHand();
        SinglyLinkedList<Card> handB = second.getHand();
        Card[] cardsA = extractHandToArray(handA);
        Card[] cardsB = extractHandToArray(handB);
        for (int i = 0; i < cardsB.length; i++) {
            first.addCard(cardsB[i]);
        }
        for (int i = 0; i < cardsA.length; i++) {
            second.addCard(cardsA[i]);
        }
    }

    private Card[] extractHandToArray(SinglyLinkedList<Card> hand) {
        if (hand == null || hand.isEmpty()) {
            return new Card[0];
        }
        int size = hand.getSize();
        Card[] arr = new Card[size];
        for (int i = 0; i < size; i++) {
            arr[i] = hand.removeAt(0);
        }
        return arr;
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
            if (checkHandLimitKnockoutIfNeeded(current)) {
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
        if (checkHandLimitKnockoutIfNeeded(current)) {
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
        if (!ruleManager.isValidPlay(drawn, previousTop, activeColor, hand, pending)) {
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

        String extraNote = applyPlayedCardResolution(current, played, chosenColor, previousTop);
        if (isRoundOver()) {
            return true;
        }
        this.statusMessage = current.getName() + " played drawn card " + played + "." + extraNote;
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
            if (checkHandLimitKnockoutIfNeeded(current)) {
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

    private boolean checkHandLimitKnockoutIfNeeded(Player player) {
        int limit = ruleManager.getHandLimit();
        if (limit <= 0 || player == null || isRoundOver()) {
            return false;
        }
        if (player.getHand().getSize() >= limit) {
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
                this.statusMessage = player.getName() + " hit " + limit + "+ cards (knockout)! " + survivingLeader.getName() + " wins the round for +" + this.lastRoundPointsAwarded + " points!";
                return true;
            }
            this.statusMessage = player.getName() + " hit " + limit + "+ cards and was knocked out of the round!";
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
        RuleManager activeRules = this.ruleManager;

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
                return activeRules.isValidPlay(card, top, currentActiveColor, hand, pending);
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

    public RuleManager getRuleManager() {
        return ruleManager;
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