package com.corebanking.api.service;

import com.corebanking.api.dto.AmountRequest;
import com.corebanking.api.dto.TransactionResponse;
import com.corebanking.api.dto.TransferRequest;
import com.corebanking.api.entity.Account;
import com.corebanking.api.entity.Currency;
import com.corebanking.api.entity.Customer;
import com.corebanking.api.entity.Transaction;
import com.corebanking.api.entity.TransactionType;
import com.corebanking.api.exception.InsufficientBalanceException;
import com.corebanking.api.exception.InvalidOperationException;
import com.corebanking.api.repository.AccountRepository;
import com.corebanking.api.repository.CustomerRepository;
import com.corebanking.api.repository.TransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransactionServiceTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private TransactionService transactionService;

    private Account sourceAccount;
    private Account targetAccount;

    @BeforeEach
    void setUp() {
        Customer customer = new Customer("12345678901", "Ahmet Yilmaz", "ahmet@example.com");
        ReflectionTestUtils.setField(customer, "id", 1L);

        sourceAccount = new Account(customer, "TR000000000000000000000001", Currency.TRY);
        ReflectionTestUtils.setField(sourceAccount, "id", 1L);
        sourceAccount.setBalance(new BigDecimal("1000.0000"));

        targetAccount = new Account(customer, "TR000000000000000000000002", Currency.TRY);
        ReflectionTestUtils.setField(targetAccount, "id", 2L);
        targetAccount.setBalance(new BigDecimal("200.0000"));
    }

    @Test
    void deposit_ShouldIncreaseBalanceAndSaveTransaction() {
        AmountRequest request = new AmountRequest(new BigDecimal("500.00"), "Deposit test");

        when(accountRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(sourceAccount));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(inv -> inv.getArgument(0));

        TransactionResponse response = transactionService.deposit(1L, request);

        assertEquals(new BigDecimal("1500.0000"), sourceAccount.getBalance());
        assertEquals(TransactionType.DEPOSIT, response.transactionType());
        assertEquals(new BigDecimal("500.00"), response.amount());
        verify(accountRepository).save(sourceAccount);
        verify(transactionRepository).save(any(Transaction.class));
    }

    @Test
    void transfer_ShouldUpdateBothBalancesAndSaveTransaction() {
        TransferRequest request = new TransferRequest(1L, 2L, new BigDecimal("250.50"), "Rent");

        when(accountRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(sourceAccount));
        when(accountRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(targetAccount));
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(inv -> inv.getArgument(0));

        TransactionResponse response = transactionService.transfer(request);

        assertEquals(new BigDecimal("749.5000"), sourceAccount.getBalance());
        assertEquals(new BigDecimal("450.5000"), targetAccount.getBalance());
        assertEquals(TransactionType.TRANSFER, response.transactionType());
        verify(accountRepository).save(sourceAccount);
        verify(accountRepository).save(targetAccount);
    }

    @Test
    void transfer_WhenInsufficientBalance_ShouldThrowException() {
        TransferRequest request = new TransferRequest(1L, 2L, new BigDecimal("1500.00"), "Too much");

        when(accountRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(sourceAccount));
        when(accountRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(targetAccount));

        assertThrows(InsufficientBalanceException.class, () -> transactionService.transfer(request));
        verify(transactionRepository, never()).save(any());
    }

    @Test
    void transfer_WhenSameAccount_ShouldThrowException() {
        TransferRequest request = new TransferRequest(1L, 1L, new BigDecimal("100.00"), "Self transfer");

        assertThrows(InvalidOperationException.class, () -> transactionService.transfer(request));
        verify(accountRepository, never()).findByIdForUpdate(any());
    }

    @Test
    void transfer_WhenCurrencyMismatch_ShouldThrowException() {
        Account usdAccount = new Account(sourceAccount.getCustomer(), "TR000000000000000000000003", Currency.USD);
        ReflectionTestUtils.setField(usdAccount, "id", 3L);

        TransferRequest request = new TransferRequest(1L, 3L, new BigDecimal("100.00"), "FX");

        when(accountRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(sourceAccount));
        when(accountRepository.findByIdForUpdate(3L)).thenReturn(Optional.of(usdAccount));

        assertThrows(InvalidOperationException.class, () -> transactionService.transfer(request));
        verify(transactionRepository, never()).save(any());
    }
}