package com.demo.upimesh.controller;

import com.demo.upimesh.dto.IngestResultDto;
import com.demo.upimesh.model.MeshPacket;
import com.demo.upimesh.service.BridgeIngestionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Public REST surface.
 *
 * The endpoints split into three groups:
 *   /api/server-key      → so simulated senders can fetch the server's public key
 *   /api/mesh/*          → simulator endpoints (inject, gossip, flush)
 *   /api/bridge/ingest   → THE real production endpoint a real bridge node would hit
 *   /api/accounts, /api/transactions → for the dashboard
 */

/**
 * THE PRODUCTION ENDPOINT.
 * In a real deployment, the Android app's bridge logic POSTs here whenever
 * the device has internet and is holding mesh packets.
 */

@RestController
@RequestMapping("/api/bridge")
public class BridgeController {

    private BridgeIngestionService bridgeIngestionService;
    public BridgeController(BridgeIngestionService bridgeIngestionService){
        this.bridgeIngestionService = bridgeIngestionService;
    }

    @PostMapping("/ingest")
    public ResponseEntity<IngestResultDto> ingest(
            @RequestBody MeshPacket packet,
            @RequestHeader(value = "X-Bridge-Node-Id", defaultValue = "unknown") String bridgeNodeId,
            @RequestHeader(value = "X-Hop-Count",defaultValue = "0") int hopCount
            ){

       IngestResultDto resultDto =
               bridgeIngestionService.ingest(packet,bridgeNodeId,hopCount);

       return ResponseEntity.ok(resultDto);

    }

}
