package com.demo.upimesh.controller;

import com.demo.upimesh.crypto.ServerKeyHolder;
import org.springframework.data.util.Pair;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.security.KeyPair;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Map;

@RestController
@RequestMapping("/api/server-key")
public class ServerKeyController {

    private ServerKeyHolder serverKeyHolder;

    public ServerKeyController(ServerKeyHolder serverKeyHolder){
        this.serverKeyHolder = serverKeyHolder;
    }


    @GetMapping
    public ResponseEntity<Map<String,String>> getServerKey(){

        Map<String,String>mp = Map.of(
                "public key" , serverKeyHolder.getPublicKeyBase64(),
                "algorithm", "RSA-2048 / OAEP-SHA256",
                "hybridScheme", "RSA-OAEP encrypts an AES-256-GCM session key"
        );

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(mp);

    }
}
