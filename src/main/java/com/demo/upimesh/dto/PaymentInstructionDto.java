package com.demo.upimesh.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PaymentInstructionDto {

    private String senderVpa;
    private String receiverVpa;
    private BigDecimal amount;

    @NotBlank(message = "Please Enter 6 digit pin")
    @Pattern(regexp = "^[0-9]{6}$")
    private int pin;

    private String senderDevice;

}
