package com.portfolio.BudgetControl.entity.Dto;

import com.portfolio.BudgetControl.EnumClass.CategoryExpenses;
import com.portfolio.BudgetControl.entity.Limit;
import com.portfolio.BudgetControl.entity.User;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

import java.math.BigDecimal;

public record LimitDto(
    Long id,
    CategoryExpenses category,
    int year,
    int month,
    BigDecimal limitAmount
) {
    
    public static LimitDto fromEntity(Limit limit){
        return  new LimitDto(
                limit.getId(),
                limit.getCategory(),
                limit.getYear(),
                limit.getMonth(), 
                limit.getLimitAmount()
        );
        
    }
    
    
}
