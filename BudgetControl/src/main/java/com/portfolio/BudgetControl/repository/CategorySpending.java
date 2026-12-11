package com.portfolio.BudgetControl.repository;

import com.portfolio.BudgetControl.EnumClass.CategoryExpenses;

import java.math.BigDecimal;

public interface CategorySpending {
    CategoryExpenses getCategory();
    BigDecimal getSpentAmount();
}