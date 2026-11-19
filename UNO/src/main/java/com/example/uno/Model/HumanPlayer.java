package com.example.uno.Model;

public class HumanPlayer extends Player {

    private PlayerAction pendingAction;

    public HumanPlayer(Account account) {
        super(account, account.getDisplayName());
    }

    public void submit(PlayerAction action) {
        this.pendingAction = action;
    }

    @Override
    public PlayerAction chooseAction(RoundState state) {
        if (pendingAction == null) {
            return PlayerAction.waiting();
        }
        PlayerAction action = pendingAction;
        pendingAction = null;
        return action;
    }

    @Override
    public boolean isHuman() {
        return true;
    }
}
