package com.comp5348.centralbank.service;

import com.comp5348.bank.Bank;
import com.comp5348.bank.BankServiceGrpc;
import net.devh.boot.grpc.client.inject.GrpcClient;
import org.springframework.stereotype.Service;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

import static com.comp5348.bank.Bank.PrepareRequest.Action.ADD_BALANCE;
import static com.comp5348.bank.Bank.PrepareRequest.Action.REDUCE_BALANCE;

@Service
public class CentralBankService {
    @GrpcClient("bank1")
    BankServiceGrpc.BankServiceFutureStub bank1Stub;

    @GrpcClient("bank2")
    BankServiceGrpc.BankServiceFutureStub bank2Stub;

    public void createTwoAccounts(String accountId1, String accountId2, double amount)  throws InterruptedException, ExecutionException {
        // Create accounts if they don't already exist.
        Future<?> createAccount1Future = bank1Stub.createAccount(Bank.CreateAccountRequest.newBuilder()
                .setAccountId(accountId1)
                .setInitialBalance(amount)
                .build());
        Future<?> createAccount2Future = bank2Stub.createAccount(Bank.CreateAccountRequest.newBuilder()
                .setAccountId(accountId2)
                .setInitialBalance(amount)
                .build());
        // Ignore response: continue if the account already exists.
        createAccount1Future.get();
        createAccount2Future.get();
    }

    public boolean prepareTransaction(Long transactionId, String from, String to, double amount) {
        // Prepare requests to both banks
        Future<Bank.PrepareResponse> bank1ResponseFuture = bank1Stub.prepare(Bank.PrepareRequest.newBuilder()
                .setAccountId(from)
                .setMoney(amount)
                .setAction(REDUCE_BALANCE)
                .setTransactionId(transactionId)
                .build());
        Future<Bank.PrepareResponse> bank2ResponseFuture = bank2Stub.prepare(Bank.PrepareRequest.newBuilder()
                .setAccountId(to)
                .setMoney(amount)
                .setAction(ADD_BALANCE)
                .setTransactionId(transactionId)
                .build());

        Bank.PrepareResponse bank1Response;
        Bank.PrepareResponse bank2Response;
        try {
            bank1Response = bank1ResponseFuture.get();
            bank2Response = bank2ResponseFuture.get();
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException(e);
        }
        return bank1Response.getSuccess() && bank2Response.getSuccess();
    }

    public boolean commitTransaction(Long transactionId) {
        // Commit requests to both banks
        Future<Bank.CommitResponse> bank1ResponseFuture = bank1Stub.commit(Bank.CommitRequest.newBuilder()
                .setTransactionId(transactionId)
                .build());
        Future<Bank.CommitResponse> bank2ResponseFuture = bank2Stub.commit(Bank.CommitRequest.newBuilder()
                .setTransactionId(transactionId)
                .build());

        Bank.CommitResponse bank1Response;
        Bank.CommitResponse bank2Response;
        try {
            bank1Response = bank1ResponseFuture.get();
            bank2Response = bank2ResponseFuture.get();
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException(e);
        }
        return bank1Response.getSuccess() && bank2Response.getSuccess();
    }

    public void rollbackTransaction(Long transactionId) throws ExecutionException, InterruptedException {
        // TODO: call bank1Stub.rollback and bank2Stub.rollback to perform rollback on both banks.
        // Commit requests to both banks
        Future<Bank.RollbackResponse> bank1ResponseFuture = bank1Stub.rollback(Bank.RollbackRequest.newBuilder()
                .setTransactionId(transactionId)
                .build());
        Future<Bank.RollbackResponse> bank2ResponseFuture = bank2Stub.rollback(Bank.RollbackRequest.newBuilder()
                .setTransactionId(transactionId)
                .build());
        bank1ResponseFuture.get();
        bank2ResponseFuture.get();
        }
}
