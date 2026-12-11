package com.portfolio.BudgetControl.exception;

public class LimitNotFoundException extends NotFoundException {
    public LimitNotFoundException() {
        super("Limite não encontrado!");
    }
}
