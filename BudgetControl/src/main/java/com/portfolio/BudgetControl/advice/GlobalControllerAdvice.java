package com.portfolio.BudgetControl.advice;

import com.portfolio.BudgetControl.exception.InvalidPeriodException;
import com.portfolio.BudgetControl.exception.NotFoundException;
import org.apache.coyote.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalControllerAdvice {

  @ExceptionHandler(NotFoundException.class)
  public ResponseEntity<String> handleNotFound(NotFoundException notFoundException){
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(notFoundException.getMessage());
  }
  
  @ExceptionHandler(InvalidPeriodException.class)
  public ResponseEntity<String> handlerInvalidPeriod(InvalidPeriodException invalidPeriodException){
    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(invalidPeriodException.getMessage());
  }


}
