package com.portfolio.BudgetControl.controller;

import com.portfolio.BudgetControl.entity.User;
import com.portfolio.BudgetControl.service.ExpenseService;
import com.portfolio.BudgetControl.service.IncomeService;
import com.portfolio.BudgetControl.service.UserService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.util.HexFormat;

@RestController
@RequestMapping("/webhooks/whatsapp")
public class WhatsAppWebhookController {

    
    private final JsonMapper jsonMapper;
    private final ExpenseService expenseService;
    private final IncomeService incomeService;
    private final UserService userService;
    
    @Value("${whatsapp.verify-token}")
    private String verifyToken;

    @Value("${whatsapp.app-secret:}")
    private String appSecret;

    public WhatsAppWebhookController(JsonMapper jsonMapper, UserService userService, ExpenseService expenseService, IncomeService incomeService, UserService userService1) {
        this.jsonMapper = jsonMapper;
        this.expenseService = expenseService;
        this.incomeService = incomeService;
        this.userService = userService1;
    }

    @GetMapping(produces = "text/plain")
    public ResponseEntity<String> verifyWebhook(
            @RequestParam("hub.mode") String mode,
            @RequestParam("hub.verify_token") String token,
            @RequestParam("hub.challenge") String challenge) {

        if ("subscribe".equals(mode) && verifyToken.equals(token)){
            return ResponseEntity.ok(challenge);
        }

        return ResponseEntity.status(HttpStatus.FORBIDDEN).build();

        // Se mode for "subscribe" e token corresponder ao configurado:
        // retornar 200 com challenge no corpo.

        // Caso contrário:
        // retornar 403.
    }

    @PostMapping
    public ResponseEntity<Void> receiveWebhook(
            @RequestHeader(value = "X-Hub-Signature-256", required = false)
            String signature,
            @RequestBody byte[] payload) throws GeneralSecurityException {

        if (appSecret.isBlank()) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).build();
        }

        if (signature == null || !signature.matches("sha256=[0-9a-fA-F]{64}")) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(appSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));

        byte[] expectedSignature = mac.doFinal(payload);
        byte[] receivedSignature = HexFormat.of().parseHex(signature.substring("sha256=".length()));

        if (!MessageDigest.isEqual(expectedSignature, receivedSignature)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        JsonNode event = jsonMapper.readTree(payload);

        for (JsonNode entry : event.path("entry")) {
            for (JsonNode change : entry.path("changes")) {
                for (JsonNode message : change.path("value").path("messages")) {
                    if (!"text".equals(message.path("type").asText())) {
                        continue;
                    }
    
                    String messageId = message.path("id").asText();
                    String sender = message.path("from").asText();
                    String text = message.path("text").path("body").asText();
                    
                    if(text.stripLeading().matches("(?i)^vincular\\s+[0-9]{8}$")){
                        
                        userService.linkWhatsappNumberToUser(text.replaceAll("\\D", ""), sender);
                        
                    }
                    
                    if (text.stripLeading().matches("(?is)^gasto(?:\\s.*)?$"))  {
                        var expenseOrIncome = expenseService.createExpenseByMessage(text, sender);
                    } else if (text.stripLeading().matches("(?is)^receita(?:\\s.*)?$")) {
                        var expenseOrIncome = incomeService.createIncomeByMessage(text, sender);
                    }   
                    
                }
            }
        }
                
        return ResponseEntity.ok().build();
    }

    @GetMapping("/teste")
    public ResponseEntity<String> teste(){
        return ResponseEntity.ok("Teste webhook!");
    }


}
