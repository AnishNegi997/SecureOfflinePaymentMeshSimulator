package com.demo.upimesh.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class MeshStateDto {
    private List<DeviceStateDto> devices;
    private int idempotencyCacheSize;
}
