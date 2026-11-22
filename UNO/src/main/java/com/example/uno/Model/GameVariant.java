package com.example.uno.Model;

public enum GameVariant {
    CLASSIC,
    NO_MERCY,
    LABOUBOU;

    public static GameVariant fromString(String raw) {
        if (raw == null) {
            return CLASSIC;
        }
        String normalized = raw.trim().toUpperCase().replace('-', '_').replace(' ', '_');
        if ("NO_MERCY".equals(normalized) || "NOMERCY".equals(normalized)) {
            return NO_MERCY;
        }
        if ("LABOUBOU".equals(normalized)) {
            return LABOUBOU;
        }
        return CLASSIC;
    }
}