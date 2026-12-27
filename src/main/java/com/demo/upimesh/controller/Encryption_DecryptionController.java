package com.demo.upimesh.controller;

import com.demo.upimesh.crypto.HybridDecryptionService;
import com.demo.upimesh.crypto.HybridEncryptionService;
import com.demo.upimesh.crypto.ServerKeyHolder;
import com.demo.upimesh.model.PaymentInstruction;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.crypto.BadPaddingException;
import javax.crypto.IllegalBlockSizeException;
import javax.crypto.NoSuchPaddingException;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;

@RestController
@RequestMapping("/api/payment-instruction")
public class Encryption_DecryptionController {

    private HybridEncryptionService encryptionService;
    private HybridDecryptionService decryptionService;
    private ServerKeyHolder serverKeyHolder;
    public Encryption_DecryptionController(HybridEncryptionService encryptionService,
                                           ServerKeyHolder serverKeyHolder,
                                           HybridDecryptionService decryptionService){
        this.encryptionService = encryptionService;
        this.decryptionService = decryptionService;
        this.serverKeyHolder = serverKeyHolder;
    }

    @PostMapping("/encrypt")
    public ResponseEntity<String> encrypt(@RequestBody PaymentInstruction paymentInstruction) throws InvalidAlgorithmParameterException, NoSuchPaddingException, IllegalBlockSizeException, NoSuchAlgorithmException, BadPaddingException, InvalidKeyException {
        String encryptedString = encryptionService.encrypt(paymentInstruction,serverKeyHolder.getPublicKey());

        return ResponseEntity.ok(encryptedString);
    }

    @PostMapping("/decrypt")
    public ResponseEntity<PaymentInstruction> decrypt(@RequestBody String cipherText) throws InvalidAlgorithmParameterException, NoSuchPaddingException, IllegalBlockSizeException, NoSuchAlgorithmException, BadPaddingException, InvalidKeyException {
         PaymentInstruction paymentInstruction = decryptionService.decrypt(cipherText);
        return ResponseEntity.ok(paymentInstruction);
    }


}
