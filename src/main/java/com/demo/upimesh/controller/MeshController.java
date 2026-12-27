package com.demo.upimesh.controller;

import com.demo.upimesh.dto.GossipResult;
import com.demo.upimesh.dto.MeshFlushDto;
import com.demo.upimesh.dto.MeshStateDto;
import com.demo.upimesh.service.IdempotencyService;
import com.demo.upimesh.service.MeshSimulatorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/mesh")
public class MeshController {

    private MeshSimulatorService meshSimulatorService;
    private IdempotencyService idempotencyService;
    public MeshController(MeshSimulatorService meshSimulatorService,
                          IdempotencyService idempotencyService){
        this.meshSimulatorService = meshSimulatorService;
        this.idempotencyService = idempotencyService;
    }

    @GetMapping("/state")
    public ResponseEntity<MeshStateDto> getSeshState(){
        MeshStateDto responseDto = meshSimulatorService.getMeshState();
        return ResponseEntity.ok(responseDto);
    }

    @PostMapping("/gossip")
    public ResponseEntity<GossipResult> gossip(){
        GossipResult result = meshSimulatorService.gossipOnce();
        return ResponseEntity.ok(result);
    }

    /**
     * "All bridge nodes simultaneously walk outside and get 4G."
     * They all upload everything they hold to /api/bridge/ingest.
     *
     * THIS is the moment the duplicate-storm idempotency case is tested:
     * if multiple bridge nodes hold the same packet, the server gets multiple
     * concurrent POSTs of the same ciphertext, and only one should settle.
     */

    // submits the packet hold by bridge device to the backend for processing
    @PostMapping("/flush")
    public ResponseEntity<MeshFlushDto> meshFlush(){
        MeshFlushDto meshFlushDto = meshSimulatorService.meshFlush();
        return ResponseEntity.ok(meshFlushDto);
    }

    @PostMapping("/reset")
    public Map<String,Object> meshReset(){
        meshSimulatorService.resetMesh();
        idempotencyService.clear();

        return Map.of("status","mesh and idempotency cache cleared");
    }

}
