package com.portfolio.BudgetControl.repository;

import com.portfolio.BudgetControl.entity.Limit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface LimitRepository extends JpaRepository<Limit, Long> {
    
    List<Limit> findAllByUserId(Long id);
    
    List<Limit> findAllByUser_IdAndYearAndMonth(Long userId, int year, int month);
    
    Optional<Limit> findByIdAndUser_id(Long id, Long userId);
    
}
