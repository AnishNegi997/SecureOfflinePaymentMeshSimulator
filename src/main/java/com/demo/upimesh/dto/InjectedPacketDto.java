package com.demo.upimesh.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class InjectedPacketDto {
    String packetId;
    int ttl;
    String injectedAt;
}
