package com.demo.upimesh.service;

import com.demo.upimesh.crypto.HybridEncryptionService;
import com.demo.upimesh.crypto.ServerKeyHolder;
import com.demo.upimesh.model.Account;
import com.demo.upimesh.model.MeshPacket;
import com.demo.upimesh.model.PaymentInstruction;
import com.demo.upimesh.repository.AccountRepository;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import java.math.BigDecimal;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.UUID;

// HelperService: 1. create the demo accounts at start ( we can also create our own accounts by going to endpoint /api/accounts/create
//                2. Simulates the sender phone and creates an encrypted packet flow

@Service
public class DemoService {

    private int DEFAULT_TTL = 5;

    private AccountRepository accountRepository;
    private HybridEncryptionService encryptionService;
    private ServerKeyHolder serverKey;

    public DemoService(AccountRepository accountRepository,
                       HybridEncryptionService encryptionService,
                       ServerKeyHolder serverKey){
        this.accountRepository = accountRepository;
        this.encryptionService = encryptionService;
        this.serverKey = serverKey;
    }

    @PostConstruct
    public void seedAccounts(){
        if(accountRepository.count()==0){
            accountRepository.save(new Account("alice@demo", "Alice",   new BigDecimal("5000.00")));
            accountRepository.save(new Account("bob@demo",   "Bob",     new BigDecimal("1000.00")));
            accountRepository.save(new Account("carol@demo", "Carol",   new BigDecimal("2500.00")));
            accountRepository.save(new Account("dave@demo",  "Dave",    new BigDecimal("500.00")));
        }
    }

    /**
     * Simulates the sender's phone:
     *   1. get the payment instruction
     *   2. Encrypt with the server's public key (hybrid RSA+AES).
     *   3. Wrap in a MeshPacket with TTL.
     *
     * In a real Android app, this exact code (minus the server-side reference)
     * would run on the phone. The phone would have already cached the server's
     * public key during a previous online session.
     */

    public MeshPacket createPacket(PaymentInstruction paymentInstruction) throws InvalidAlgorithmParameterException, NoSuchPaddingException, IllegalBlockSizeException, NoSuchAlgorithmException, BadPaddingException, InvalidKeyException {
        //1. encrypt
        String ciphertext = encryptionService.encrypt(paymentInstruction, serverKey.getPublicKey());

        //2. create MeshPacket
        MeshPacket meshPacket = new MeshPacket(
                UUID.randomUUID().toString(),
                DEFAULT_TTL,
                Instant.now().toEpochMilli(),
                ciphertext
        );

        return meshPacket;
    }


}
