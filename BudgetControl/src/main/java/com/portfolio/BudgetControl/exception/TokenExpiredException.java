package com.portfolio.BudgetControl.exception;

public class TokenExpiredException extends RuntimeException {
    public TokenExpiredException() {
        super("Token expirado gere novamente!");
    }
}
