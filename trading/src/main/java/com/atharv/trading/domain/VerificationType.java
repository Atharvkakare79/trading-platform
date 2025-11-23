package com.atharv.trading.domain;

public enum VerificationType {
    MOBILE,
    EMAIL;

    public static VerificationType fromString(String value) {
        if (value == null) return null;
        switch (value.trim().toUpperCase()) {
            case "MOBILE": return MOBILE;
            case "EMAIL": return EMAIL;
            default: return null;
        }
    }
}

