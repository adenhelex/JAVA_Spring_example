package com.interview.banking.controller;

import com.interview.banking.dto.AccountDTO;
import com.interview.banking.model.Account;
import com.interview.banking.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {
    
    private final AccountService accountService;
    
    @GetMapping
    public ResponseEntity<List<AccountDTO>> getAllAccounts() {
        return ResponseEntity.ok(accountService.getAllAccounts());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<AccountDTO> getAccountById(@PathVariable Long id) {
        return ResponseEntity.ok(accountService.getAccountById(id));
    }
    
    @GetMapping("/account-number/{accountNumber}")
    public ResponseEntity<AccountDTO> getAccountByAccountNumber(@PathVariable String accountNumber) {
        return ResponseEntity.ok(accountService.getAccountByAccountNumber(accountNumber));
    }
    
    @GetMapping("/customer/{customerId}")
    public ResponseEntity<List<AccountDTO>> getAccountsByCustomerId(@PathVariable Long customerId) {
        return ResponseEntity.ok(accountService.getAccountsByCustomerId(customerId));
    }
    
    @PostMapping
    public ResponseEntity<AccountDTO> createAccount(@Valid @RequestBody AccountDTO accountDTO) {
        AccountDTO created = accountService.createAccount(accountDTO);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }
    
    @PatchMapping("/{id}/status")
    public ResponseEntity<AccountDTO> updateAccountStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> statusUpdate) {
        Account.AccountStatus status = Account.AccountStatus.valueOf(statusUpdate.get("status"));
        return ResponseEntity.ok(accountService.updateAccountStatus(id, status));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAccount(@PathVariable Long id) {
        accountService.deleteAccount(id);
        return ResponseEntity.noContent().build();
    }
    
    @PostMapping("/{id}/deposit")
    public ResponseEntity<AccountDTO> deposit(
            @PathVariable Long id,
            @RequestBody Map<String, BigDecimal> depositRequest) {
        BigDecimal amount = depositRequest.get("amount");
        return ResponseEntity.ok(accountService.deposit(id, amount));
    }
    
    @PostMapping("/{id}/withdraw")
    public ResponseEntity<AccountDTO> withdraw(
            @PathVariable Long id,
            @RequestBody Map<String, BigDecimal> withdrawRequest) {
        BigDecimal amount = withdrawRequest.get("amount");
        return ResponseEntity.ok(accountService.withdraw(id, amount));
    }
}


