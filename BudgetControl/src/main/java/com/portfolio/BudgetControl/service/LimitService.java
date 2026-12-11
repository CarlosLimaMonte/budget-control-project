package com.portfolio.BudgetControl.service;


import com.portfolio.BudgetControl.EnumClass.CategoryExpenses;
import com.portfolio.BudgetControl.entity.Dto.LimitCreationDto;
import com.portfolio.BudgetControl.entity.Dto.LimitDto;
import com.portfolio.BudgetControl.entity.Limit;
import com.portfolio.BudgetControl.entity.User;
import com.portfolio.BudgetControl.exception.LimitNotFoundException;
import com.portfolio.BudgetControl.repository.CategorySpending;
import com.portfolio.BudgetControl.repository.ExpenseRepository;
import com.portfolio.BudgetControl.repository.LimitRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Month;
import java.time.Year;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class LimitService {
    
    private final LimitRepository limitRepository;
    private final ExpenseRepository expenseRepository;

    public LimitService(LimitRepository limitRepository, ExpenseRepository expenseRepository) {
        this.limitRepository = limitRepository;
        this.expenseRepository = expenseRepository;
    }
    
    public LimitDto createLimit(LimitCreationDto limit, User user){
        
        Limit limitCreate = limit.toEntity();
        
        limitCreate.setUser(user);
        
        return LimitDto.fromEntity(limitRepository.save(limitCreate));
    }
    
    public List<LimitDto> getAllLimitsByUserId(Long userId){
        
        return limitRepository.findAllByUserId(userId).stream().map(
                LimitDto::fromEntity
        ).toList();
        
    }
    
    public Limit findLimitById(Long id, Long userId){
        return limitRepository.findByIdAndUser_id(id, userId)
                .orElseThrow(
                        LimitNotFoundException::new
                );
    }
    
    public LimitDto updateLimit(Long id, Long userId, LimitCreationDto limitCreationDto){
        
        Limit limit = findLimitById(id, userId);
        
        limit.setLimitAmount(limitCreationDto.limitAmount());
        limit.setYear(limitCreationDto.year());
        limit.setMonth(limitCreationDto.month());
        
        return LimitDto.fromEntity(limitRepository.save(limit));
        
    }
    
    public void deleteLimit(Long id, Long userId){
        
        limitRepository.delete(findLimitById(id, userId));
        
    }
    
    public Map<CategoryExpenses, BigDecimal> getRemainingAmount(Long userId, int year, int month){
        List<Limit> limits = limitRepository.findAllByUser_IdAndYearAndMonth(userId, year, month);

        YearMonth period = YearMonth.of(year, month);
        
        Map<CategoryExpenses, BigDecimal> remainingAmount = new HashMap<>();
        
        if(limits.isEmpty()){
            return Map.of();
        }
        
        var listCategorySum = expenseRepository.sumByCategoryForPeriod(
                userId, period.atDay(1), period.plusMonths(1).atDay(1)
        ).stream().collect(Collectors.toMap(
                CategorySpending::getCategory,
                CategorySpending::getSpentAmount
        ));
        
        for(Limit limit : limits){
                        
            BigDecimal spendingAmount = limit.getLimitAmount().subtract(listCategorySum.getOrDefault(limit.getCategory(), BigDecimal.ZERO));
            remainingAmount.put(limit.getCategory(), spendingAmount);
                
            
        }
        
        return remainingAmount;
        
    }
    
    
}
