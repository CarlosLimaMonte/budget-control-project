package com.portfolio.BudgetControl.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "token")
public class Token {
    
    @Id
    private String tokenString;
    
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
    
    private String phoneNumber;

    private LocalDateTime expiredHour;

    public Token(String tokenString, User user) {
        this.tokenString = tokenString;
        this.user = user;
        LocalDateTime generatedHour = LocalDateTime.now();
        this.expiredHour = generatedHour.plusMinutes(10L);;
    }
    
    public Token(){}

    public String getTokenString() {
        return tokenString;
    }

    public User getUser() {
        return user;
    }

    public LocalDateTime getExpiredHour() {
        return expiredHour;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
}
