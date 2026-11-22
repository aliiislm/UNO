package com.example.uno.View;

import com.example.uno.Controller.Game;
import com.example.uno.Controller.GeminiBotClient;
import com.example.uno.Controller.Leaderboard;
import com.example.uno.Model.Account;
import com.example.uno.Model.DataStructures.DynamicArray;
import com.example.uno.Model.GameVariant;
import com.example.uno.Model.Player;
import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;

public class UnoMenuController {

    public interface GameStartListener {
        void onStartGame(Game game);
    }

    @FXML
    private BorderPane menuRoot;

    @FXML
    private Label statusLabel;

    @FXML
    private HBox authBox;

    @FXML
    private HBox mainMenuBox;

    @FXML
    private TextField regUsernameField;

    @FXML
    private PasswordField regPasswordField;

    @FXML
    private TextField regDisplayNameField;

    @FXML
    private TextField loginUsernameField;

    @FXML
    private PasswordField loginPasswordField;

    @FXML
    private TextArea leaderboardArea;

    @FXML
    private Spinner<Integer> extraHumansSpinner;

    @FXML
    private Spinner<Integer> botsSpinner;

    @FXML
    private TextField extraHumanUsernamesField;

    @FXML
    private ComboBox<String> modeComboBox;

    @FXML
    private TextField limitField;

    @FXML
    private ComboBox<GameVariant> variantComboBox;

    @FXML
    private CheckBox useGeminiCheckBox;

    @FXML
    private PasswordField geminiApiKeyField;

    private Leaderboard leaderboard;
    private Account currentUser;
    private GameStartListener gameStartListener;
    private GeminiBotClient geminiBotClient;

    public UnoMenuController() {
        this.geminiBotClient = new GeminiBotClient();
    }

