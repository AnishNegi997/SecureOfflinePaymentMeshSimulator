package com.demo.upimesh.crypto;

import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@Service
public class HashCipherTextService {

    // we are hashing the ciphertext to use as idempotency key,
    // we are not using packetId because it can be rewritten by intermediatory
    // but they cannot forge the ciphertext.
    // Two delivered copies of the same packet will have same cipher text so we can easily discard other.


    public String hashCiphertext (String base64Ciphertext) throws NoSuchAlgorithmException {
        MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
        byte[] hash = sha256.digest(base64Ciphertext.getBytes());
        StringBuilder hex = new StringBuilder();
        for(byte b : hash){
            hex.append(String.format("%02x",b));
        }

        return hex.toString();
    }
}
