package com.corebanking.api.service;

import com.corebanking.api.dto.AccountResponse;
import com.corebanking.api.dto.CreateAccountRequest;
import com.corebanking.api.dto.UpdateAccountStatusRequest;
import com.corebanking.api.entity.Account;
import com.corebanking.api.entity.AccountStatus;
import com.corebanking.api.entity.Customer;
import com.corebanking.api.exception.InvalidOperationException;
import com.corebanking.api.exception.ResourceNotFoundException;
import com.corebanking.api.repository.AccountRepository;
import com.corebanking.api.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.util.List;

@Service
public class AccountService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;

    public AccountService(AccountRepository accountRepository, CustomerRepository customerRepository) {
        this.accountRepository = accountRepository;
        this.customerRepository = customerRepository;
    }

    @Transactional
    public AccountResponse createAccount(CreateAccountRequest request) {
        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + request.customerId()));

        String iban = generateUniqueIban();
        Account account = new Account(customer, iban, request.currency());
        return AccountResponse.from(accountRepository.save(account));
    }

    @Transactional(readOnly = true)
    public AccountResponse getAccountById(Long id) {
        Account account = accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + id));
        return AccountResponse.from(account);
    }

    @Transactional(readOnly = true)
    public List<AccountResponse> getAccountsByCustomerId(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new ResourceNotFoundException("Customer not found: " + customerId);
        }
        return accountRepository.findByCustomerId(customerId)
                .stream()
                .map(AccountResponse::from)
                .toList();
    }

    @Transactional
    public AccountResponse updateStatus(Long accountId, UpdateAccountStatusRequest request) {
        Account account = accountRepository.findByIdForUpdate(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found: " + accountId));

        if (account.getStatus() == AccountStatus.CLOSED) {
            throw new InvalidOperationException("Closed account status cannot be changed");
        }
        if (request.status() == AccountStatus.CLOSED && account.getBalance().compareTo(BigDecimal.ZERO) > 0) {
            throw new InvalidOperationException("Account with positive balance cannot be closed");
        }

        account.setStatus(request.status());
        return AccountResponse.from(accountRepository.save(account));
    }

    private String generateUniqueIban() {
        String iban;
        do {
            StringBuilder sb = new StringBuilder("TR");
            for (int i = 0; i < 24; i++) {
                sb.append(RANDOM.nextInt(10));
            }
            iban = sb.toString();
        } while (accountRepository.existsByIban(iban));
        return iban;
    }
}