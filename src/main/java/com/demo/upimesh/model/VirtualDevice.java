package com.demo.upimesh.model;

// A simulated phone in the mesh. Holds the packets it has seen

// In real system. this state would be on a physical android device,
// with packets exchanged via BLE GATT characteristics.

//BLE stands for Bluetooth Low Energy.
//GATT stands for Generic Attribute Profile.
//GATT defines how devices exchange small pieces of data using BLE.
// Android supports this through services and characteristics.

import lombok.Getter;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class VirtualDevice {

    @Getter
    private String deviceId;
    @Getter
    private boolean hasInternet;
    // store packetId and meshPacket
    private Map<String,MeshPacket> heldPackets = new ConcurrentHashMap<>();

    public VirtualDevice(String deviceId, boolean hasInternet){
        this.deviceId = deviceId;
        this.hasInternet = hasInternet;
    }


    public void hold(MeshPacket packet){
        heldPackets.putIfAbsent(packet.getPacketId(),packet);
    }

    public Collection<MeshPacket> getHeldPackets(){
        return heldPackets.values();
    }

    public boolean holds(String packetId){
        return heldPackets.containsKey(packetId);
    }

    public int packetCount(){
        return heldPackets.size();
    }

    public void clear(){
        heldPackets.clear();
    }

}
