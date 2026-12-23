package com.nextbyte.bank.model;

import java.util.Locale;

public enum BankCode {
    HDFC("HDFC Bank", "hdfc"),
    SBI("State Bank of India (SBI)", "sbi");

    private final String displayName;
    private final String formParam;

    BankCode(String displayName, String formParam) {
        this.displayName = displayName;
        this.formParam = formParam;
    }

    public String getCode() {
        return name();
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getFormParam() {
        return formParam;
    }

    public static BankCode fromCode(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Bank code cannot be null or blank");
        }
        return BankCode.valueOf(value.trim().toUpperCase(Locale.ROOT));
    }

    public static BankCode fromFormParamOrDefault(String bankType) {
        if ("hdfc".equalsIgnoreCase(bankType) || "HDFC".equalsIgnoreCase(bankType)) {
            return HDFC;
        }
        return SBI;
    }
}