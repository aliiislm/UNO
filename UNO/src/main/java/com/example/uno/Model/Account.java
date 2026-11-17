package com.example.uno.Model;

public class Account {
    private String username;
    private String password;
    private String displayName;
    private int totalScore;
    private int wins;
    private int gamesPlayed;

    public Account(String username, String password, String displayName){
        this.username = username;
        this.password = password;
        this.displayName = displayName;
        this.totalScore = 0;
        this.gamesPlayed = 0;
        this.wins = 0;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public int getTotalScore() {
        return totalScore;
    }

    public void setTotalScore(int totalScore) {
        this.totalScore = totalScore;
    }

    public int getWins() {
        return wins;
    }

    public void setWins(int wins) {
        this.wins = wins;
    }

    public int getGamesPlayed() {
        return gamesPlayed;
    }

    public void setGamesPlayed(int gamesPlayed) {
        this.gamesPlayed = gamesPlayed;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }
}
