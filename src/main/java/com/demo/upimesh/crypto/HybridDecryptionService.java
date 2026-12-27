package com.demo.upimesh.crypto;

import com.demo.upimesh.model.PaymentInstruction;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import javax.crypto.*;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource;
import javax.crypto.spec.SecretKeySpec;
import java.nio.ByteBuffer;
import java.security.InvalidAlgorithmParameterException;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.MGF1ParameterSpec;
import java.util.Base64;

@Service
public class HybridDecryptionService {

    private ServerKeyHolder serverKeyHolder;
    public HybridDecryptionService(ServerKeyHolder serverKeyHolder){
        this.serverKeyHolder = serverKeyHolder;
    }

    private static int AES_KEY_BITS = 256;
    private static int GCM_IV_BYTES = 12; // nonce / gcm iv size
    private static int GCM_TAG_BITS = 128; // authTag size
    private static int RSA_ENCRYPTED_AES_KEY_BYTES = 256; // RSA-2048 generates 256 bytes

    private String AES_TRANSFORMATION = "AES/GCM/NoPadding";
    private String RSA_TRANSFORMATION = "RSA/ECB/OAEPWithSHA-256AndMGF1Padding";

    private ObjectMapper json = new ObjectMapper();


    public PaymentInstruction decrypt(String base64CipherText) throws NoSuchPaddingException, NoSuchAlgorithmException, InvalidAlgorithmParameterException, InvalidKeyException, IllegalBlockSizeException, BadPaddingException {
        //1. convert the CiphterText to byte
        byte[] all = Base64.getDecoder().decode(base64CipherText);

        //2. Check for structure (EncryptedAeskey + IV + Authtag) in bytes bareminimum
        if(all.length < (RSA_ENCRYPTED_AES_KEY_BYTES + GCM_IV_BYTES + (GCM_TAG_BITS/8))){
            throw new IllegalArgumentException("CipherTextTooShort");
        }

        //3. extract the EncryptedAesKey, IV , aesCipherText from the byte array
        byte[] encryptedAesKey = new byte[RSA_ENCRYPTED_AES_KEY_BYTES];
        byte[] iv = new byte[GCM_IV_BYTES];
        byte[] aesCipherText = new byte[all.length - RSA_ENCRYPTED_AES_KEY_BYTES - GCM_IV_BYTES];

        ByteBuffer buffer = ByteBuffer.wrap(all);
        buffer.get(encryptedAesKey);
        buffer.get(iv);
        buffer.get(aesCipherText);

        //4. Decrypt encrypted Aes key using private key
        Cipher rsa = Cipher.getInstance(RSA_TRANSFORMATION);
        OAEPParameterSpec oaepParameterSpec = new OAEPParameterSpec(
                "SHA-256",
                "MGF1",
                MGF1ParameterSpec.SHA256,
                PSource.PSpecified.DEFAULT
        );
        rsa.init(Cipher.DECRYPT_MODE,serverKeyHolder.getPrivateKey(),oaepParameterSpec);
        byte[] decryptedAesKeyBytes = rsa.doFinal(encryptedAesKey);

        // store the secretKey in original form
        SecretKey decryptedAeskey = new SecretKeySpec(decryptedAesKeyBytes,"AES");

        //5. decrypt the ciphertext and verify the auth tag
        Cipher aes = Cipher.getInstance(AES_TRANSFORMATION);
        aes.init(Cipher.DECRYPT_MODE,decryptedAeskey,new GCMParameterSpec(GCM_TAG_BITS,iv));
        byte[] plainText = aes.doFinal(aesCipherText);

        return json.readValue(plainText,PaymentInstruction.class);
    }
}
