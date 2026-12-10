package com.portfolio.BudgetControl.config;

import com.portfolio.BudgetControl.entity.User;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.context.SecurityContextHolder;

public final class BudgetControlAcess {
    
    private BudgetControlAcess(){}
    
    public static User currentUser(){
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if(authentication == null || !(authentication.getPrincipal() instanceof User user)){
            throw new AuthenticationCredentialsNotFoundException("Entre para continuar");
        }
        
        return user;
        
    }
    
}
