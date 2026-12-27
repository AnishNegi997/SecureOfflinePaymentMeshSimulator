package com.demo.upimesh.crypto;

import com.demo.upimesh.model.PaymentInstruction;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource;
import java.nio.ByteBuffer;
import java.security.*;
import java.security.spec.MGF1ParameterSpec;
import java.util.Base64;


// Hybrid Encryption --> same pattern used by TLS, PGP (Pretty Good Privacy - cryptographic technique,Signal, etc.

// why hybrid ?
// RSA can only encrypt small data (245 bytes for a 2048-bit key)
// And the payment instruction (JSON) might be 300 bytes and more and it may include device certificates and signatures which will increase more size.
// Solution ---> Generate a fresh AES Key per packet, encrypt JSON with AES-GCM (fast + authenticated),
// then we will just encrypt the AES key with the RSA OAEP public key

// wire format (after base64 encoding):
// Hybrid Encryption format =  [encrypted AES Key, 12 Bytes GCM IV (NONCE), Ciphertext + 16 byte auth tag]

// AES-GCM is authenticated encryption: any single-bit temper with cipher text casues decryption to fail with an exception.


@Service
public class HybridEncryptionService {

    private static int AES_KEY_BITS = 256;
    private static int GCM_IV_BYTES = 12; // nonce / gcm iv size
    private static int GCM_TAG_BITS = 128; // authTag size

    private String AES_TRANSFORMATION = "AES/GCM/NoPadding";
    private String RSA_TRANSFORMATION = "RSA/ECB/OAEPWithSHA-256AndMGF1Padding";

    private ObjectMapper json = new ObjectMapper();
    private SecureRandom sr = new SecureRandom();

    public String encrypt(PaymentInstruction paymentInstruction, PublicKey serverPublicKey) throws NoSuchAlgorithmException, NoSuchPaddingException, InvalidAlgorithmParameterException, InvalidKeyException, IllegalBlockSizeException, BadPaddingException {

        //1. get input in bytes
        byte[] plainText = json.writeValueAsBytes(paymentInstruction);

        //2.  get aes key using keyGenerator
        KeyGenerator keyGenerator = KeyGenerator.getInstance("AES");
        keyGenerator.init(AES_KEY_BITS);
        SecretKey aesKey = keyGenerator.generateKey();

        //3. GCM IV (nONCE)
        byte[] iv = new byte[GCM_IV_BYTES];
        sr.nextBytes(iv);

        //4. encrypting the payload with aes
        Cipher aes = Cipher.getInstance(AES_TRANSFORMATION);
        // for encryption aes need { aesKey,(size of auth/GCM tag +  IV ), plain text}
        aes.init(Cipher.ENCRYPT_MODE,aesKey,new GCMParameterSpec(GCM_TAG_BITS,iv));
        // the aesCipherText will have ---> (cipherText + authTag)
        byte[] aesCipherText = aes.doFinal(plainText);

        //5. Encrypt the aes key with RSA-OAEP...public key
        Cipher rsa = Cipher.getInstance(RSA_TRANSFORMATION);
        OAEPParameterSpec oaepParameterSpec = new OAEPParameterSpec(
                "SHA-256",
                "MGF1",
                MGF1ParameterSpec.SHA256,
                PSource.PSpecified.DEFAULT
        );
        rsa.init(Cipher.ENCRYPT_MODE,serverPublicKey,oaepParameterSpec);
        byte[] encryptedAesKey = rsa.doFinal(aesKey.getEncoded());

        //4. Pack them together
        // [EncryptedAESKey][IV][AESCipherText + tag]

        ByteBuffer buffer = ByteBuffer.allocate(encryptedAesKey.length + iv.length + aesCipherText.length);
        buffer.put(encryptedAesKey);
        buffer.put(iv);
        buffer.put(aesCipherText);

        // convert the buffer array to encoded string and return it
        return Base64.getEncoder().encodeToString(buffer.array());


    }
}
