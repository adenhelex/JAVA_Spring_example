package com.interview.banking.dto;

import com.interview.banking.model.Transaction;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionDTO {
    
    private Long id;
    
    private String transactionReference;
    
    @NotNull(message = "Account ID is required")
    private Long accountId;
    
    @NotNull(message = "Transaction type is required")
    private Transaction.TransactionType transactionType;
    
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    private BigDecimal amount;
    
    private BigDecimal balanceAfter;
    
    private String description;
    
    private LocalDateTime transactionDate;
    
    private Transaction.TransactionStatus status;
}


