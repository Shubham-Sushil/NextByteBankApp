package com.nextbyte.bank.service;

import com.nextbyte.bank.exception.InvalidAgeException;
import com.nextbyte.bank.model.BankAccount;

public interface BankService {
    void processAccount(BankAccount account) throws InvalidAgeException;
}