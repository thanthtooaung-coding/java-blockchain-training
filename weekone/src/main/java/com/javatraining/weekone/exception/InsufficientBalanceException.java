package com.javatraining.weekone.exception;

import java.math.BigDecimal;

public class InsufficientBalanceException extends RuntimeException {

    public InsufficientBalanceException(String walletNumber, BigDecimal balance, BigDecimal required) {
        super("Insufficient balance in wallet " + walletNumber + ": has " + balance + ", required " + required);
    }
}
