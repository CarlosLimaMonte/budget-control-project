package com.portfolio.BudgetControl.entity.Dto;

import com.portfolio.BudgetControl.EnumClass.CategoryExpenses;
import com.portfolio.BudgetControl.entity.Limit;
import com.portfolio.BudgetControl.entity.User;

import java.math.BigDecimal;

public record LimitCreationDto(
        CategoryExpenses category,
        int year,
        int month,
        BigDecimal limitAmount
        
) {
    
    public Limit toEntity(){
        return new Limit(
          null,
          category,
          year,
          month,
          limitAmount      
        );
    }
    
}
