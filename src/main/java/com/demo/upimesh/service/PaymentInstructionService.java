package com.demo.upimesh.service;

import com.demo.upimesh.crypto.HashCipherTextService;
import com.demo.upimesh.dto.PaymentInstructionDto;
import com.demo.upimesh.model.PaymentInstruction;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.UUID;

@Service
public class PaymentInstructionService {

    private HashCipherTextService hashCipherTextService;
    public PaymentInstructionService(HashCipherTextService hashCipherTextService){
        this.hashCipherTextService = hashCipherTextService;
    }

    public PaymentInstruction createPaymentInstruction(PaymentInstructionDto paymentInstructionDto) throws NoSuchAlgorithmException {

        String pinHash = hashCipherTextService.hashCiphertext(Integer.toString(paymentInstructionDto.getPin()));

        PaymentInstruction paymentInstruction = new PaymentInstruction();

        paymentInstruction.setSenderVpa(paymentInstructionDto.getSenderVpa());
        paymentInstruction.setReceiverVpa(paymentInstructionDto.getReceiverVpa());
        paymentInstruction.setAmount(paymentInstructionDto.getAmount());
        paymentInstruction.setNonce(UUID.randomUUID().toString());
        paymentInstruction.setSignedAt(Instant.now().toEpochMilli());
        paymentInstruction.setPinHash(pinHash);

        return  paymentInstruction;
    }

}
