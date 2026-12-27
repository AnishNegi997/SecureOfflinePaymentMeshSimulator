package com.demo.upimesh.service;

import com.demo.upimesh.crypto.HashCipherTextService;
import com.demo.upimesh.crypto.HybridDecryptionService;
import com.demo.upimesh.dto.IngestResultDto;
import com.demo.upimesh.model.MeshPacket;
import com.demo.upimesh.model.PaymentInstruction;
import com.demo.upimesh.model.Transaction;
import org.springframework.stereotype.Service;

import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

/**
 * Orchestrates the full server-side pipeline for one inbound packet from a
 * bridge node:
 *
 *   1. Hash the ciphertext.
 *   2. Try to claim that hash via the idempotency cache.
 *      - If already claimed: this is a duplicate. Drop it.
 *   3. Decrypt the ciphertext with the server's private key.
 *      - If decryption fails: tampered or junk. Reject.
 *   4. Check freshness — reject if signedAt is too old (replay protection).
 *   5. Hand off to SettlementService for the actual debit/credit.
 */

@Service
public class BridgeIngestionService {

    private HashCipherTextService hashCipherTextService;
    private IdempotencyService idempotencyService;
    private HybridDecryptionService decryptionService;
    private FreshnessValidator freshnessValidator;
    private SettlementService settlementService;

    public BridgeIngestionService(HashCipherTextService hashCipherTextService,
                                  IdempotencyService idempotencyService,
                                  HybridDecryptionService decryptionService,
                                  FreshnessValidator freshnessValidator,
                                  SettlementService settlementService){
        this.hashCipherTextService = hashCipherTextService;
        this.idempotencyService = idempotencyService;
        this.decryptionService = decryptionService;
        this.freshnessValidator = freshnessValidator;
        this.settlementService = settlementService;
    }

    public IngestResultDto ingest(MeshPacket meshPacket, String bridgeNodeId, int hopCount){
        try {
            // 1. get the packet hash from the meshPacket
            String packetHash = hashCipherTextService.hashCiphertext(meshPacket.getCiphertext());

            //2. check for Idempotency (check if the packet already exists)
            if(!idempotencyService.claim(packetHash)){
                return IngestResultDto.duplicate(packetHash);
            }

            // 3. decrypt the cipher text
            PaymentInstruction instruction;
            try {
                instruction = decryptionService.decrypt(meshPacket.getCiphertext());
            } catch (Exception e) {
                return IngestResultDto.invalid(packetHash,"decryption_failed");
            }

            // 4. Freshness check (replay attack protection)
            try {
                freshnessValidator.validate(instruction);
            }catch (Exception e){
                return IngestResultDto.invalid(packetHash,e.getMessage());
            }


            //5. settle the final transaction
            Transaction transaction = settlementService.settle(instruction,packetHash,bridgeNodeId,hopCount);
            return IngestResultDto.settled(packetHash,transaction);


        } catch (Exception e) {
            return IngestResultDto.invalid("?","internal_error : " + e.getMessage());
        }
    }

}
