package com.nextbyte.bank.model;

public class HdfcBankAccount extends BankAccount {
    public HdfcBankAccount() {
        setBankCode(BankCode.HDFC);
        setBankName(BankCode.HDFC.getDisplayName());
    }
}