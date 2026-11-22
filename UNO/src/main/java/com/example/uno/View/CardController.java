package com.example.uno.View;

import com.example.uno.Model.Card;
import com.example.uno.Model.CardType;
import com.example.uno.Model.Color;
import com.example.uno.Model.GameVariant;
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
    private GameVariant variant;
    private CardClickListener clickListener;

    public CardController() {
        this.variant = GameVariant.CLASSIC;
    }

    public void setCard(Card card, int cardIndex, boolean playable, boolean faceDown, CardClickListener listener) {
        setCard(card, cardIndex, playable, faceDown, listener, GameVariant.CLASSIC);
    }

    public void setCard(
            Card card,
            int cardIndex,
            boolean playable,
            boolean faceDown,
            CardClickListener listener,
            GameVariant variant) {
        this.card = card;
        this.cardIndex = cardIndex;
        this.playable = playable;
        this.faceDown = faceDown;
        this.clickListener = listener;
        this.variant = variant != null ? variant : GameVariant.CLASSIC;

        if (faceDown) {
            applyImageWithFallback("card_back.png", null, this.variant);
        } else {
            String primaryFile = resolveFileName(card);
            String fallbackFile = resolveUncoloredWildFallback(card);
            applyImageWithFallback(primaryFile, fallbackFile, this.variant);
        }
        applyVisualState();
    }

    public void showCardBack(CardClickListener listener) {
        showCardBack(listener, GameVariant.CLASSIC);
    }

    public void showCardBack(CardClickListener listener, GameVariant variant) {
        this.card = null;
        this.cardIndex = -1;
        this.playable = true;
        this.faceDown = true;
        this.clickListener = listener;
        this.variant = variant != null ? variant : GameVariant.CLASSIC;
        applyImageWithFallback("card_back.png", null, this.variant);
        applyVisualState();
    }

    private void applyImageWithFallback(String primaryFile, String fallbackFile, GameVariant targetVariant) {
        if (cardImageView == null) {
            return;
        }
        URL url = findResourceUrl(primaryFile, targetVariant);
        if (url == null && fallbackFile != null) {
            url = findResourceUrl(fallbackFile, targetVariant);
        }
        if (url == null && !"card_back.png".equals(primaryFile)) {
            url = findResourceUrl("card_back.png", GameVariant.CLASSIC);
        }
        if (url != null) {
            cardImageView.setImage(new Image(url.toExternalForm()));
        } else {
            System.err.println("Missing card image for variant=" + targetVariant + ", file=" + primaryFile);
            cardImageView.setImage(null);
        }
    }

    private URL findResourceUrl(String fileName, GameVariant targetVariant) {
        if (fileName == null) {
            return null;
        }
        String[] folders = resolveSearchFolders(targetVariant);
        for (int i = 0; i < folders.length; i++) {
            String prefix = folders[i];
            URL url = CardController.class.getResource(PRIMARY_BASE + prefix + fileName);
            if (url != null) {
                return url;
            }
            url = CardController.class.getResource(FALLBACK_BASE + prefix + fileName);
            if (url != null) {
                return url;
            }
        }
        return null;
    }

    private String[] resolveSearchFolders(GameVariant targetVariant) {
        if (targetVariant == GameVariant.NO_MERCY) {
            return new String[] {"nomercy/", "labubu, nomercy/", "no_mercy/", ""};
        }
        if (targetVariant == GameVariant.LABOUBOU) {
            return new String[] {"laboubou/", "nomercy/", "labubu, nomercy/", ""};
        }
        return new String[] {"", "nomercy/", "labubu, nomercy/"};
    }

    private String resolveUncoloredWildFallback(Card targetCard) {
        if (targetCard == null || targetCard.getType() == null) {
            return null;
        }
        CardType type = targetCard.getType();
        if (type == CardType.WILD) {
            return "wild.png";
        }
        if (type == CardType.WILD_DRAW_FOUR) {
            return "wild_draw_four.png";
        }
        if (type == CardType.WILD_COLOR_ROULETTE) {
            return "wild_color_roulette.png";
        }
        if (type == CardType.WILD_DRAW_SIX) {
            return "wild_draw_six.png";
        }
        if (type == CardType.WILD_DRAW_TEN) {
            return "wild_draw_ten.png";
        }
        if (type == CardType.WILD_SWAP_HANDS) {
            return "wild_swap_hands.png";
        }
        return null;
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
        if (type == CardType.DISCARD_ALL) {
            return colorPrefix != null ? colorPrefix + "_discard_all.png" : "card_back.png";
        }
        if (type == CardType.SKIP_EVERYONE) {
            return colorPrefix != null ? colorPrefix + "_skip_everyone.png" : "card_back.png";
        }
        if (type == CardType.WILD) {
            return colorPrefix != null ? colorPrefix + "_wild.png" : "wild.png";
        }
        if (type == CardType.WILD_DRAW_FOUR) {
            return colorPrefix != null ? colorPrefix + "_wild_draw_four.png" : "wild_draw_four.png";
        }
        if (type == CardType.WILD_COLOR_ROULETTE) {
            return colorPrefix != null ? colorPrefix + "_wild_color_roulette.png" : "wild_color_roulette.png";
        }
        if (type == CardType.WILD_DRAW_SIX) {
            return colorPrefix != null ? colorPrefix + "_wild_draw_six.png" : "wild_draw_six.png";
        }
        if (type == CardType.WILD_DRAW_TEN) {
            return colorPrefix != null ? colorPrefix + "_wild_draw_ten.png" : "wild_draw_ten.png";
        }
        if (type == CardType.WILD_SWAP_HANDS) {
            return colorPrefix != null ? colorPrefix + "_wild_swap_hands.png" : "wild_swap_hands.png";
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