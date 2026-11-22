package com.example.uno.Controller;

import com.example.uno.Model.Card;
import com.example.uno.Model.Color;
import com.example.uno.Model.DataStructures.Node;
import com.example.uno.Model.DataStructures.SinglyLinkedList;
import com.example.uno.Model.PlayerAction;
import com.example.uno.Model.RoundState;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

public class GeminiBotClient {

    private static final String PRIMARY_MODEL = "gemini-3.5-flash-lite";
    private static final String SECONDARY_MODEL = "gemini-2.5-flash";
    private static final String ENDPOINT_PREFIX = "https://generativelanguage.googleapis.com/v1beta/models/";
    private static final String ENDPOINT_SUFFIX = ":generateContent?key=";

    private final HttpClient httpClient;
    private String apiKey;
    private String lastStatus;

    public GeminiBotClient() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(4))
                .build();
        String envKey = System.getenv("GEMINI_API_KEY");
        this.apiKey = envKey != null ? envKey.trim() : "";
        this.lastStatus = "NOT_CALLED";
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey != null ? apiKey.trim() : "";
    }

    public String getApiKey() {
        return apiKey;
    }

    public String getLastStatus() {
        return lastStatus;
    }

    public boolean isConfigured() {
        return apiKey != null && !apiKey.isEmpty();
    }

    public PlayerAction decideAction(String botName, SinglyLinkedList<Card> hand, RoundState state) {
        if (!isConfigured() || state == null || hand == null) {
            this.lastStatus = "NOT_CONFIGURED";
            return null;
        }
        try {
            String prompt = buildPrompt(botName, hand, state);
            String requestBody = buildJsonRequest(prompt);

            HttpResponse<String> response = sendGenerateRequest(PRIMARY_MODEL, requestBody);
            String usedModel = PRIMARY_MODEL;
            if (response.statusCode() == 404) {
                response = sendGenerateRequest(SECONDARY_MODEL, requestBody);
                usedModel = SECONDARY_MODEL;
            }

            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                this.lastStatus = "HTTP_" + response.statusCode() + "_" + usedModel;
                return null;
            }
            String candidateText = extractFirstText(response.body());
            PlayerAction parsed = parseActionFromText(candidateText, hand, state);
            if (parsed != null) {
                this.lastStatus = "GEMINI_OK (" + usedModel + ": " + candidateText.split("\\R")[0].trim() + ")";
                return parsed;
            }
            this.lastStatus = "INVALID_REPLY (" + candidateText + ")";
            return null;
        } catch (Exception ex) {
            this.lastStatus = "ERROR (" + ex.getClass().getSimpleName() + ")";
            return null;
        }
    }

    private HttpResponse<String> sendGenerateRequest(String model, String requestBody) throws Exception {
        String url = ENDPOINT_PREFIX + model + ENDPOINT_SUFFIX + apiKey;
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(6))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();
        return httpClient.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private String buildPrompt(String botName, SinglyLinkedList<Card> hand, RoundState state) {
        StringBuilder sb = new StringBuilder();
        sb.append("You are playing UNO as bot ").append(botName).append(".\n");
        sb.append("Top card: ").append(state.getTopCard() != null ? state.getTopCard().toString() : "NONE").append("\n");
        sb.append("Active color: ").append(state.getActiveColor()).append("\n");
        sb.append("Pending penalty: ").append(state.getPendingPenalty()).append("\n");
        sb.append("Drawn card index: ").append(state.getDrawnCardIndex()).append("\n");
        sb.append("Awaiting color choice: ").append(state.isAwaitingColorChoice()).append("\n");
        sb.append("Hand cards:\n");

        Node<Card> curr = hand.getHead();
        int idx = 0;
        while (curr != null) {
            Card c = curr.getData();
            boolean playable = state.isPlayable(c);
            sb.append("  [").append(idx).append("] ").append(c).append(" (playable=").append(playable).append(")\n");
            curr = curr.getNext();
            idx++;
        }

        sb.append("Reply with ONLY ONE command from this list:\n");
        sb.append("PLAY <index> [RED|BLUE|GREEN|YELLOW]\n");
        sb.append("PLAY_DRAWN [RED|BLUE|GREEN|YELLOW]\n");
        sb.append("DRAW\n");
        sb.append("PASS\n");
        sb.append("USE_MACHINE\n");
        sb.append("CHOOSE_COLOR <RED|BLUE|GREEN|YELLOW>\n");
        return sb.toString();
    }

    private String buildJsonRequest(String promptText) {
        return "{\"contents\":[{\"parts\":[{\"text\":\"" + escapeJson(promptText) + "\"}]}]}";
    }

    private String escapeJson(String raw) {
        if (raw == null) {
            return "";
        }
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < raw.length(); i++) {
            char ch = raw.charAt(i);
            if (ch == '\\') {
                out.append("\\\\");
            } else if (ch == '"') {
                out.append("\\\"");
            } else if (ch == '\n') {
                out.append("\\n");
            } else if (ch == '\r') {
                out.append("\\r");
            } else if (ch == '\t') {
                out.append("\\t");
            } else {
                out.append(ch);
            }
        }
        return out.toString();
    }

    private String extractFirstText(String json) {
        if (json == null) {
            return "";
        }
        String marker = "\"text\":";
        int idx = json.indexOf(marker);
        if (idx < 0) {
            return "";
        }
        int startQuote = json.indexOf('"', idx + marker.length());
        if (startQuote < 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        boolean escaped = false;
        for (int i = startQuote + 1; i < json.length(); i++) {
            char ch = json.charAt(i);
            if (escaped) {
                if (ch == 'n') {
                    sb.append('\n');
                } else if (ch == 'r') {
                    sb.append('\r');
                } else if (ch == 't') {
                    sb.append('\t');
                } else {
                    sb.append(ch);
                }
                escaped = false;
            } else if (ch == '\\') {
                escaped = true;
            } else if (ch == '"') {
                break;
            } else {
                sb.append(ch);
            }
        }
        return sb.toString().trim();
    }

    private PlayerAction parseActionFromText(String rawText, SinglyLinkedList<Card> hand, RoundState state) {
        if (rawText == null || rawText.isEmpty()) {
            return null;
        }
        String line = rawText.split("\\R")[0].trim().toUpperCase();
        String[] parts = line.split("\\s+");
        if (parts.length == 0) {
            return null;
        }

        String cmd = parts[0];
        if ("DRAW".equals(cmd)) {
            return PlayerAction.draw();
        }
        if ("PASS".equals(cmd)) {
            return PlayerAction.pass();
        }
        if ("USE_MACHINE".equals(cmd)) {
            return PlayerAction.useMachine();
        }
        if ("CHOOSE_COLOR".equals(cmd) && parts.length >= 2) {
            Color c = parseColor(parts[1]);
            if (c != Color.NONE) {
                return PlayerAction.chooseColor(c);
            }
            return null;
        }
        if ("PLAY_DRAWN".equals(cmd)) {
            Color c = parts.length >= 2 ? parseColor(parts[1]) : Color.NONE;
            return PlayerAction.playDrawn(c);
        }
        if ("PLAY".equals(cmd) && parts.length >= 2) {
            int idx;
            try {
                idx = Integer.parseInt(parts[1]);
            } catch (NumberFormatException ex) {
                return null;
            }
            if (idx < 0 || idx >= hand.getSize()) {
                return null;
            }
            Card target = hand.get(idx);
            if (target == null || !state.isPlayable(target)) {
                return null;
            }
            Color c = parts.length >= 3 ? parseColor(parts[2]) : Color.NONE;
            return PlayerAction.play(idx, c);
        }
        return null;
    }

    private Color parseColor(String token) {
        if (token == null) {
            return Color.NONE;
        }
        if ("RED".equals(token)) {
            return Color.RED;
        }
        if ("BLUE".equals(token)) {
            return Color.BLUE;
        }
        if ("GREEN".equals(token)) {
            return Color.GREEN;
        }
        if ("YELLOW".equals(token)) {
            return Color.YELLOW;
        }
        return Color.NONE;
    }
}