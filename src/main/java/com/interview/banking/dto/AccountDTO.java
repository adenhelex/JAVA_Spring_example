package com.interview.banking.dto;

import com.interview.banking.model.Account;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountDTO {
    
    private Long id;
    
    private String accountNumber;
    
    @NotNull(message = "Account type is required")
    private Account.AccountType accountType;
    
    @DecimalMin(value = "0.0", inclusive = true)
    private BigDecimal balance;
    
    @NotNull(message = "Customer ID is required")
    private Long customerId;
    
    private Account.AccountStatus status;
}


