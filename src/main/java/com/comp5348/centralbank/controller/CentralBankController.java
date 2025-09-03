package com.comp5348.centralbank.controller;

import com.comp5348.centralbank.model.Transaction;
import com.comp5348.centralbank.repository.TransactionRepository;
import com.comp5348.centralbank.service.CentralBankService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.ExecutionException;

import static com.comp5348.centralbank.model.TransactionStatus.*;

@RestController
@RequestMapping
public class CentralBankController {
    private final TransactionRepository transactionRepository;
    private final CentralBankService centralBankService;

    public CentralBankController(
            TransactionRepository transactionRepository, CentralBankService centralBankService
    ) {
        this.transactionRepository = transactionRepository;
        this.centralBankService = centralBankService;
    }

    @PostMapping("/transaction")
    public ResponseEntity<Long> initiateTransaction() throws InterruptedException, ExecutionException {
        // Create the accounts. Hard-coded for the convenience.
        String from = "1";
        String to = "2";
        double amount = 50;
        centralBankService.createTwoAccounts(from, to, 100);

        // Create and save transaction
        Transaction transaction = new Transaction();
        transaction.setFromAccount(from);
        transaction.setToAccount(to);
        transaction.setAmount(amount);
        transaction.setStatus(OPEN);
        transaction = transactionRepository.save(transaction);

        // Prepare Phase
        boolean prepareSuccess = centralBankService.prepareTransaction(transaction.getId(), from, to, amount);

        if (prepareSuccess) {
            // Commit Phase
            boolean commitSuccess = centralBankService.commitTransaction(transaction.getId());
            transaction.setStatus(COMMITTED);
            if (commitSuccess) {
                transaction.setStatus(SUCCESS);
            } else {
                centralBankService.rollbackTransaction(transaction.getId());
                transaction.setStatus(FAILED);
            }
        } else {
            centralBankService.rollbackTransaction(transaction.getId());
            transaction.setStatus(FAILED);
        }

        transactionRepository.save(transaction);
        return ResponseEntity.ok(transaction.getId());
    }


}
