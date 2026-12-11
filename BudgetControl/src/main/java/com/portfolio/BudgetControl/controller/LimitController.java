package com.portfolio.BudgetControl.controller;


import com.portfolio.BudgetControl.EnumClass.CategoryExpenses;
import com.portfolio.BudgetControl.entity.Dto.LimitCreationDto;
import com.portfolio.BudgetControl.entity.Dto.LimitDto;
import com.portfolio.BudgetControl.entity.User;
import com.portfolio.BudgetControl.service.LimitService;
import org.apache.coyote.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/limit")
public class LimitController {
    
    private final LimitService limitService;
    
    public LimitController(LimitService limitService) {
        this.limitService = limitService;
    }
    
    @GetMapping
    public ResponseEntity<List<LimitDto>> getAllLimits(
            @AuthenticationPrincipal User user
    ){        
        
        return ResponseEntity.ok(limitService.getAllLimitsByUserId(user.getId()));
        
    }
    
    @PostMapping
    public ResponseEntity<LimitDto> createLimit(
            @AuthenticationPrincipal User user,
            @RequestBody LimitCreationDto limitCreationDto
            ){
        
        return ResponseEntity.status(HttpStatus.CREATED).body(
                limitService.createLimit(limitCreationDto, user)
        );
        
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<LimitDto> updateLimit(
            @AuthenticationPrincipal User user,
            @RequestBody LimitCreationDto limitCreationDto,
            @PathVariable Long id
    ){
        return ResponseEntity.ok().body(
                limitService.updateLimit(id, user.getId(), limitCreationDto)
        );
        
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLimit(
            @AuthenticationPrincipal User user,
            @PathVariable Long id
    ){

        limitService.deleteLimit(id, user.getId());
        
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build(
        );
        
        
    }
    
    @GetMapping("/spending")
    public ResponseEntity<Map<CategoryExpenses, BigDecimal>> getSpendingLimit(
            @AuthenticationPrincipal User user,
            @RequestParam (required = true) int year,
            @RequestParam (required = true) int month
    ){
        
        return ResponseEntity.ok(
                limitService.getRemainingAmount(user.getId(), year, month)
        );
        
        
    }
    
    
}
