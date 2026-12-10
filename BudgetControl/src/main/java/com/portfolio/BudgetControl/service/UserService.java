package com.portfolio.BudgetControl.service;

import com.portfolio.BudgetControl.config.BudgetControlAcess;
import com.portfolio.BudgetControl.entity.Token;
import com.portfolio.BudgetControl.entity.User;
import com.portfolio.BudgetControl.exception.InvalidTokenException;
import com.portfolio.BudgetControl.exception.PhoneNumberIncorrectFormatException;
import com.portfolio.BudgetControl.exception.TokenExpiredException;
import com.portfolio.BudgetControl.exception.UserNotFoundException;
import com.portfolio.BudgetControl.repository.TokenRepository;
import com.portfolio.BudgetControl.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;

@Service
public class UserService implements UserDetailsService {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;
  private final TokenRepository tokenRepository;

  public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder, TokenRepository tokenRepository) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
    this.tokenRepository = tokenRepository;
  }

  @Override
  public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
    return userRepository.findByEmail(username).orElseThrow(
        () -> new UsernameNotFoundException("Usuário não localizado!")
    );
  }

  public User createUser(User user){
    String encondedPassword = passwordEncoder.encode(user.getPassword());

    user.setPassword(encondedPassword);

    return userRepository.save(user);
  }
  
  public User findUserByWhatsappNumber(String number){
    return userRepository.findByWhatsappNumber(number).orElseThrow(
            UserNotFoundException::new
    );
  }
  
  @Transactional
  public boolean linkWhatsappNumberToUser(String stringToken, String number){

        
    if(number.length() != 12){
      throw new PhoneNumberIncorrectFormatException();
    }
    
    Token token = tokenRepository.findById(stringToken).orElseThrow(
            InvalidTokenException::new
    );
    
    User user = token.getUser();
    
    if(LocalDateTime.now().isAfter(token.getExpiredHour())){
      throw new TokenExpiredException();
    }
    
    if(!number.equalsIgnoreCase(token.getPhoneNumber())){
      throw new InvalidTokenException();
    }
        
    user.setWhatsappNumber(number);
    
    userRepository.save(user);
    
    tokenRepository.delete(token);
    
    return true;
  }

  public String getTokenString(User user, String number){
    
    if(number.length() != 12){
      throw new PhoneNumberIncorrectFormatException();
    }
    
    Token token = new Token(generateTokenNumber(), user);
    
    token.setPhoneNumber(number);
    
    tokenRepository.save(token);
    
    return token.getTokenString();
    
  }
    
  public User findUserByEmail(String email){
    
    return userRepository.findByEmail(email)
            .orElseThrow(
                    UserNotFoundException::new
            );
  }
  
  public String generateTokenNumber(){

      SecureRandom secureRandom = new SecureRandom();
      StringBuilder sb = new StringBuilder(8);

      for (int i = 0; i < 8; i++) {
        sb.append(secureRandom.nextInt(10));
      }
      
      if(tokenRepository.findById(sb.toString()).isPresent()){
        return generateTokenNumber();
      }
      
      return sb.toString();
    
  }


}
