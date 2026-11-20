package com.example.uno.View;

import com.example.uno.Model.Card;
import com.example.uno.Model.CardType;
import com.example.uno.Model.Color;
import java.net.URL;
import javafx.fxml.FXML;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.StackPane;

public class CardController {

    public interface CardClickListener {
        void onCardClicked(int cardIndex, Card card);
    }

    private static final String PRIMARY_BASE = "/com/example/uno/cards/";
    private static final String FALLBACK_BASE = "/cards/";

    @FXML
    private StackPane cardRoot;

    @FXML
    private ImageView cardImageView;

    private Card card;
    private int cardIndex;
    private boolean playable;
    private boolean faceDown;
    private CardClickListener clickListener;

    public void setCard(Card card, int cardIndex, boolean playable, boolean faceDown, CardClickListener listener) {
        this.card = card;
        this.cardIndex = cardIndex;
        this.playable = playable;
        this.faceDown = faceDown;
        this.clickListener = listener;

        String fileName = faceDown ? "card_back.png" : resolveFileName(card);
        applyImage(fileName);
        applyVisualState();
    }

    public void showCardBack(CardClickListener listener) {
        this.card = null;
        this.cardIndex = -1;
        this.playable = true;
        this.faceDown = true;
        this.clickListener = listener;
        applyImage("card_back.png");
        applyVisualState();
    }

    private void applyImage(String fileName) {
        if (cardImageView == null || fileName == null) {
            return;
        }
        URL url = CardController.class.getResource(PRIMARY_BASE + fileName);
        if (url == null) {
            url = CardController.class.getResource(FALLBACK_BASE + fileName);
        }
        if (url == null) {
            url = ClassLoader.getSystemResource("com/example/uno/cards/" + fileName);
        }
        if (url == null) {
            url = ClassLoader.getSystemResource("cards/" + fileName);
        }
        if (url != null) {
            cardImageView.setImage(new Image(url.toExternalForm()));
        } else {
            cardImageView.setImage(null);
        }
    }

    private void applyVisualState() {
        if (cardRoot == null) {
            return;
        }
        if (faceDown) {
            cardRoot.setOpacity(1.0);
            cardRoot.setStyle("-fx-background-color: transparent; -fx-background-radius: 12; -fx-border-color: #ffffff; -fx-border-width: 2; -fx-border-radius: 12; -fx-cursor: hand;");
            return;
        }
        if (playable) {
            cardRoot.setOpacity(1.0);
            cardRoot.setStyle("-fx-background-color: transparent; -fx-background-radius: 12; -fx-border-color: #ffde59; -fx-border-width: 3; -fx-border-radius: 12; -fx-cursor: hand;");
        } else {
            cardRoot.setOpacity(0.65);
            cardRoot.setStyle("-fx-background-color: transparent; -fx-background-radius: 12; -fx-border-color: transparent; -fx-border-width: 3; -fx-border-radius: 12; -fx-cursor: default;");
        }
    }

    private String resolveFileName(Card targetCard) {
        if (targetCard == null || targetCard.getType() == null) {
            return "card_back.png";
        }
        CardType type = targetCard.getType();
        Color cardColor = targetCard.getColor();
        String colorPrefix = toColorPrefix(cardColor);

        if (type == CardType.NUMBER) {
            if (colorPrefix == null) {
                return "card_back.png";
            }
            return colorPrefix + "_" + targetCard.getValue() + ".png";
        }
        if (type == CardType.SKIP) {
            return colorPrefix != null ? colorPrefix + "_skip.png" : "card_back.png";
        }
        if (type == CardType.REVERSE) {
            return colorPrefix != null ? colorPrefix + "_reverse.png" : "card_back.png";
        }
        if (type == CardType.DRAW_TWO) {
            return colorPrefix != null ? colorPrefix + "_draw_two.png" : "card_back.png";
        }
        if (type == CardType.WILD) {
            if (colorPrefix != null) {
                return colorPrefix + "_wild.png";
            }
            return "wild.png";
        }
        if (type == CardType.WILD_DRAW_FOUR) {
            if (colorPrefix != null) {
                return colorPrefix + "_wild_draw_four.png";
            }
            return "wild_draw_four.png";
        }
        return "card_back.png";
    }

    private String toColorPrefix(Color color) {
        if (color == null || color == Color.NONE) {
            return null;
        }
        if (color == Color.RED) {
            return "red";
        }
        if (color == Color.BLUE) {
            return "blue";
        }
        if (color == Color.GREEN) {
            return "green";
        }
        if (color == Color.YELLOW) {
            return "yellow";
        }
        return null;
    }

    @FXML
    private void handleCardClick(MouseEvent event) {
        if (!playable || clickListener == null) {
            return;
        }
        clickListener.onCardClicked(cardIndex, card);
    }
}