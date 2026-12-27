package com.demo.upimesh.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PaymentInstruction {

    private String senderVpa;
    private String receiverVpa;
    private BigDecimal amount;
    private String pinHash; // the Pin is hashed and stored (pin for verification)
    private String nonce; // Random string / number used only once to prevent replay attach (UUID, Unique per payment intent)
    private Long signedAt; // epoch time (means time is represented as number) miliseconds
}
