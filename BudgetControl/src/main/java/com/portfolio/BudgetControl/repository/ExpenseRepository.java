package com.portfolio.BudgetControl.repository;

import com.portfolio.BudgetControl.EnumClass.CategoryExpenses;
import com.portfolio.BudgetControl.entity.Expense;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.cglib.core.Local;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

  List<Expense> findAllByUserId(Long id);
  Optional<Expense> findByIdAndUser_id(Long expenseId,
      Long userId);

  List<Expense> findAllByUser_IdAndDateTimeGreaterThanEqualAndDateTimeLessThan(Long userId, LocalDate dateTimeIsGreaterThan, LocalDate dateTimeIsLessThan);

  @Query("""
    select e.category as category, sum(e.value) as spentAmount
    from Expense e
    where e.user.id = :userId
      and e.dateTime >= :start
      and e.dateTime < :end
    group by e.category
    """)
  List<CategorySpending> sumByCategoryForPeriod(
          @Param("userId") Long userId,
          @Param("start") LocalDate start,
          @Param("end") LocalDate end
  );
  
}

