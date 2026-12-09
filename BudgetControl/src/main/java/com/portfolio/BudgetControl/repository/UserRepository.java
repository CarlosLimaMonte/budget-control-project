package com.portfolio.BudgetControl.repository;

import com.portfolio.BudgetControl.entity.User;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
  Optional<User> findByEmail(String email);
  Optional<User> findByWhatsappNumber(String whatsappNumber);
}
