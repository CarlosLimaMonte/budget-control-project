package com.portfolio.BudgetControl.service;


import com.portfolio.BudgetControl.EnumClass.CategoryExpenses;
import com.portfolio.BudgetControl.entity.Expense;
import com.portfolio.BudgetControl.entity.User;
import com.portfolio.BudgetControl.exception.ExpenseNotFoundException;
import com.portfolio.BudgetControl.repository.ExpenseRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
public class ExpenseServiceTest {
    
    @Mock
    private ExpenseRepository expenseRepository;
    
    @InjectMocks
    private ExpenseService expenseService;
    
    @Captor
    private ArgumentCaptor<Expense> expenseArgumentCaptor;
    
    @Test
    @DisplayName("Deve criar uma expense")
    void shouldCreateExpense(){
        
        // Arrange

        Expense expense = new Expense(1L, "Gasto1", BigDecimal.valueOf(10.00), CategoryExpenses.COMPRAS, LocalDate.of(2026, 10, 11));
        User user = new User(1L, "teste@gmail.com", "1234");
                
        when(expenseRepository.save(any(Expense.class))).thenReturn(expense);
        
        // Act
        
        Expense testExpense = expenseService.createExpense(expense, user);
        
        
        // Assert
        
        
        assertNotNull(testExpense, "Teste nulo");
        assertEquals(1L, testExpense.getId(), "Id");
        assertEquals("Gasto1", testExpense.getName(), "Name");
        assertEquals(BigDecimal.valueOf(10.00) ,testExpense.getValue(), "Value");
        assertEquals(CategoryExpenses.COMPRAS, testExpense.getCategory(), "Category");
        assertEquals(LocalDate.of(2026, 10,11), testExpense.getDateTime(), "Date");
        assertEquals(user, testExpense.getUser(), "User");
        
        
    }
    
    @Test
    @DisplayName("Deve retornar uma expense pelo Id")
    void shouldFindExpenseById(){
        
        // Arrange

        Expense expense = new Expense(37L, "Gasto1", BigDecimal.valueOf(10.00), CategoryExpenses.COMPRAS, LocalDate.of(2026, 10, 11));
        User user = new User(8L, "teste@gmail.com", "1234");
        expense.setUser(user);
        
        when(expenseRepository.findByIdAndUser_id(37L, 8L))
                .thenReturn(Optional.of(expense));
        
        // Act
        
        var testExpense = expenseService.findExpenseById(37L, 8L);
        
        // Assert

        assertNotNull(testExpense, "Teste nulo");
        assertEquals(37L, testExpense.getId(), "Id");
        assertEquals("Gasto1", testExpense.getName(), "Name");
        assertEquals(BigDecimal.valueOf(10.00) ,testExpense.getValue(), "Value");
        assertEquals(CategoryExpenses.COMPRAS, testExpense.getCategory(), "Category");
        assertEquals(LocalDate.of(2026, 10,11), testExpense.getDateTime(), "Date");
        assertEquals(user, testExpense.getUser(), "User");
        
    }
    
    @Test
    @DisplayName("Deve lançar erro ExpenseNotFoundException")
    void shouldThrowExceptionWhenExpenseDoesNotExist(){
        
        // Arrange
        
        when(expenseRepository.findByIdAndUser_id(99L, 99L))
                .thenReturn(Optional.empty());
        
        // Act + Assert
        
        assertThrows(ExpenseNotFoundException.class, () -> {expenseService.findExpenseById(99L, 99L);});
        
        
    }
    
