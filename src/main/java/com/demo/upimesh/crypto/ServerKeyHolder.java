package com.demo.upimesh.crypto;

// Generate an RSA public/private key pair (KeyPair Generator)
// Provide the public key for encryption
// keep the private key for decryption

// in production, private key will be in HSM(Hardware Security Module)
// or at least a KMS like AWS KMS / HashiCorp vault. Never in jar or source.

// For demo we generate fresh key-pair everytime on startup.
// the Public key is provided via ---> /api/server-key (so sender (simulator) can use it to encrypt payload


import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;

import java.security.*;
import java.util.Base64;

@Component
public class ServerKeyHolder {

    private KeyPair keyPair;

    // generate RSA KeyPair during bean initialization
    @PostConstruct
    public void init() throws NoSuchAlgorithmException {
        KeyPairGenerator keyPairGenerator = KeyPairGenerator.getInstance("RSA");
        keyPairGenerator.initialize(2048); // here 2048 means key will be generated as modulus of 2048 bits or it can be of 256 bytes

        keyPair = keyPairGenerator.generateKeyPair();
    }

    public PublicKey getPublicKey(){
        return keyPair.getPublic();
    }

    public PrivateKey getPrivateKey(){
        return keyPair.getPrivate();
    }

    public String getPublicKeyBase64(){
        return Base64.getEncoder().encodeToString(keyPair.getPublic().getEncoded());
    }



}
