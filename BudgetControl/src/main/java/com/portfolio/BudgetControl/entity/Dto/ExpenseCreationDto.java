package com.portfolio.BudgetControl.entity.Dto;

import com.portfolio.BudgetControl.EnumClass.CategoryExpenses;
import com.portfolio.BudgetControl.entity.Expense;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record ExpenseCreationDto(
    @NotBlank(message = "Nome não pode estar em branco.")
    @Size(min = 3, max = 100, message = "O nome deve ter entre 3 e 100 caracteres.")
    String name,
    @DecimalMax(value = "999999.99", inclusive = true, message = "O valor não pode ultrapassar 999999,99.")
    @DecimalMin(value = "0.01", inclusive = true, message = "O Valor precisa ser maior que zero.")
    @Digits(integer = 6,fraction = 2)
    BigDecimal value,
    @NotNull(message = "A categoria precisa ser preenchida.")
    CategoryExpenses categoryExpenses,
    @NotNull(message = "A data precisa ser preenchida.")
    LocalDate dateTime
) {

  public Expense toEntity(){
    return new Expense(
        null,
        name,
        value,
        categoryExpenses,
        dateTime
    );
  }

}
