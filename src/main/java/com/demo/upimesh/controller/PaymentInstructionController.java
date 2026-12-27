package com.demo.upimesh.controller;

import com.demo.upimesh.dto.PaymentInstructionDto;
import com.demo.upimesh.model.PaymentInstruction;
import com.demo.upimesh.service.PaymentInstructionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.NoSuchAlgorithmException;

@RestController
@RequestMapping("/api/payment-instruction")
public class PaymentInstructionController {

    private PaymentInstructionService paymentInstructionService;
    private  PaymentInstructionController(PaymentInstructionService paymentInstructionService){
        this.paymentInstructionService = paymentInstructionService;
    }

    @PostMapping
    public ResponseEntity<PaymentInstruction> createPaymentInstruction(@RequestBody PaymentInstructionDto paymentInstructionDto) throws NoSuchAlgorithmException {
        PaymentInstruction paymentInstruction = paymentInstructionService.createPaymentInstruction(paymentInstructionDto);
        return ResponseEntity.ok(paymentInstruction);
    }
}
