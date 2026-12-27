package com.demo.upimesh.service;

import com.demo.upimesh.model.Account;
import com.demo.upimesh.model.PaymentInstruction;
import com.demo.upimesh.model.Transaction;
import com.demo.upimesh.repository.AccountRepository;
import com.demo.upimesh.repository.TransactionRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;

// purpose of settlement service ----> perform actual transaction (ledger update)
// Both credit and debit should happen at same time or neither (use Transaction)

// @Version ---> OptimisticLocking --- if two threads somehow passed the idempotency check.
// and both try to debit at same time
// the second thread will fail with OptimisticLockException rather than corrupting the balance.
@Service
public class SettlementService {

    private AccountRepository accountRepository;
    private TransactionRepository transactionRepository;

    public SettlementService(AccountRepository accountRepository,
                             TransactionRepository transactionRepository){

        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public Transaction settle(PaymentInstruction instruction, String packetHash, String bridgeNodeId, int hopCount){

        Account sender = accountRepository.findByVpa(instruction.getSenderVpa());
        if(sender == null){
            throw new IllegalArgumentException("Sender account not found");
        }

        Account receiver = accountRepository.findByVpa(instruction.getReceiverVpa());
        if(receiver == null){
            throw new IllegalArgumentException("Receiver account not found");
        }

        BigDecimal amount = instruction.getAmount();
        sender.validateAmount(amount); // throws the exception if amount is invalid

        if(sender.getBalance().compareTo(amount) < 0){
            return recordRejected(instruction,packetHash,bridgeNodeId,hopCount);
        }

        // updating balance
        sender.setBalance(sender.getBalance().subtract(amount));
        receiver.setBalance(receiver.getBalance().add(amount));

        // updating the accounts
        accountRepository.save(sender);
        accountRepository.save(receiver);

        Transaction transaction = new Transaction(
                packetHash,
                instruction.getSenderVpa(),
                instruction.getReceiverVpa(),
                instruction.getAmount(),
                Instant.ofEpochMilli(instruction.getSignedAt()),
                bridgeNodeId,
                Transaction.Status.SETTLED,
                hopCount,
                Instant.now()
        );

        // saving the transaction
        transactionRepository.save(transaction);

        return transaction;
    }

    private Transaction recordRejected(PaymentInstruction instruction,String packetHash,String bridgeNodeId, int hopCount){
        Transaction transaction = new Transaction(
                packetHash,
                instruction.getSenderVpa(),
                instruction.getReceiverVpa(),
                instruction.getAmount(),
                Instant.ofEpochMilli(instruction.getSignedAt()),
                bridgeNodeId,
                Transaction.Status.REJECTED,
                hopCount,
                Instant.now()
        );

        transactionRepository.save(transaction);

        return transaction;
    }

}
