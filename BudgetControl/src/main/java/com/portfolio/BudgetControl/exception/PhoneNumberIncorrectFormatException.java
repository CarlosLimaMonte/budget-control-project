package com.portfolio.BudgetControl.exception;

public class PhoneNumberIncorrectFormatException extends RuntimeException {
    public PhoneNumberIncorrectFormatException() {
        super("Formato do número deve ser: 815512341234");
    }
}
