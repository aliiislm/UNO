package com.example.uno.Controller;

import com.example.uno.Model.Account;
import com.example.uno.Model.BotPlayer;
import com.example.uno.Model.GameVariant;
import com.example.uno.Model.GeminiBotPlayer;
import com.example.uno.Model.HumanPlayer;
import com.example.uno.Model.Player;

public class Game {
    private static final int MIN_PLAYERS = 2;
    private static final int MAX_PLAYERS = 10;
    private Player[] players;
    private String mode;
    private int targetLimit;
    private GameVariant variant;
    private RuleManager ruleManager;
    private DeckManager deckManager;
    private PenaltyManager penaltyManager;
    private ScoreManager scoreManager;
    private DrawMachine drawMachine;
    private Round currentRound;
    private int roundsPlayed;
    private boolean gameOver;
    private Player gameWinner;
    private boolean resultsRecorded;

    public Game(Player[] players, String mode, int targetLimit) {
        this(players, mode, targetLimit, GameVariant.CLASSIC);
    }

    public Game(Player[] players, String mode, int targetLimit, GameVariant variant) {
        if (players == null || players.length < MIN_PLAYERS || players.length > MAX_PLAYERS) {
            throw new IllegalArgumentException("Total players must be between 2 and 10");
        }
        this.players = players;
        this.mode = (mode != null && mode.equalsIgnoreCase("rounds")) ? "rounds" : "score";
        this.targetLimit = targetLimit > 0 ? targetLimit : 500;
        this.variant = variant != null ? variant : GameVariant.CLASSIC;
        this.ruleManager = createRuleManager(this.variant);
        this.deckManager = new DeckManager();
        this.penaltyManager = new PenaltyManager();
        this.scoreManager = new ScoreManager();
        this.drawMachine = new DrawMachine();
        this.roundsPlayed = 0;
        this.gameOver = false;
        this.gameWinner = null;
        this.resultsRecorded = false;
    }

    private RuleManager createRuleManager(GameVariant gameVariant) {
        if (gameVariant == GameVariant.NO_MERCY) {
            return new NoMercyRuleManager();
        }
        if (gameVariant == GameVariant.LABOUBOU) {
            return new LaboubouRuleManager();
        }
        return new RuleManager();
    }

    public static Player[] buildPlayers(Account[] humanAccounts, int botCount) {
        return buildPlayers(humanAccounts, botCount, false, null);
    }

    public static Player[] buildPlayers(Account[] humanAccounts, int botCount, boolean useGemini, GeminiBotClient geminiClient) {
        int humanCount = humanAccounts != null ? humanAccounts.length : 0;
        int bots = Math.max(0, botCount);
        int total = humanCount + bots;
        if (total < MIN_PLAYERS || total > MAX_PLAYERS) {
            throw new IllegalArgumentException("Total players must be between 2 and 10");
        }
        Player[] roster = new Player[total];
        int idx = 0;
        for (int i = 0; i < humanCount; i++) {
            roster[idx++] = new HumanPlayer(humanAccounts[i]);
        }
        boolean enableAi = useGemini && geminiClient != null && geminiClient.isConfigured();
        for (int b = 1; b <= bots; b++) {
            if (enableAi) {
                roster[idx++] = new GeminiBotPlayer("GeminiBot_" + b, geminiClient, true);
            } else {
                roster[idx++] = new BotPlayer("Bot_" + b);
            }
        }
        return roster;
    }

    public void startGame() {
        this.roundsPlayed = 0;
        this.gameOver = false;
        this.gameWinner = null;
        this.resultsRecorded = false;
        startNextRound();
    }

    public Round startNextRound() {
        if (gameOver) {
            return currentRound;
        }
        Round round = new Round(players, ruleManager, deckManager, penaltyManager, scoreManager, drawMachine, variant);
        round.startRound();
        this.currentRound = round;
        return currentRound;
    }

    public boolean onRoundCompleted() {
        if (currentRound == null || !currentRound.isRoundOver()) {
            return false;
        }
        if (!resultsRecorded) {
            roundsPlayed++;
            if (scoreManager.isGameOver(players, mode, targetLimit, roundsPlayed)) {
                this.gameOver = true;
                this.gameWinner = scoreManager.determineGameWinner(players);
                scoreManager.recordGameResults(players, this.gameWinner);
                this.resultsRecorded = true;
            }
        }
        return gameOver;
    }

    public Round getCurrentRound() {
        return currentRound;
    }

    public Player[] getPlayers() {
        return players;
    }

    public String getMode() {
        return mode;
    }

    public int getTargetLimit() {
        return targetLimit;
    }

    public GameVariant getVariant() {
        return variant;
    }

    public RuleManager getRuleManager() {
        return ruleManager;
    }

    public int getRoundsPlayed() {
        return roundsPlayed;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public Player getGameWinner() {
        return gameWinner;
    }

    public ScoreManager getScoreManager() {
        return scoreManager;
    }
}