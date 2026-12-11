package com.portfolio.BudgetControl.service;

import com.portfolio.BudgetControl.converter.Converter;
import com.portfolio.BudgetControl.entity.Dto.IncomeCreationDto;
import com.portfolio.BudgetControl.entity.Dto.IncomeDto;
import com.portfolio.BudgetControl.entity.Expense;
import com.portfolio.BudgetControl.entity.Income;
import com.portfolio.BudgetControl.entity.User;
import com.portfolio.BudgetControl.exception.IncomeNotFoundException;
import com.portfolio.BudgetControl.exception.InvalidPeriodException;
import com.portfolio.BudgetControl.repository.IncomeRepository;

import java.time.LocalDate;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class IncomeService {

  private final IncomeRepository incomeRepository;
  
  private final UserService userService;

  @Autowired
  public IncomeService(IncomeRepository incomeRepository, UserService userService) {
    this.incomeRepository = incomeRepository;
    this.userService = userService;
  }

  public Income createIncome(Income income, User user){

    income.setUser(user);

    return incomeRepository.save(income);
  }

  public List<Income> findAllIncomes(Long userId){
    return incomeRepository.findAllByUserId(userId);
  }

  public Income findIncomeById(Long id, Long userId){
    return incomeRepository.findByIdAndUser_id(id, userId).orElseThrow(IncomeNotFoundException::new);
  }

  public Income updateIncome(Long id, IncomeCreationDto income, Long userId){
    Income incomeFromDb = findIncomeById(id, userId);

    incomeFromDb.setName(income.name());
    incomeFromDb.setValue(income.value());
    incomeFromDb.setCategoryIncomes(income.categoryIncomes());
    incomeFromDb.setDateTime(income.dateTime());

    return incomeRepository.save(incomeFromDb);
  }

  public Income deleteIncome(Long id, Long userId){
    Income incomeFromDb = findIncomeById(id, userId);

    incomeRepository.deleteById(id);

    return incomeFromDb;

  }

  public IncomeDto createIncomeByMessage(String text, String sender){

    IncomeCreationDto income =
            Converter.receiveStringConverterToIncomeCreationDto(text);

    User user = userService.findUserByWhatsappNumber(sender);
    
    return IncomeDto.fromEntity(createIncome(income.toEntity(), user));

  }
 
  public List<Income> findIncomeByPeriod(Long userId, LocalDate start, LocalDate end){

    if(start.isAfter(end)){
      throw new InvalidPeriodException();
    }

    return incomeRepository.findAllByUser_IdAndDateTimeGreaterThanEqualAndDateTimeLessThan(
            userId,
            start,
            end
    );

  }




}
