package com.portfolio.BudgetControl.entity;

import com.portfolio.BudgetControl.EnumClass.CategoryExpenses;
import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "monthly_limits",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "category", "budget_year", "budget_month"}))
public class Limit {
    
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
    
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
    
    private CategoryExpenses category;
    
    @Column(name = "budget_year")
    private int year;
    
    @Column(name = "budget_month")
    private int month;
    
    private BigDecimal limitAmount;

    public Limit(Long id, CategoryExpenses category, int year, int month, BigDecimal limitAmount) {
        this.id = id;
        this.category = category;
        this.year = year;
        this.month = month;
        this.limitAmount = limitAmount;
    }
    
    public Limit(){}

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public CategoryExpenses getCategory() {
        return category;
    }

    public void setCategory(CategoryExpenses category) {
        this.category = category;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public int getMonth() {
        return month;
    }

    public void setMonth(int month) {
        this.month = month;
    }

    public BigDecimal getLimitAmount() {
        return limitAmount;
    }

    public void setLimitAmount(BigDecimal limitAmount) {
        this.limitAmount = limitAmount;
    }
}
