package com.nextbyte.bank.model;

public class SbiBankAccount extends BankAccount {
    public SbiBankAccount() {
        setBankCode(BankCode.SBI);
        setBankName(BankCode.SBI.getDisplayName());
    }
}