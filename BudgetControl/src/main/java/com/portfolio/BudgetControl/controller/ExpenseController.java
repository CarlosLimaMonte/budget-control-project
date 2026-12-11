package com.portfolio.BudgetControl.controller;


import com.portfolio.BudgetControl.converter.Converter;
import com.portfolio.BudgetControl.entity.Dto.ExpenseCreationDto;
import com.portfolio.BudgetControl.entity.Dto.ExpenseDto;
import com.portfolio.BudgetControl.entity.Dto.IncomeDto;
import com.portfolio.BudgetControl.entity.Dto.UserDto;
import com.portfolio.BudgetControl.entity.Expense;
import com.portfolio.BudgetControl.entity.User;
import com.portfolio.BudgetControl.service.ExpenseService;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/expense")
public class ExpenseController {

  private final ExpenseService expenseService;

  @Autowired
  public ExpenseController(ExpenseService expenseService) {
    this.expenseService = expenseService;
  }

  @GetMapping
  public List<ExpenseDto> getAllExpenses(@AuthenticationPrincipal User user){
    
    
    
    List<ExpenseDto> listExpenseDto = expenseService.findAllExpenses(user.getId()).stream()
            .map(ExpenseDto::fromEntity)
            .sorted(Comparator.comparing(ExpenseDto::dateTime))
            .collect(Collectors.toList());

      return listExpenseDto;
  }

  @GetMapping("/{id}")
  public ExpenseDto getExpenseById(@PathVariable("id") Long expenseId, @AuthenticationPrincipal User user){
    return ExpenseDto.fromEntity(expenseService.findExpenseById(expenseId, user.getId()));
  }

  @PostMapping
  public ExpenseDto createExpense(@RequestBody @Valid ExpenseCreationDto expenseDto
      , @AuthenticationPrincipal User user){

    return ExpenseDto.fromEntity(expenseService.createExpense(expenseDto.toEntity(), user));

  }

  @PutMapping("/{id}")
  public ExpenseDto updateExpense(@PathVariable("id") Long expenseId,
      @RequestBody ExpenseCreationDto expenseDto,
      @AuthenticationPrincipal User user){
    return ExpenseDto.fromEntity(expenseService.updateExpense(expenseId, expenseDto.toEntity(), user.getId()));
  }

  @DeleteMapping("/delete/{id}")
  public ExpenseDto deleteExpense(@PathVariable("id") Long expenseId, @AuthenticationPrincipal User user) {
    return ExpenseDto.fromEntity(expenseService.deleteExpense(expenseId, user.getId()));
  }

  @GetMapping("/test")
  public UserDto teste(@AuthenticationPrincipal User user){
    return UserDto.fromEntity(user);
  }

  @PostMapping("/security-test")
  public String securityTest(
      @AuthenticationPrincipal User user
  ) {
    System.out.println("ENTROU NO CONTROLLER");
    System.out.println("USER: " + user.getEmail());

    return "POST autenticado: " + user.getEmail();
  }

  @PostMapping("/preview-message")
  public ExpenseCreationDto previewMessage(@RequestBody String message) {
    return Converter.receiveStringConverterToExpenseCreationDto(message);
  }

  @PostMapping("/from-message")
  public ExpenseDto createFromMessage(
          @RequestBody String message,
          @AuthenticationPrincipal User user) {
    // 1. Converter a mensagem em ExpenseCreationDto.

    return ExpenseDto.fromEntity(expenseService.createExpense
            (Converter.receiveStringConverterToExpenseCreationDto(message).toEntity(), user));
  }

  @GetMapping("/period")
  public List<ExpenseDto> GetIncomeByPeriod(
          @RequestParam LocalDate start,
          @RequestParam LocalDate end,
          @AuthenticationPrincipal User user
  ) {

    return expenseService.findExpensiveByPeriod(user.getId(),
            start, end).stream().map(
            ExpenseDto::fromEntity
    ).sorted(Comparator.comparing(ExpenseDto::dateTime))
            .collect(Collectors.toList());
    
  }


}
