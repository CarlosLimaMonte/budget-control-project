package com.portfolio.BudgetControl.repository;

import com.portfolio.BudgetControl.entity.Token;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TokenRepository extends JpaRepository<Token, String> {
    
    Optional<Token> findByPhoneNumber(String phoneNumber);
}
