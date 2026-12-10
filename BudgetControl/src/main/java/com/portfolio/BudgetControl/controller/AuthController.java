package com.portfolio.BudgetControl.controller;


import com.portfolio.BudgetControl.entity.Dto.*;
import com.portfolio.BudgetControl.entity.User;
import com.portfolio.BudgetControl.service.TokenService;
import com.portfolio.BudgetControl.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

  private final UserService userService;
  private final AuthenticationManager authenticationManager;
  private final TokenService tokenService;

  @Autowired
  public AuthController(UserService userService, AuthenticationManager authenticationManager,
      TokenService tokenService) {
    this.userService = userService;
    this.authenticationManager = authenticationManager;
    this.tokenService = tokenService;
  }

  @PostMapping("/register")
  public UserDto register(@RequestBody UserCreationDto userCreationDto){

    return UserDto.fromEntity(userService.createUser(userCreationDto.toEntity()));

  }

  @PostMapping("/login")
  public LoginResponseDto login(@RequestBody LoginDto loginDto){

    Authentication authentication = authenticationManager.authenticate(
        UsernamePasswordAuthenticationToken.unauthenticated(
            loginDto.email(),
            loginDto.password()
        )
    );

    User user = (User) authentication.getPrincipal();

    String token = tokenService.generateToken(user);

    return new LoginResponseDto(token);


  }
  
  @PostMapping("/number")
  public ResponseEntity<String> getTokenVerification(@RequestBody String number,
                                     @AuthenticationPrincipal User user){
        
    return ResponseEntity.ok(userService.getTokenString(user, number));
    
  }

  @GetMapping("/number/status")
  public WhatsAppLinkStatus getWhatsAppLinkStatus(
          @AuthenticationPrincipal User user) {
    return new WhatsAppLinkStatus(user.getWhatsappNumber());
  }
  
}
