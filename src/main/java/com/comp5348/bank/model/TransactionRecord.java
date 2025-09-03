package com.comp5348.bank.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
@Entity
public class TransactionRecord {
    private String accountId;
    @Id
    private Long transactionId;
    private double amount;

    @Enumerated(EnumType.STRING)
    private TransactionStatus status;

    public TransactionRecord() {}
}

