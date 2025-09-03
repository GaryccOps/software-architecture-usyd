package com.comp5348.bank.rpc;

import com.comp5348.bank.Bank;
import com.comp5348.bank.Bank.CreateAccountRequest;
import com.comp5348.bank.Bank.CreateAccountResponse;
import com.comp5348.bank.Bank.PrepareRequest;
import com.comp5348.bank.Bank.PrepareResponse;
import com.comp5348.bank.BankServiceGrpc;
import com.comp5348.bank.model.Account;
import com.comp5348.bank.model.TransactionRecord;
import com.comp5348.bank.model.TransactionStatus;
import com.comp5348.bank.repository.AccountRepository;
import com.comp5348.bank.repository.TransactionRecordRepository;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;

import static com.comp5348.bank.Bank.PrepareRequest.Action.ADD_BALANCE;
import static com.comp5348.bank.Bank.PrepareRequest.Action.REDUCE_BALANCE;

@GrpcService
public class BankRPCService extends BankServiceGrpc.BankServiceImplBase {
    private final AccountRepository accountRepository;
    private final TransactionRecordRepository transactionRecordRepository;

    public BankRPCService(AccountRepository accountRepository, TransactionRecordRepository transactionRecordRepository) {
        this.accountRepository = accountRepository;
        this.transactionRecordRepository = transactionRecordRepository;
    }

    @Override
    public void createAccount(CreateAccountRequest request, StreamObserver<CreateAccountResponse> responseObserver) {
        // Check if the account already exists
        if (accountRepository.existsById(request.getAccountId())) {
            responseObserver.onNext(CreateAccountResponse.newBuilder().setStatus("Account already exists").build());
            responseObserver.onCompleted();
            return;
        }

        // Create a new account with the provided account ID and initial balance
        Account newAccount = new Account();
        newAccount.setAccountId(request.getAccountId());
        newAccount.setBalance(request.getInitialBalance());

        // Save the new account in the database
        accountRepository.save(newAccount);
        responseObserver.onNext(CreateAccountResponse.newBuilder().setStatus("Account created successfully").build());
        responseObserver.onCompleted();
    }

    @Override
    public void prepare(PrepareRequest request, StreamObserver<PrepareResponse> responseObserver) {
        TransactionRecord transactionRecord = new TransactionRecord();
        transactionRecord.setAccountId(request.getAccountId());
        transactionRecord.setTransactionId(request.getTransactionId());
        if (request.getAction() == REDUCE_BALANCE) {
            transactionRecord.setAmount(-request.getMoney());
        } else if (request.getAction() == ADD_BALANCE) {
            transactionRecord.setAmount(request.getMoney());
        }
        transactionRecord.setStatus(TransactionStatus.PENDING);

        Account acc = accountRepository.findById(request.getAccountId()).orElse(null);
        if (acc == null) {
            transactionRecord.setStatus(TransactionStatus.FAILURE);
            transactionRecordRepository.save(transactionRecord);

            responseObserver.onNext(PrepareResponse.newBuilder().setSuccess(false).build());
            responseObserver.onCompleted();
            return;
        }

        if (request.getAction() == REDUCE_BALANCE && acc.getBalance() >= request.getMoney()) {
            transactionRecord.setStatus(TransactionStatus.PENDING);
        } else if (request.getAction() == ADD_BALANCE) {
            transactionRecord.setStatus(TransactionStatus.PENDING);
        } else {
            transactionRecord.setStatus(TransactionStatus.FAILURE);
        }

        transactionRecordRepository.save(transactionRecord);
        if (transactionRecord.getStatus() == TransactionStatus.PENDING) {
            responseObserver.onNext(PrepareResponse.newBuilder().setSuccess(true).build());
            responseObserver.onCompleted();
            return;
        }

        responseObserver.onNext(PrepareResponse.newBuilder().setSuccess(false).build());
        responseObserver.onCompleted();
    }

    @Override
    public void commit(Bank.CommitRequest request, StreamObserver<Bank.CommitResponse> responseObserver) {
        TransactionRecord transactionRecord = transactionRecordRepository.findByTransactionId(request.getTransactionId()).orElse(null);
        if (transactionRecord == null) {
            responseObserver.onNext(Bank.CommitResponse.newBuilder().setSuccess(false).build());
            responseObserver.onCompleted();
            return;
        }

        Account acc = accountRepository.findById(transactionRecord.getAccountId()).orElse(null);
        if (acc == null) {
            transactionRecord.setStatus(TransactionStatus.FAILURE);
            transactionRecordRepository.save(transactionRecord);

            responseObserver.onNext(Bank.CommitResponse.newBuilder().setSuccess(false).build());
            responseObserver.onCompleted();
            return;
        }

        acc.setBalance(acc.getBalance() + transactionRecord.getAmount());
        transactionRecord.setStatus(TransactionStatus.SUCCESS);
        transactionRecordRepository.save(transactionRecord);
        accountRepository.save(acc);

        responseObserver.onNext(Bank.CommitResponse.newBuilder().setSuccess(true).build());
        responseObserver.onCompleted();
    }

    //TODO 1: uncomment this
    @Override
    public void rollback(Bank.RollbackRequest request, StreamObserver<Bank.RollbackResponse> responseObserver) { // TODO: define the parameters to be parsed into this function
        TransactionRecord transactionRecord = transactionRecordRepository.findByTransactionId(request.getTransactionId()).orElse(null); // TODO: replace this 1L
        if (transactionRecord == null) {
            // TODO: implement this logic, rollback failed
            responseObserver.onNext(Bank.RollbackResponse.newBuilder().setSuccess(false).build());
            responseObserver.onCompleted();
        }


        Account acc = accountRepository.findById(transactionRecord.getAccountId()).orElse(null); // TODO: replace this "1"
        if (acc == null) {
            // TODO: implement this logic, rollback failed
            responseObserver.onNext(Bank.RollbackResponse.newBuilder().setSuccess(false).build());
            responseObserver.onCompleted();
        }

        if (transactionRecord.getStatus() == TransactionStatus.FAILURE) {
            // TODO: implement this logic
            responseObserver.onNext(Bank.RollbackResponse.newBuilder().setSuccess(true).build());
            responseObserver.onCompleted();
            return;
        } else if (transactionRecord.getStatus() == TransactionStatus.PENDING) {
            // TODO: implement this logic
            transactionRecord.setStatus(TransactionStatus.FAILURE);
            transactionRecordRepository.save(transactionRecord);

            responseObserver.onNext(Bank.RollbackResponse.newBuilder().setSuccess(false).build());
            responseObserver.onCompleted();
            return;
        } else if (transactionRecord.getStatus() == TransactionStatus.SUCCESS) {
            // TODO: implement this logic
            transactionRecord.setStatus(TransactionStatus.FAILURE);
            transactionRecordRepository.save(transactionRecord);
            acc.setBalance(acc.getBalance() - transactionRecord.getAmount());
            accountRepository.save(acc);
            responseObserver.onNext(Bank.RollbackResponse.newBuilder().setSuccess(false).build());
            responseObserver.onCompleted();
        }
        responseObserver.onNext(Bank.RollbackResponse.newBuilder().setSuccess(false).build());
        responseObserver.onCompleted();
    }
}
