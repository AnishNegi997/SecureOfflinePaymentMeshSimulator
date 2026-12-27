package com.demo.upimesh.dto;

import java.util.Map;

public record GossipResult(
        int transfers, Map<String, Integer>deviceCounts // snapshot map
) {
}