    @FXML
    public void initialize() {
        if (extraHumansSpinner != null) {
            extraHumansSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 8, 0));
        }
        if (botsSpinner != null) {
            botsSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 9, 3));
        }
        if (modeComboBox != null) {
            modeComboBox.getItems().addAll("score", "rounds");
            modeComboBox.setValue("score");
        }
        if (variantComboBox != null) {
            variantComboBox.getItems().addAll(GameVariant.values());
            variantComboBox.setValue(GameVariant.CLASSIC);
        }
        if (useGeminiCheckBox != null) {
            useGeminiCheckBox.setSelected(false);
        }
        if (geminiApiKeyField != null && geminiBotClient != null && geminiBotClient.isConfigured()) {
            geminiApiKeyField.setText(geminiBotClient.getApiKey());
        }
        refreshView();
    }

    public void configure(Leaderboard leaderboard, GameStartListener listener) {
        this.leaderboard = leaderboard != null ? leaderboard : new Leaderboard();
        this.gameStartListener = listener;
        refreshView();
    }

    public void setCurrentUser(Account account) {
        this.currentUser = account;
        refreshView();
    }

    public Account getCurrentUser() {
        return currentUser;
    }

    public void refreshView() {
        boolean loggedIn = (currentUser != null);
        if (authBox != null) {
            authBox.setVisible(!loggedIn);
            authBox.setManaged(!loggedIn);
        }
        if (mainMenuBox != null) {
            mainMenuBox.setVisible(loggedIn);
            mainMenuBox.setManaged(loggedIn);
        }
        if (loggedIn) {
            handleRefreshLeaderboard();
        }
    }

    @FXML
    private void handleRegister() {
        if (leaderboard == null) {
            leaderboard = new Leaderboard();
        }
        String username = regUsernameField.getText().trim();
        String password = regPasswordField.getText();
        String displayName = regDisplayNameField.getText().trim();

        Account created = leaderboard.register(username, password, displayName);
        if (created == null) {
            statusLabel.setText("Registration failed. Use a unique username without spaces, password >= 4 chars, and a display name.");
            return;
        }
        regUsernameField.clear();
        regPasswordField.clear();
        regDisplayNameField.clear();
        this.currentUser = created;
        statusLabel.setText("Registered and logged in as " + created.getDisplayName() + ".");
        refreshView();
    }

    @FXML
    private void handleLogin() {
        if (leaderboard == null) {
            leaderboard = new Leaderboard();
        }
        String username = loginUsernameField.getText().trim();
        String password = loginPasswordField.getText();

        Account account = leaderboard.login(username, password);
        if (account == null) {
            statusLabel.setText("Invalid username or password.");
            return;
        }
        loginUsernameField.clear();
        loginPasswordField.clear();
        this.currentUser = account;
        statusLabel.setText("Logged in as " + account.getDisplayName() + ".");
        refreshView();
    }

    @FXML
    private void handleLogout() {
        this.currentUser = null;
        statusLabel.setText("Logged out.");
        refreshView();
    }

    @FXML
    private void handleRefreshLeaderboard() {
        if (leaderboard == null || leaderboardArea == null) {
            return;
        }
        DynamicArray<Account> ranked = leaderboard.getRankedAccounts();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < ranked.size(); i++) {
            Account acc = ranked.get(i);
            sb.append("#").append(i + 1)
                    .append("  ").append(acc.getDisplayName())
                    .append(" (").append(acc.getUsername()).append(")")
                    .append("  |  Pts: ").append(acc.getTotalScore())
                    .append("  |  Wins: ").append(acc.getWins())
                    .append("  |  Games: ").append(acc.getGamesPlayed())
                    .append("\n");
        }
        leaderboardArea.setText(sb.toString());
    }

    @FXML
    private void handleStartGame() {
        if (currentUser == null) {
            statusLabel.setText("Please register or log in first.");
            return;
        }
        if (leaderboard == null) {
            leaderboard = new Leaderboard();
        }
        int extraHumans = extraHumansSpinner.getValue();
        int botCount = botsSpinner.getValue();
        int totalPlayers = 1 + extraHumans + botCount;
        if (totalPlayers < 2 || totalPlayers > 10) {
            statusLabel.setText("Total players must be between 2 and 10.");
            return;
        }

        int limit;
        try {
            limit = Integer.parseInt(limitField.getText().trim());
            if (limit <= 0) {
                statusLabel.setText("Limit must be greater than 0.");
                return;
            }
        } catch (NumberFormatException ex) {
            statusLabel.setText("Enter a valid numeric limit.");
            return;
        }

        Account[] humanAccounts = new Account[1 + extraHumans];
        humanAccounts[0] = currentUser;

        String rawExtra = extraHumanUsernamesField.getText().trim();
        String[] tokens = rawExtra.isEmpty() ? new String[0] : rawExtra.split(",");
        for (int i = 0; i < extraHumans; i++) {
            String candidate = (i < tokens.length) ? tokens[i].trim() : ("player" + (i + 2));
            if (candidate.isEmpty()) {
                candidate = "player" + (i + 2);
            }
            Account existing = leaderboard.findByUsername(candidate);
            if (existing == null) {
                existing = leaderboard.register(candidate, "1234", candidate);
            }
            if (existing == null) {
                existing = new Account(candidate, "1234", candidate);
            }
            humanAccounts[i + 1] = existing;
        }

        boolean wantGemini = (useGeminiCheckBox != null) && useGeminiCheckBox.isSelected();
        String enteredKey = (geminiApiKeyField != null && geminiApiKeyField.getText() != null)
                ? geminiApiKeyField.getText().trim()
                : "";
        if (!enteredKey.isEmpty()) {
            geminiBotClient.setApiKey(enteredKey);
        } else if (!wantGemini) {
            geminiBotClient.setApiKey("");
        }

        if (wantGemini && !geminiBotClient.isConfigured()) {
            statusLabel.setText("Enter a Gemini API key or set GEMINI_API_KEY to enable Gemini AI bots.");
            return;
        }

        Player[] roster = Game.buildPlayers(humanAccounts, botCount, wantGemini, geminiBotClient);
        String mode = modeComboBox.getValue();
        GameVariant selectedVariant = (variantComboBox != null && variantComboBox.getValue() != null)
                ? variantComboBox.getValue()
                : GameVariant.CLASSIC;
        Game game = new Game(roster, mode, limit, selectedVariant);
        game.startGame();

        if (gameStartListener != null) {
            gameStartListener.onStartGame(game);
        }
    }
}