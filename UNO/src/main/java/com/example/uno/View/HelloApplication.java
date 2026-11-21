package com.example.uno.View;

import com.example.uno.Controller.Game;
import com.example.uno.Controller.Leaderboard;
import com.example.uno.Controller.Round;
import com.example.uno.View.UnoBoardController;
import com.example.uno.View.UnoMenuController;
import com.example.uno.View.UnoSummaryController;
import java.io.IOException;
import java.net.URL;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class HelloApplication extends Application {

    private static final String MENU_FXML = "/com/example/uno/uno-menu.fxml";
    private static final String BOARD_FXML = "/com/example/uno/uno-board.fxml";
    private static final String SUMMARY_FXML = "/com/example/uno/uno-summary.fxml";

    private Stage primaryStage;
    private Scene scene;
    private Leaderboard leaderboard;
    private Game activeGame;

    private Parent menuRoot;
    private Parent boardRoot;
    private Parent summaryRoot;

    private UnoMenuController menuController;
    private UnoBoardController boardController;
    private UnoSummaryController summaryController;

    @Override
    public void start(Stage stage) throws IOException {
        this.primaryStage = stage;
        this.leaderboard = new Leaderboard();

        loadMenuView();
        loadBoardView();
        loadSummaryView();

        this.scene = new Scene(menuRoot, 1040, 740);
        this.primaryStage.setTitle("UNO - Data Structures Project");
        this.primaryStage.setScene(this.scene);
        this.primaryStage.show();
    }

    private void loadMenuView() throws IOException {
        URL url = HelloApplication.class.getResource(MENU_FXML);
        FXMLLoader loader = new FXMLLoader(url);
        this.menuRoot = loader.load();
        this.menuController = loader.getController();
        this.menuController.configure(leaderboard, new UnoMenuController.GameStartListener() {
            @Override
            public void onStartGame(Game game) {
                showBoardView(game);
            }
        });
    }

    private void loadBoardView() throws IOException {
        URL url = HelloApplication.class.getResource(BOARD_FXML);
        FXMLLoader loader = new FXMLLoader(url);
        this.boardRoot = loader.load();
        this.boardController = loader.getController();
        this.boardController.configure(new UnoBoardController.RoundFinishedListener() {
            @Override
            public void onRoundFinished(Game game, Round finishedRound) {
                showSummaryView(game, finishedRound);
            }
        });
    }

    private void loadSummaryView() throws IOException {
        URL url = HelloApplication.class.getResource(SUMMARY_FXML);
        FXMLLoader loader = new FXMLLoader(url);
        this.summaryRoot = loader.load();
        this.summaryController = loader.getController();
        this.summaryController.configure(
                new UnoSummaryController.NextRoundListener() {
                    @Override
                    public void onNextRound() {
                        if (activeGame != null && !activeGame.isGameOver()) {
                            activeGame.startNextRound();
                            showBoardView(activeGame);
                        }
                    }
                },
                new UnoSummaryController.ReturnToMenuListener() {
                    @Override
                    public void onReturnToMenu() {
                        boardController.stopTimers();
                        activeGame = null;
                        menuController.refreshView();
                        showMenuView();
                    }
                }
        );
    }

    public void showMenuView() {
        menuController.refreshView();
        scene.setRoot(menuRoot);
    }

    public void showBoardView(Game game) {
        this.activeGame = game;
        boardController.setGame(game);
        scene.setRoot(boardRoot);
    }

    public void showSummaryView(Game game, Round finishedRound) {
        summaryController.setSummary(game, finishedRound);
        scene.setRoot(summaryRoot);
    }
}