package com.interview.banking.service;

import com.interview.banking.dto.TransactionDTO;
import com.interview.banking.dto.TransferDTO;
import com.interview.banking.exception.InsufficientBalanceException;
import com.interview.banking.exception.ResourceNotFoundException;
import com.interview.banking.model.Account;
import com.interview.banking.model.Transaction;
import com.interview.banking.repository.AccountRepository;
import com.interview.banking.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TransactionService {
    
    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    
    @Transactional(readOnly = true)
    public List<TransactionDTO> getAllTransactions() {
        return transactionRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public TransactionDTO getTransactionById(Long id) {
        Transaction transaction = transactionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Transaction not found with id: " + id));
        return convertToDTO(transaction);
    }
    
    @Transactional(readOnly = true)
    public List<TransactionDTO> getTransactionsByAccountId(Long accountId) {
        return transactionRepository.findByAccountIdOrderByTransactionDateDesc(accountId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional(readOnly = true)
    public List<TransactionDTO> getTransactionsByAccountIdAndDateRange(
            Long accountId, 
            LocalDateTime startDate, 
            LocalDateTime endDate) {
        return transactionRepository.findByAccountIdAndTransactionDateBetween(accountId, startDate, endDate)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    
    @Transactional
    public TransactionDTO createDeposit(Long accountId, BigDecimal amount, String description) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + accountId));
        
        if (account.getStatus() != Account.AccountStatus.ACTIVE) {
            throw new IllegalStateException("Account is not active");
        }
        
        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);
        
        Transaction transaction = new Transaction();
        transaction.setTransactionReference(generateTransactionReference());
        transaction.setAccount(account);
        transaction.setTransactionType(Transaction.TransactionType.DEPOSIT);
        transaction.setAmount(amount);
        transaction.setBalanceAfter(account.getBalance());
        transaction.setDescription(description != null ? description : "Deposit");
        transaction.setStatus(Transaction.TransactionStatus.COMPLETED);
        
        Transaction savedTransaction = transactionRepository.save(transaction);
        return convertToDTO(savedTransaction);
    }
    
    @Transactional
    public TransactionDTO createWithdrawal(Long accountId, BigDecimal amount, String description) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + accountId));
        
        if (account.getStatus() != Account.AccountStatus.ACTIVE) {
            throw new IllegalStateException("Account is not active");
        }
        
        if (account.getBalance().compareTo(amount) < 0) {
            throw new InsufficientBalanceException("Insufficient balance for withdrawal");
        }
        
        account.setBalance(account.getBalance().subtract(amount));
        accountRepository.save(account);
        
        Transaction transaction = new Transaction();
        transaction.setTransactionReference(generateTransactionReference());
        transaction.setAccount(account);
        transaction.setTransactionType(Transaction.TransactionType.WITHDRAWAL);
        transaction.setAmount(amount);
        transaction.setBalanceAfter(account.getBalance());
        transaction.setDescription(description != null ? description : "Withdrawal");
        transaction.setStatus(Transaction.TransactionStatus.COMPLETED);
        
        Transaction savedTransaction = transactionRepository.save(transaction);
        return convertToDTO(savedTransaction);
    }
    
    @Transactional
    public List<TransactionDTO> createTransfer(TransferDTO transferDTO) {
        Account fromAccount = accountRepository.findByAccountNumber(transferDTO.getFromAccountNumber())
                .orElseThrow(() -> new ResourceNotFoundException("Source account not found"));
        
        Account toAccount = accountRepository.findByAccountNumber(transferDTO.getToAccountNumber())
                .orElseThrow(() -> new ResourceNotFoundException("Destination account not found"));
        
        if (fromAccount.getStatus() != Account.AccountStatus.ACTIVE) {
            throw new IllegalStateException("Source account is not active");
        }
        
        if (toAccount.getStatus() != Account.AccountStatus.ACTIVE) {
            throw new IllegalStateException("Destination account is not active");
        }
        
        if (fromAccount.getBalance().compareTo(transferDTO.getAmount()) < 0) {
            throw new InsufficientBalanceException("Insufficient balance for transfer");
        }
        
        // Debit from source account
        fromAccount.setBalance(fromAccount.getBalance().subtract(transferDTO.getAmount()));
        accountRepository.save(fromAccount);
        
        Transaction debitTransaction = new Transaction();
        debitTransaction.setTransactionReference(generateTransactionReference());
        debitTransaction.setAccount(fromAccount);
        debitTransaction.setTransactionType(Transaction.TransactionType.TRANSFER_OUT);
        debitTransaction.setAmount(transferDTO.getAmount());
        debitTransaction.setBalanceAfter(fromAccount.getBalance());
        debitTransaction.setDescription(transferDTO.getDescription() != null ? 
            transferDTO.getDescription() : "Transfer to " + toAccount.getAccountNumber());
        debitTransaction.setStatus(Transaction.TransactionStatus.COMPLETED);
        
        Transaction savedDebitTransaction = transactionRepository.save(debitTransaction);
        
        // Credit to destination account
        toAccount.setBalance(toAccount.getBalance().add(transferDTO.getAmount()));
        accountRepository.save(toAccount);
        
        Transaction creditTransaction = new Transaction();
        creditTransaction.setTransactionReference(generateTransactionReference());
        creditTransaction.setAccount(toAccount);
        creditTransaction.setTransactionType(Transaction.TransactionType.TRANSFER_IN);
        creditTransaction.setAmount(transferDTO.getAmount());
        creditTransaction.setBalanceAfter(toAccount.getBalance());
        creditTransaction.setDescription(transferDTO.getDescription() != null ? 
            transferDTO.getDescription() : "Transfer from " + fromAccount.getAccountNumber());
        creditTransaction.setStatus(Transaction.TransactionStatus.COMPLETED);
        
        Transaction savedCreditTransaction = transactionRepository.save(creditTransaction);
        
        return List.of(convertToDTO(savedDebitTransaction), convertToDTO(savedCreditTransaction));
    }
    
    private String generateTransactionReference() {
        return "TXN" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
    }
    
    private TransactionDTO convertToDTO(Transaction transaction) {
        TransactionDTO dto = new TransactionDTO();
        dto.setId(transaction.getId());
        dto.setTransactionReference(transaction.getTransactionReference());
        dto.setAccountId(transaction.getAccount().getId());
        dto.setTransactionType(transaction.getTransactionType());
        dto.setAmount(transaction.getAmount());
        dto.setBalanceAfter(transaction.getBalanceAfter());
        dto.setDescription(transaction.getDescription());
        dto.setTransactionDate(transaction.getTransactionDate());
        dto.setStatus(transaction.getStatus());
        return dto;
    }
}


