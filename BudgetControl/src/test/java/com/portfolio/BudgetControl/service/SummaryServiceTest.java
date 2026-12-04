package com.portfolio.BudgetControl.service;

import com.portfolio.BudgetControl.entity.Expense;
import com.portfolio.BudgetControl.entity.Income;
import com.portfolio.BudgetControl.repository.ExpenseRepository;
import com.portfolio.BudgetControl.repository.IncomeRepository;
import org.hibernate.mapping.Any;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Year;
import java.time.YearMonth;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class SummaryServiceTest {
    
    @Mock
    private IncomeRepository incomeRepository;
    
    @Mock
    private ExpenseRepository expenseRepository;
    
    @InjectMocks
    private SummaryService summaryService;
    
    @Test
    void shouldReturnSummaryZero(){
        
       // Arrange
       
       when(incomeRepository.findAllByUserId(1L))
               .thenReturn(new ArrayList<Income>());
       
       when(expenseRepository.findAllByUserId(1L))
               .thenReturn(new ArrayList<Expense>());
       
       // Act
        
       var result = summaryService.getAllSummary(1L);

        // Assert
        assertEquals(BigDecimal.ZERO, result.balance(), "Balanço diferente!");
        assertEquals(BigDecimal.ZERO, result.totalExpense(), "Total de expenses diferente!");
        assertEquals(BigDecimal.ZERO, result.totalIncome(), "Total de income diferente!");
                
    }
    
    @Test
    void shouldReturnMonthlySummaryZero(){

        // Arrange

        when(incomeRepository.findAllByUser_IdAndDateTimeGreaterThanEqualAndDateTimeLessThan(eq(1L), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(new ArrayList<Income>());

        when(expenseRepository.findAllByUser_IdAndDateTimeGreaterThanEqualAndDateTimeLessThan(eq(1L), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(new ArrayList<Expense>());

        // Act

        var result = summaryService.getMonthlySummary(1L, YearMonth.of(2026, 6));

        // Assert
        assertEquals(BigDecimal.ZERO, result.balance(), "Balanço diferente!");
        assertEquals(BigDecimal.ZERO, result.totalExpense(), "Total de expenses diferente!");
        assertEquals(BigDecimal.ZERO, result.totalIncome(), "Total de income diferente!");

    }
    
    @Test
    void shouldReturnAnnualSummaryZero(){

        // Arrange

        when(incomeRepository.findAllByUser_IdAndDateTimeGreaterThanEqualAndDateTimeLessThan(eq(1L), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(new ArrayList<Income>());

        when(expenseRepository.findAllByUser_IdAndDateTimeGreaterThanEqualAndDateTimeLessThan(eq(1L), any(LocalDate.class), any(LocalDate.class)))
                .thenReturn(new ArrayList<Expense>());

        // Act

        var result = summaryService.getAnnualSummary(1L, Year.of(2026));

        // Assert
        assertEquals(BigDecimal.ZERO, result.balance(), "Balanço diferente!");
        assertEquals(BigDecimal.ZERO, result.totalExpense(), "Total de expenses diferente!");
        assertEquals(BigDecimal.ZERO, result.totalIncome(), "Total de income diferente!");
        
    }
    
    
    
}
