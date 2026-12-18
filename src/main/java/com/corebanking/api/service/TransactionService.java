package com.corebanking.api.service;

import com.corebanking.api.dto.AmountRequest;
import com.corebanking.api.dto.TransactionResponse;
import com.corebanking.api.dto.TransactionSummaryResponse;
import com.corebanking.api.dto.TransferRequest;
import com.corebanking.api.entity.Account;
import com.corebanking.api.entity.AccountStatus;
import com.corebanking.api.entity.Transaction;
import com.corebanking.api.entity.TransactionType;
import com.corebanking.api.exception.InsufficientBalanceException;
import com.corebanking.api.exception.InvalidOperationException;
import com.corebanking.api.exception.ResourceNotFoundException;
import com.corebanking.api.repository.AccountRepository;
import com.corebanking.api.repository.CustomerRepository;
import com.corebanking.api.repository.TransactionRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TransactionService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final CustomerRepository customerRepository;

    public TransactionService(AccountRepository accountRepository,
                              TransactionRepository transactionRepository,
                              CustomerRepository customerRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.customerRepository = customerRepository;
    }

    @Transactional
    public TransactionResponse deposit(Long accountId, AmountRequest request) {
        Account account = accountRepository.findByIdForUpdate(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + accountId));

        validateActiveAccount(account);

        account.setBalance(account.getBalance().add(request.amount()));
        accountRepository.save(account);

        Transaction transaction = new Transaction(
                null,
                account,
                TransactionType.DEPOSIT,
                request.amount(),
                account.getCurrency(),
                request.description()
        );
        return TransactionResponse.from(transactionRepository.save(transaction));
    }

    @Transactional
    public TransactionResponse withdraw(Long accountId, AmountRequest request) {
        Account account = accountRepository.findByIdForUpdate(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + accountId));

        validateActiveAccount(account);

        if (account.getBalance().compareTo(request.amount()) < 0) {
            throw new InsufficientBalanceException("Insufficient balance in account: " + accountId);
        }

        account.setBalance(account.getBalance().subtract(request.amount()));
        accountRepository.save(account);

        Transaction transaction = new Transaction(
                account,
                null,
                TransactionType.WITHDRAWAL,
                request.amount(),
                account.getCurrency(),
                request.description()
        );
        return TransactionResponse.from(transactionRepository.save(transaction));
    }

    @Transactional
    public TransactionResponse transfer(TransferRequest request) {
        if (request.sourceAccountId().equals(request.targetAccountId())) {
            throw new InvalidOperationException("Source and target accounts must be different");
        }

        Long firstLockId = Math.min(request.sourceAccountId(), request.targetAccountId());
        Long secondLockId = Math.max(request.sourceAccountId(), request.targetAccountId());

        Account firstLocked = accountRepository.findByIdForUpdate(firstLockId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + firstLockId));
        Account secondLocked = accountRepository.findByIdForUpdate(secondLockId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + secondLockId));

        Account source = request.sourceAccountId().equals(firstLockId) ? firstLocked : secondLocked;
        Account target = request.targetAccountId().equals(firstLockId) ? firstLocked : secondLocked;

        validateActiveAccount(source);
        validateActiveAccount(target);

        if (source.getCurrency() != target.getCurrency()) {
            throw new InvalidOperationException("Currency mismatch between source and target accounts");
        }
        if (source.getBalance().compareTo(request.amount()) < 0) {
            throw new InsufficientBalanceException("Insufficient balance in account: " + source.getId());
        }

        source.setBalance(source.getBalance().subtract(request.amount()));
        target.setBalance(target.getBalance().add(request.amount()));
        accountRepository.save(source);
        accountRepository.save(target);

        Transaction transaction = new Transaction(
                source,
                target,
                TransactionType.TRANSFER,
                request.amount(),
                source.getCurrency(),
                request.description()
        );
        return TransactionResponse.from(transactionRepository.save(transaction));
    }

    @Transactional(readOnly = true)
    public Page<TransactionResponse> getAccountTransactions(Long accountId, Pageable pageable) {
        if (!accountRepository.existsById(accountId)) {
            throw new ResourceNotFoundException("Account not found: " + accountId);
        }
        return transactionRepository.findByAccountId(accountId, pageable)
                .map(TransactionResponse::from);
    }

    @Transactional(readOnly = true)
    public List<TransactionSummaryResponse> getCustomerTransactionSummary(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer not found: " + customerId);
        }
        return transactionRepository.findCustomerTransactionSummary(customerId)
                .stream()
                .map(TransactionSummaryResponse::from)
                .toList();
    }

    private void validateActiveAccount(Account account) {
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new InvalidOperationException("Account is not active: " + account.getId());
        }
    }
}