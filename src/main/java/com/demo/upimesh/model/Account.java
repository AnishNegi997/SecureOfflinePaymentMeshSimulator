package com.demo.upimesh.model;

import com.demo.upimesh.exception.InsufficientBalanceException;
import com.demo.upimesh.exception.InvalidAmountException;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import javax.naming.InsufficientResourcesException;
import java.math.BigDecimal;

@Entity
@Getter
@Setter
@NoArgsConstructor

@Table(name = "Accounts")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @Column(unique = true,nullable = false)
    private String vpa; // virtual payment address (ex: anish@oksbi)

    @Column(nullable = false)
    private String holderName;

    @Column(nullable = false, precision = 19,scale = 2)
    private BigDecimal balance;


    @Version // optimistic locking --> detects the concurrent conflicting updates
             // it detects conflicting modifications.
    @Setter(AccessLevel.NONE)
    private Long version;

    public Account(String vpa, String holderName, BigDecimal balance) {
        this.vpa = vpa;
        this.holderName = holderName;
        this.balance = balance;
    }

    public void deposit(BigDecimal amount){
        validateAmount(amount);

        balance = balance.add(amount);
    }

    public void withdraw(BigDecimal amount){

        validateAmount(amount);

        if(amount.compareTo(balance) > 0){
            throw new InsufficientBalanceException("Insufficient funds");
        }

        balance = balance.subtract(amount);
    }

    public void validateAmount(BigDecimal amount){
        if(amount==null || amount.signum()<=0){
            throw new InvalidAmountException("Amount must be greater than 0");
        }

    }
}
