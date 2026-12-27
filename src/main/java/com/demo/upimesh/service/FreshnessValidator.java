package com.demo.upimesh.service;

import com.demo.upimesh.model.PaymentInstruction;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;

// This FreshnessValidator is used to prevent the replay attack
// if a outdated packet reaches to the server it discards it
// if a future dated packet (except a fixed window gap) occurs it discards that as well
@Component
public class FreshnessValidator {

    @Value("${upi.mesh.packet-max-age-seconds:86400}")
    private long maxAgeSeconds;

    public void validate(PaymentInstruction paymentInstruction){

        long currAgeMilisec = Instant.now().toEpochMilli() - paymentInstruction.getSignedAt();

        if (currAgeMilisec > maxAgeSeconds * 1000){
            throw new IllegalArgumentException("stale_packet");
        }
        else if (currAgeMilisec < -300_000){
            throw new IllegalArgumentException("future_dated");
        }

    }
}
