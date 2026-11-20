package com.example.uno.Controller;

import com.example.uno.Model.Account;
import com.example.uno.Model.DataStructures.DynamicArray;

public class Leaderboard {
    private final DynamicArray<Account> accounts;

    public Leaderboard() {
        this.accounts = new DynamicArray<>();
    }

    public Account register(String username, String password, String displayName) {
        if (username == null || username.isEmpty() || username.contains(" ")) {
            return null;
        }
        if (password == null || password.length() < 4) {
            return null;
        }
        if (displayName == null || displayName.trim().isEmpty()) {
            return null;
        }
        if (findByUsername(username) != null) {
            return null;
        }
        Account account = new Account(username, password, displayName.trim());
        accounts.add(account);
        return account;
    }

    public Account login(String username, String password) {
        if (username == null || password == null) {
            return null;
        }
        Account account = findByUsername(username);
        if (account != null && account.getPassword().equals(password)) {
            return account;
        }
        return null;
    }

    public Account findByUsername(String username) {
        if (username == null) {
            return null;
        }
        for (int i = 0; i < accounts.size(); i++) {
            Account current = accounts.get(i);
            if (current != null && current.getUsername().equals(username)) {
                return current;
            }
        }
        return null;
    }

    public void sortLeaderboard() {
        if (accounts.size() <= 1) {
            return;
        }
        mergeSort(0, accounts.size() - 1);
    }

    public DynamicArray<Account> getRankedAccounts() {
        sortLeaderboard();
        return accounts;
    }

    private void mergeSort(int left, int right) {
        if (left >= right) {
            return;
        }
        int mid = left + (right - left) / 2;
        mergeSort(left, mid);
        mergeSort(mid + 1, right);
        merge(left, mid, right);
    }

    private void merge(int left, int mid, int right) {
        int leftSize = mid - left + 1;
        int rightSize = right - mid;

        Account[] leftArray = new Account[leftSize];
        Account[] rightArray = new Account[rightSize];

        for (int i = 0; i < leftSize; i++) {
            leftArray[i] = accounts.get(left + i);
        }
        for (int j = 0; j < rightSize; j++) {
            rightArray[j] = accounts.get(mid + 1 + j);
        }

        int i = 0;
        int j = 0;
        int k = left;

        while (i < leftSize && j < rightSize) {
            if (comesBefore(leftArray[i], rightArray[j])) {
                accounts.set(k++, leftArray[i++]);
            } else {
                accounts.set(k++, rightArray[j++]);
            }
        }
        while (i < leftSize) {
            accounts.set(k++, leftArray[i++]);
        }
        while (j < rightSize) {
            accounts.set(k++, rightArray[j++]);
        }
    }

    private boolean comesBefore(Account a, Account b) {
        if (a.getTotalScore() != b.getTotalScore()) {
            return a.getTotalScore() > b.getTotalScore();
        }
        return a.getWins() >= b.getWins();
    }
}