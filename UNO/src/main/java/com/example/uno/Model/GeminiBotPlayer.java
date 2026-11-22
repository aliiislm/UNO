package com.example.uno.Model;

import com.example.uno.Controller.GeminiBotClient;

public class GeminiBotPlayer extends BotPlayer {

    private GeminiBotClient geminiClient;
    private boolean geminiEnabled;
    private String lastDecisionInfo;

    public GeminiBotPlayer(String name, GeminiBotClient geminiClient) {
        super(name);
        this.geminiClient = geminiClient;
        this.geminiEnabled = true;
        this.lastDecisionInfo = "IDLE";
    }

    public GeminiBotPlayer(String name, GeminiBotClient geminiClient, boolean geminiEnabled) {
        super(name);
        this.geminiClient = geminiClient;
        this.geminiEnabled = geminiEnabled;
        this.lastDecisionInfo = "IDLE";
    }

    public void setGeminiClient(GeminiBotClient geminiClient) {
        this.geminiClient = geminiClient;
    }

    public GeminiBotClient getGeminiClient() {
        return geminiClient;
    }

    public void setGeminiEnabled(boolean geminiEnabled) {
        this.geminiEnabled = geminiEnabled;
    }

    public boolean isGeminiEnabled() {
        return geminiEnabled;
    }

    public String getLastDecisionInfo() {
        return lastDecisionInfo;
    }

    @Override
    public PlayerAction chooseAction(RoundState state) {
        if (state == null) {
            return PlayerAction.waiting();
        }
        if (geminiEnabled && geminiClient != null && geminiClient.isConfigured() && !state.isAwaitingColorChoice()) {
            PlayerAction aiAction = geminiClient.decideAction(getName(), getHand(), state);
            if (aiAction != null) {
                this.lastDecisionInfo = geminiClient.getLastStatus();
                return aiAction;
            }
            this.lastDecisionInfo = "FALLBACK -> " + geminiClient.getLastStatus();
        } else {
            this.lastDecisionInfo = "LOCAL";
        }
        return super.chooseAction(state);
    }
}