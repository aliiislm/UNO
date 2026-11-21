//package com.example.uno.View;
//
//import com.example.uno.Controller.Game;
//import com.example.uno.Controller.Leaderboard;
//import com.example.uno.Model.Account;
//import com.example.uno.Model.DataStructures.DynamicArray;
//import com.example.uno.Model.Player;
//import javafx.geometry.Insets;
//import javafx.geometry.Pos;
//import javafx.scene.Parent;
//import javafx.scene.control.Button;
//import javafx.scene.control.ComboBox;
//import javafx.scene.control.Label;
//import javafx.scene.control.PasswordField;
//import javafx.scene.control.Spinner;
//import javafx.scene.control.TextArea;
//import javafx.scene.control.TextField;
//import javafx.scene.layout.BorderPane;
//import javafx.scene.layout.HBox;
//import javafx.scene.layout.VBox;
//
//public class UnoMenuView {
//
//    public interface GameStartListener {
//        void onStartGame(Game game);
//    }
//
//    private final Leaderboard leaderboard;
//    private final GameStartListener gameStartListener;
//    private final BorderPane root;
//
//    private Account currentUser;
//    private Label statusLabel;
//    private VBox authBox;
//    private VBox mainMenuBox;
//    private TextArea leaderboardArea;
//
//    private TextField regUsernameField;
//    private PasswordField regPasswordField;
//    private TextField regDisplayNameField;
//
//    private TextField loginUsernameField;
//    private PasswordField loginPasswordField;
//
//    private Spinner<Integer> extraHumansSpinner;
//    private Spinner<Integer> botsSpinner;
//    private ComboBox<String> modeComboBox;
//    private TextField limitField;
//    private TextField extraHumanUsernamesField;
//
//    public UnoMenuView(Leaderboard leaderboard, GameStartListener gameStartListener) {
//        this.leaderboard = leaderboard != null ? leaderboard : new Leaderboard();
//        this.gameStartListener = gameStartListener;
//        this.root = new BorderPane();
//        buildLayout();
//        refreshView();
//    }
//
//    public Parent getRoot() {
//        return root;
//    }
//
//    public void setCurrentUser(Account account) {
//        this.currentUser = account;
//        refreshView();
//    }
//
//    public Account getCurrentUser() {
//        return currentUser;
//    }
//
//    private void buildLayout() {
//        root.setPadding(new Insets(20));
//
//        Label titleLabel = new Label("UNO - Data Structures Edition");
//        titleLabel.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");
//
//        statusLabel = new Label("Welcome. Please register or log in.");
//        statusLabel.setStyle("-fx-font-size: 13px;");
//
//        VBox topBox = new VBox(6, titleLabel, statusLabel);
//        topBox.setAlignment(Pos.CENTER_LEFT);
//        topBox.setPadding(new Insets(0, 0, 15, 0));
//        root.setTop(topBox);
//
//        authBox = buildAuthSection();
//        mainMenuBox = buildMainMenuSection();
//    }
//
//    private VBox buildAuthSection() {
//        Label regTitle = new Label("Register New Account");
//        regTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
//
//        regUsernameField = new TextField();
//        regUsernameField.setPromptText("Username (no spaces)");
//
//        regPasswordField = new PasswordField();
//        regPasswordField.setPromptText("Password (min 4 chars)");
//
//        regDisplayNameField = new TextField();
//        regDisplayNameField.setPromptText("Display Name");
//
//        Button registerButton = new Button("Register");
//        registerButton.setOnAction(event -> handleRegister());
//
//        VBox registerCard = new VBox(8, regTitle, regUsernameField, regPasswordField, regDisplayNameField, registerButton);
//        registerCard.setPadding(new Insets(12));
//        registerCard.setStyle("-fx-border-color: #cccccc; -fx-border-radius: 6;");
//        registerCard.setPrefWidth(320);
//
//        Label loginTitle = new Label("Login");
//        loginTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
//
//        loginUsernameField = new TextField();
//        loginUsernameField.setPromptText("Username");
//
//        loginPasswordField = new PasswordField();
//        loginPasswordField.setPromptText("Password");
//
//        Button loginButton = new Button("Login");
//        loginButton.setOnAction(event -> handleLogin());
//
//        VBox loginCard = new VBox(8, loginTitle, loginUsernameField, loginPasswordField, loginButton);
//        loginCard.setPadding(new Insets(12));
//        loginCard.setStyle("-fx-border-color: #cccccc; -fx-border-radius: 6;");
//        loginCard.setPrefWidth(320);
//
//        HBox container = new HBox(20, registerCard, loginCard);
//        container.setAlignment(Pos.TOP_CENTER);
//
//        VBox wrapper = new VBox(15, container);
//        wrapper.setAlignment(Pos.CENTER);
//        return wrapper;
//    }
//
//    private VBox buildMainMenuSection() {
//        Label welcomeLabel = new Label("Main Menu");
//        welcomeLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
//
//        Button leaderboardButton = new Button("Refresh Leaderboard");
//        leaderboardButton.setOnAction(event -> handleRefreshLeaderboard());
//
//        Button logoutButton = new Button("Logout");
//        logoutButton.setOnAction(event -> handleLogout());
//
//        HBox topActions = new HBox(10, leaderboardButton, logoutButton);
//        topActions.setAlignment(Pos.CENTER_LEFT);
//
//        leaderboardArea = new TextArea();
//        leaderboardArea.setEditable(false);
//        leaderboardArea.setPrefRowCount(8);
//
//        Label gameSetupTitle = new Label("Start New Game");
//        gameSetupTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");
//
//        extraHumansSpinner = new Spinner<>(0, 8, 0);
//        extraHumansSpinner.setPrefWidth(80);
//
//        botsSpinner = new Spinner<>(0, 9, 3);
//        botsSpinner.setPrefWidth(80);
//
//        HBox countsRow = new HBox(
//                10,
//                new Label("Additional Humans:"),
//                extraHumansSpinner,
//                new Label("Bots:"),
//                botsSpinner
//        );
//        countsRow.setAlignment(Pos.CENTER_LEFT);
//
//        extraHumanUsernamesField = new TextField();
//        extraHumanUsernamesField.setPromptText("Extra human usernames comma-separated (optional)");
//
//        modeComboBox = new ComboBox<>();
//        modeComboBox.getItems().addAll("score", "rounds");
//        modeComboBox.setValue("score");
//
//        limitField = new TextField("500");
//        limitField.setPrefWidth(100);
//
//        HBox modeRow = new HBox(10, new Label("Mode:"), modeComboBox, new Label("Limit:"), limitField);
//        modeRow.setAlignment(Pos.CENTER_LEFT);
//
//        Button startGameButton = new Button("Start Game");
//        startGameButton.setOnAction(event -> handleStartGame());
//
//        VBox setupBox = new VBox(10, gameSetupTitle, countsRow, extraHumanUsernamesField, modeRow, startGameButton);
//        setupBox.setPadding(new Insets(12));
//        setupBox.setStyle("-fx-border-color: #cccccc; -fx-border-radius: 6;");
//
//        VBox menu = new VBox(12, welcomeLabel, topActions, new Label("Leaderboard:"), leaderboardArea, setupBox);
//        return menu;
//    }
//
//    private void handleRegister() {
//        String username = regUsernameField.getText().trim();
//        String password = regPasswordField.getText();
//        String displayName = regDisplayNameField.getText().trim();
//
//        Account created = leaderboard.register(username, password, displayName);
//        if (created == null) {
//            statusLabel.setText("Registration failed. Check username (no spaces, unique), password (>=4 chars), and display name.");
//            return;
//        }
//        regUsernameField.clear();
//        regPasswordField.clear();
//        regDisplayNameField.clear();
//        this.currentUser = created;
//        statusLabel.setText("Registered and logged in as " + created.getDisplayName() + ".");
//        refreshView();
//    }
//
//    private void handleLogin() {
//        String username = loginUsernameField.getText().trim();
//        String password = loginPasswordField.getText();
//
//        Account account = leaderboard.login(username, password);
//        if (account == null) {
//            statusLabel.setText("Invalid username or password.");
//            return;
//        }
//        loginUsernameField.clear();
//        loginPasswordField.clear();
//        this.currentUser = account;
//        statusLabel.setText("Logged in as " + account.getDisplayName() + ".");
//        refreshView();
//    }
//
//    private void handleLogout() {
//        this.currentUser = null;
//        statusLabel.setText("Logged out.");
//        refreshView();
//    }
//
//    private void handleRefreshLeaderboard() {
//        DynamicArray<Account> ranked = leaderboard.getRankedAccounts();
//        StringBuilder sb = new StringBuilder();
//        for (int i = 0; i < ranked.size(); i++) {
//            Account acc = ranked.get(i);
//            sb.append("#").append(i + 1)
//                    .append(" | ").append(acc.getDisplayName())
//                    .append(" (").append(acc.getUsername()).append(")")
//                    .append(" | Score: ").append(acc.getTotalScore())
//                    .append(" | Wins: ").append(acc.getWins())
//                    .append(" | Games: ").append(acc.getGamesPlayed())
//                    .append("\n");
//        }
//        leaderboardArea.setText(sb.toString());
//    }
//
//    private void handleStartGame() {
//        if (currentUser == null) {
//            statusLabel.setText("Please log in first.");
//            return;
//        }
//        int extraHumans = extraHumansSpinner.getValue();
//        int botCount = botsSpinner.getValue();
//        int totalPlayers = 1 + extraHumans + botCount;
//        if (totalPlayers < 2 || totalPlayers > 10) {
//            statusLabel.setText("Total players (1 logged-in user + extra humans + bots) must be between 2 and 10.");
//            return;
//        }
//
//        int limit;
//        try {
//            limit = Integer.parseInt(limitField.getText().trim());
//            if (limit <= 0) {
//                statusLabel.setText("Limit must be a positive integer.");
//                return;
//            }
//        } catch (NumberFormatException ex) {
//            statusLabel.setText("Limit must be a valid integer.");
//            return;
//        }
//
//        Account[] humanAccounts = new Account[1 + extraHumans];
//        humanAccounts[0] = currentUser;
//
//        String rawExtra = extraHumanUsernamesField.getText().trim();
//        String[] extraTokens = rawExtra.isEmpty() ? new String[0] : rawExtra.split(",");
//        for (int i = 0; i < extraHumans; i++) {
//            String candidateUsername = (i < extraTokens.length) ? extraTokens[i].trim() : ("player" + (i + 2));
//            if (candidateUsername.isEmpty()) {
//                candidateUsername = "player" + (i + 2);
//            }
//            Account existing = leaderboard.findByUsername(candidateUsername);
//            if (existing == null) {
//                existing = leaderboard.register(candidateUsername, "1234", candidateUsername);
//            }
//            if (existing == null) {
//                existing = new Account(candidateUsername, "1234", candidateUsername);
//            }
//            humanAccounts[i + 1] = existing;
//        }
//
//        Player[] roster = Game.buildPlayers(humanAccounts, botCount);
//        String mode = modeComboBox.getValue();
//        Game game = new Game(roster, mode, limit);
//        game.startGame();
//
//        if (gameStartListener != null) {
//            gameStartListener.onStartGame(game);
//        }
//    }
//
//    public void refreshView() {
//        if (currentUser == null) {
//            root.setCenter(authBox);
//        } else {
//            handleRefreshLeaderboard();
//            root.setCenter(mainMenuBox);
//        }
//    }
//}