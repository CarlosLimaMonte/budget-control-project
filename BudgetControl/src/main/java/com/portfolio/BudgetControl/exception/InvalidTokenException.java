package com.portfolio.BudgetControl.exception;

public class InvalidTokenException extends RuntimeException {
    public InvalidTokenException() {
        super("Token invalido!");
    }
}
