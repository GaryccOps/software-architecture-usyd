package com.comp5348.bank.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
@Entity
public class Account {
    @Id
    private String accountId;
    private double balance;
}

