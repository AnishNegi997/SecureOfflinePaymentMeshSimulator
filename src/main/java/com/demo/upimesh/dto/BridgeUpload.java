package com.demo.upimesh.dto;

import com.demo.upimesh.model.MeshPacket;

public record BridgeUpload(
        String bridgeNodeId,
        MeshPacket packet
) {
}
