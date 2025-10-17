package com.interview.banking.controller;

import com.interview.banking.dto.TransactionDTO;
import com.interview.banking.dto.TransferDTO;
import com.interview.banking.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
public class TransactionController {
    
    private final TransactionService transactionService;
    
    @GetMapping
    public ResponseEntity<List<TransactionDTO>> getAllTransactions() {
        return ResponseEntity.ok(transactionService.getAllTransactions());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<TransactionDTO> getTransactionById(@PathVariable Long id) {
        return ResponseEntity.ok(transactionService.getTransactionById(id));
    }
    
    @GetMapping("/account/{accountId}")
    public ResponseEntity<List<TransactionDTO>> getTransactionsByAccountId(@PathVariable Long accountId) {
        return ResponseEntity.ok(transactionService.getTransactionsByAccountId(accountId));
    }
    
    @GetMapping("/account/{accountId}/date-range")
    public ResponseEntity<List<TransactionDTO>> getTransactionsByDateRange(
            @PathVariable Long accountId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {
        return ResponseEntity.ok(transactionService.getTransactionsByAccountIdAndDateRange(accountId, startDate, endDate));
    }
    
    @PostMapping("/deposit")
    public ResponseEntity<TransactionDTO> createDeposit(@RequestBody Map<String, Object> depositRequest) {
        Long accountId = Long.valueOf(depositRequest.get("accountId").toString());
        BigDecimal amount = new BigDecimal(depositRequest.get("amount").toString());
        String description = depositRequest.get("description") != null ? depositRequest.get("description").toString() : null;
        
        TransactionDTO transaction = transactionService.createDeposit(accountId, amount, description);
        return new ResponseEntity<>(transaction, HttpStatus.CREATED);
    }
    
    @PostMapping("/withdraw")
    public ResponseEntity<TransactionDTO> createWithdrawal(@RequestBody Map<String, Object> withdrawRequest) {
        Long accountId = Long.valueOf(withdrawRequest.get("accountId").toString());
        BigDecimal amount = new BigDecimal(withdrawRequest.get("amount").toString());
        String description = withdrawRequest.get("description") != null ? withdrawRequest.get("description").toString() : null;
        
        TransactionDTO transaction = transactionService.createWithdrawal(accountId, amount, description);
        return new ResponseEntity<>(transaction, HttpStatus.CREATED);
    }
    
    @PostMapping("/transfer")
    public ResponseEntity<List<TransactionDTO>> createTransfer(@Valid @RequestBody TransferDTO transferDTO) {
        List<TransactionDTO> transactions = transactionService.createTransfer(transferDTO);
        return new ResponseEntity<>(transactions, HttpStatus.CREATED);
    }
}


