package com.corebanking.api.controller;

import com.corebanking.api.dto.AccountResponse;
import com.corebanking.api.dto.CreateCustomerRequest;
import com.corebanking.api.dto.CustomerResponse;
import com.corebanking.api.dto.TransactionSummaryResponse;
import com.corebanking.api.service.AccountService;
import com.corebanking.api.service.CustomerService;
import com.corebanking.api.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/customers")
public class CustomerController {

    private final CustomerService customerService;
    private final AccountService accountService;
    private final TransactionService transactionService;

    public CustomerController(CustomerService customerService,
                              AccountService accountService,
                              TransactionService transactionService) {
        this.customerService = customerService;
        this.accountService = accountService;
        this.transactionService = transactionService;
    }

    @PostMapping
    public ResponseEntity<CustomerResponse> createCustomer(@Valid @RequestBody CreateCustomerRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(customerService.createCustomer(request));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getCustomerById(@PathVariable Long id) {
        return ResponseEntity.ok(customerService.getCustomerById(id));
    }

    @GetMapping
    public ResponseEntity<List<CustomerResponse>> getAllCustomers() {
        return ResponseEntity.ok(customerService.getAllCustomers());
    }

    @GetMapping("/{id}/accounts")
    public ResponseEntity<List<AccountResponse>> getCustomerAccounts(@PathVariable Long id) {
        return ResponseEntity.ok(accountService.getAccountsByCustomerId(id));
    }

    @GetMapping("/{id}/transaction-summary")
    public ResponseEntity<List<TransactionSummaryResponse>> getCustomerTransactionSummary(@PathVariable Long id) {
        return ResponseEntity.ok(transactionService.getCustomerTransactionSummary(id));
    }
}