    @Test
    @DisplayName("Não deve permitir um usuário acessar expense de outro usuário")
    void shouldNotAllowUserToAccessAnotherUsersExpense(){
        
        //Arrange

        Expense expense1 = new Expense(1L, "Gasto1", BigDecimal.valueOf(10.00), CategoryExpenses.COMPRAS, LocalDate.of(2026, 10, 11));
        User user1 = new User(1L, "teste@gmail.com", "1234");
        expense1.setUser(user1);

        Expense expense2 = new Expense(2L, "Gasto2", BigDecimal.valueOf(20.00), CategoryExpenses.MERCADO, LocalDate.of(2026, 10, 10));
        User user2 = new User(2L, "teste2@gmail.com", "1234");
        expense2.setUser(user2);
        
        when(expenseRepository.findByIdAndUser_id(1L, 1L))
                .thenReturn(Optional.of(expense1));
        
        when(expenseRepository.findByIdAndUser_id(2L, 2L))
                .thenReturn(Optional.of(expense2));
        
        // Act
        
        var result1 = expenseService.findExpenseById(1L, 1L);
        var result2 = expenseService.findExpenseById(2L, 2L);
        
        
        // Assert
        
        assertThrows(ExpenseNotFoundException.class, () -> {
            expenseService.findExpenseById(1L, 2L);
        });
        
        verify(expenseRepository).findByIdAndUser_id(1L, 2L);
        
        assertThrows(ExpenseNotFoundException.class, () -> {
            expenseService.findExpenseById(2L, 1L);
        });
        
        verify(expenseRepository).findByIdAndUser_id(2L, 1L);
        
        assertEquals(1L, result1.getId(), "Id 1");
        assertEquals(2L, result2.getId(), "Id 2");
        assertEquals(1L, result1.getUser().getId(), "User Id 1");
        assertEquals(2L, result2.getUser().getId(), "User Id 2");
        assertEquals("Gasto1", result1.getName(), "Name 1");
        assertEquals("Gasto2", result2.getName(), "Name 2");
        
    }
    
    @Test
    @DisplayName("Verifica se o usuário retornado é o mesmo definido")
    void shouldSaveExpenseWithGivenUser(){
        
        // Arrange

        Expense expense = new Expense(1L, "Gasto1", BigDecimal.valueOf(10.00), CategoryExpenses.COMPRAS, LocalDate.of(2026, 10, 11));
        User user = new User(1L, "teste@gmail.com", "1234");        
        
        // Act
        
        expenseService.createExpense(expense, user);

        // Assert
        
        verify(expenseRepository).save(expenseArgumentCaptor.capture());
                
        assertSame(user, expenseArgumentCaptor.getValue().getUser());
        
        
    }
    
    @Test
    @DisplayName("Atualiza uma expense mantendo o ID e o User")
    void ShouldReturnTheSameIdAndUserAfterUpdate(){
        
        // Arrange

        Expense expenseFromDb = new Expense(33L, "Gasto1", BigDecimal.valueOf(10.00), CategoryExpenses.COMPRAS, LocalDate.of(2026, 10, 11));
        User user = new User(44L, "teste@gmail.com", "1234");
        expenseFromDb.setUser(user);
        Expense updateExpense = new Expense(11L, "Gasto2", BigDecimal.valueOf(20.00), CategoryExpenses.MERCADO, LocalDate.of(2026, 10, 20));
        
        when(expenseRepository.findByIdAndUser_id(33L, 44L))
                .thenReturn(Optional.of(expenseFromDb));
        
        when(expenseRepository.save(expenseFromDb))
                .thenReturn(expenseFromDb);

        // Act

        var result = expenseService.updateExpense(33L, updateExpense, 44L);
        
        // Assert
        
        assertNotNull(result, "Teste não nulo");
        assertEquals(33L, result.getId(), "Expense Id");
        assertEquals(44L, result.getUser().getId(), "User ID");
        assertEquals("Gasto2", result.getName(), "Expense name");
        assertEquals(BigDecimal.valueOf(20.00), result.getValue(), "Expense Value");
        assertEquals(CategoryExpenses.MERCADO, result.getCategory(), "Expense Category");
        assertEquals(LocalDate.of(2026, 10, 20), result.getDateTime(), "Expense Date");
    
    }
    
    @Test
    @DisplayName("Não deve salvar a atualização de expense de outro usuário")
    void ShouldNotAllowUpdateFromOthersUsers(){

        // Arrange
        
        Expense expense = new Expense(33L, "Gasto1", BigDecimal.valueOf(10.00), CategoryExpenses.COMPRAS, LocalDate.of(2026, 10, 11));
        User user = new User(44L, "teste@gmail.com", "1234");
        expense.setUser(user);
        
        when(expenseRepository.findByIdAndUser_id(33L, 50L))
                .thenReturn(Optional.empty());
        
        // Act + Assert
        
        assertThrows(ExpenseNotFoundException.class, () -> {
            expenseService.updateExpense(33L, expense, 50L);
        });
                
        verify(expenseRepository, never()).save(any(Expense.class));
                
    }
    
