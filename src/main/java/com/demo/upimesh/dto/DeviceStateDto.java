package com.demo.upimesh.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class DeviceStateDto {

    private String deviceId;
    private boolean hasInternet;
    private int packetCount;
    private List<String> packetIds;
}
