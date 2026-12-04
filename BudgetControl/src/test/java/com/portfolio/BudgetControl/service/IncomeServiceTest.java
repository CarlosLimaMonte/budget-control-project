package com.portfolio.BudgetControl.service;

import com.portfolio.BudgetControl.EnumClass.CategoryIncomes;
import com.portfolio.BudgetControl.entity.Income;
import com.portfolio.BudgetControl.entity.User;
import com.portfolio.BudgetControl.exception.IncomeNotFoundException;
import com.portfolio.BudgetControl.repository.IncomeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class IncomeServiceTest {


    @Mock
    private IncomeRepository incomeRepository;

    @InjectMocks
    private IncomeService incomeService;

    @Test
    void shouldCreateIncome(){

        // Arrange
        Income income = new Income();
        income.setId(1l);
        income.setName("gasto");
        income.setValue(new BigDecimal("0.01"));

        User user = new User(1l, "teste@gmail.com", "12345678");
        
        when(incomeRepository.save(any(Income.class)))
                .thenReturn(income);
        
        // act
        
        Income result = incomeService.createIncome(income, user);
        
        // Assert

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("gasto", result.getName());
        assertEquals(1l, result.getUser().getId());

    }
    
    @Test
    void shouldFindIncomeById(){

        // Arrange
        Income income = new Income();
        income.setId(1l);
        income.setName("gasto");
        income.setValue(new BigDecimal("0.01"));

        User user = new User(1l, "teste@gmail.com", "12345678");
        
        income.setUser(user);

        when(incomeRepository.findByIdAndUser_id(1L, 1L))
                .thenReturn(Optional.of(income));

        // act

        Income result = incomeService.findIncomeById(1L, 1L);

        // Assert

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("gasto", result.getName());
        assertEquals(1l, result.getUser().getId());
    }
    
    @Test
    void shouldReturnAllIncomesByUserId(){
        
        // Arrange

        var income1 = new Income(1L, "Teste1", new BigDecimal(10.00), CategoryIncomes.SALARIO, LocalDate.of(2026, 12, 25));
        var income2 = new Income(2L, "Teste2", new BigDecimal(10.00), CategoryIncomes.SALARIO, LocalDate.of(2026, 12, 25));
        User user = new User(1l, "teste@gmail.com", "12345678");
        
        income1.setUser(user);
        income2.setUser(user);
        
        List<Income> listIncomes = List.of(income1, income2);
        
        when(incomeRepository.findAllByUserId(1L))
                .thenReturn(listIncomes);
        
        // Act
        
        List<Income> resultList = incomeService.findAllIncomes(1L);

        assertNotNull(resultList);
        assertEquals(1L, resultList.get(0).getId());
        assertEquals("Teste1", resultList.get(0).getName());
        assertEquals(1l, resultList.get(0).getUser().getId());
        assertEquals(2L, resultList.get(1).getId());
        assertEquals("Teste2", resultList.get(1).getName());
        assertEquals(1l, resultList.get(0).getUser().getId());
        
        
    }
    
    @Test
    void ShouldNotAllowUserConsultOthersIncome(){
        
        // Assert
        Income income1 = new Income();
        income1.setId(1L);
        income1.setName("gasto");
        income1.setValue(new BigDecimal("0.01"));

        User user1 = new User(1L, "teste@gmail.com", "12345678");
        
        income1.setUser(user1);
        
        var income2 = new Income();
        income2.setId(2L);
        income2.setName("gasto2");
        income2.setValue(new BigDecimal("0.01"));
        
        User user2 = new User(2L, "teste1@gmail.com", "1234");
        
        income2.setUser(user2);
        
        when(incomeRepository.findByIdAndUser_id(1L, 1L))
                .thenReturn(Optional.of(income1));

        when(incomeRepository.findByIdAndUser_id(2L, 2L))
                .thenReturn(Optional.of(income2));
        
        // Act
        
        var result1 = incomeService.findIncomeById(1L, 1L);
        var result2 = incomeService.findIncomeById(2L, 2L);
        
        // Act + Assert
        
        assertThrows(IncomeNotFoundException.class, () -> incomeService.findIncomeById(2L, 1L));
        assertThrows(IncomeNotFoundException.class, () -> incomeService.findIncomeById(1L, 2L));
        assertEquals(1L, result1.getId());
        assertEquals(user1, result1.getUser());
        assertEquals(2L, result2.getId());
        assertEquals(user2, result2.getUser());
        
        
    }
    

}