    @Test
    @DisplayName("Excluir uma expense do próprio usuário")
    void ShouldExcludeAndReturnTheExpenseThatWasExclude(){
        
        // Arrange
        
        Expense expenseFromDb = new Expense(33L, "Gasto1", BigDecimal.valueOf(10.00), CategoryExpenses.COMPRAS, LocalDate.of(2026, 10, 11));
        User user = new User(44L, "teste@gmail.com", "1234");
        expenseFromDb.setUser(user);
        
        when(expenseRepository.findByIdAndUser_id(33L, 44L))
                .thenReturn(Optional.of(expenseFromDb));
        
        // Act
        
        var result = expenseService.deleteExpense(33L, 44L);
        
        // Assert
        
        assertEquals(33L, result.getId(), "Expense Id");
        assertEquals(44L, result.getUser().getId(), "User Id");
        verify(expenseRepository).deleteById(33L);
        
    }
    
    @Test
    @DisplayName("Não deve excluir expense de outro usuário")
    void ShouldNotExcludeExpenseFromOtherUser(){
        
        // Arrange

        Expense expense = new Expense(33L, "Gasto1", BigDecimal.valueOf(10.00), CategoryExpenses.COMPRAS, LocalDate.of(2026, 10, 11));
        User user = new User(44L, "teste@gmail.com", "1234");
        expense.setUser(user);
        
        when(expenseRepository.findByIdAndUser_id(33L, 50L))
                .thenReturn(Optional.empty());
        
        // Act + Assert
        
        assertThrows(ExpenseNotFoundException.class, () -> expenseService.deleteExpense(33L, 50L)); 
        verify(expenseRepository, never()).deleteById(anyLong());
        
    }

    @Test
    @DisplayName("Deve retornar todas as expense de um usuário")
    void ShouldReturnALlExpenseByUser() {
        
        // Arrange
        
        User user = new User(44L, "teste@gmail.com", "1234");
        Expense expense1 = new Expense(33L, "Gasto1", BigDecimal.valueOf(10.00), CategoryExpenses.COMPRAS, LocalDate.of(2026, 10, 11));
        Expense expense2 = new Expense(11L, "Gasto2", BigDecimal.valueOf(20.00), CategoryExpenses.MERCADO, LocalDate.of(2026, 10, 20));
        expense1.setUser(user);
        expense2.setUser(user);
        
        List<Expense> expenseList = List.of(expense1, expense2);
        
        when(expenseRepository.findAllByUserId(44L))
                .thenReturn(expenseList);
        
        // Act
        
        var result = expenseService.findAllExpenses(44L);
        
        // Assert

        assertNotNull(result, "Teste não nulo");
        assertEquals(expenseList, result);
        assertEquals(33L, result.get(0).getId(), "Expense Id index 0");
        assertEquals(11L, result.get(1).getId(), "Expense Id index 1");
        assertEquals(44L, result.get(0).getUser().getId(), "User ID index 0");
        assertEquals(44L, result.get(1).getUser().getId(), "User ID index 1");
        assertEquals("Gasto1", result.get(0).getName(), "Expense name index 0");
        assertEquals("Gasto2", result.get(1).getName(), "Expense name index 1");
        assertEquals(BigDecimal.valueOf(10.00), result.get(0).getValue(), "Expense Value index 0");
        assertEquals(BigDecimal.valueOf(20.00), result.get(1).getValue(), "Expense Value index 1");
        assertEquals(CategoryExpenses.COMPRAS, result.get(0).getCategory(), "Expense Category index 0");
        assertEquals(CategoryExpenses.MERCADO, result.get(1).getCategory(), "Expense Category index 1");
        assertEquals(LocalDate.of(2026, 10, 11), result.get(0).getDateTime(), "Expense Date index 0");
        assertEquals(LocalDate.of(2026, 10, 20), result.get(1).getDateTime(), "Expense Date index 1");
        
        
        
    }
}
    
    
