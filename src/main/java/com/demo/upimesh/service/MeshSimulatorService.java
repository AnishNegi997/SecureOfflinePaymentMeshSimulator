package com.demo.upimesh.service;

import com.demo.upimesh.dto.*;
import com.demo.upimesh.model.MeshPacket;
import com.demo.upimesh.model.VirtualDevice;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Simulates the Bluetooth mesh.
 *
 * Each VirtualDevice represents a phone. The "gossip" step picks pairs of
 * devices that are nearby (we just say all devices are nearby for the demo)
 * and copies packets between them, decrementing TTL each hop.
 *
 * When a device with internet (a "bridge node") holds a packet, the demo's
 * /api/mesh/flush endpoint causes it to actually POST that packet to our
 * backend — simulating the moment a phone walks outside and gets 4G.
 */

@Service
public class MeshSimulatorService {

    private IdempotencyService idempotencyService;
    private BridgeIngestionService bridgeIngestionService;
    public MeshSimulatorService(IdempotencyService idempotencyService,
                                BridgeIngestionService bridgeIngestionService){
        this.idempotencyService = idempotencyService;
        this.bridgeIngestionService=bridgeIngestionService;
        // Default : 4 offline phones in basement and 1 device outside having internet access
        seedDefaultDevice();
    }

    private Map<String, VirtualDevice> devices = new ConcurrentHashMap<>();


    public void seedDefaultDevice(){
        devices.put("phone-alice",   new VirtualDevice("phone-alice",   false));
        devices.put("phone-stranger1", new VirtualDevice("phone-stranger1", false));
        devices.put("phone-stranger2", new VirtualDevice("phone-stranger2", false));
        devices.put("phone-stranger3", new VirtualDevice("phone-stranger3", false));
        devices.put("phone-bridge",  new VirtualDevice("phone-bridge",  true));
    }

    public Collection<VirtualDevice> getDevices(){
        return devices.values();
    }

    public VirtualDevice getDevice(String id){
        return devices.get(id);
    }

    // sender drops a packet to mesh by handling packet to own device.
    public InjectedPacketDto inject(String senderDeviceId, MeshPacket packet){
        VirtualDevice sender = devices.get(senderDeviceId);
        if(sender == null){
            throw new IllegalArgumentException("Unknown Device: " + senderDeviceId);
        }
        sender.hold(packet);

        return new InjectedPacketDto(packet.getPacketId().substring(0,8),
                packet.getTtl(),senderDeviceId);
    }

    /**
     * One round of gossip. Every device shares everything it has with every
     * other device. TTL is decremented per hop; packets at TTL 0 stay where
     * they are but are not forwarded further.
     *
     * Real BLE gossip would be pair-by-pair when devices come into range.
     * For the demo we let everyone gossip with everyone in one round, which
     * is equivalent to "fast-forward N rounds of pairwise gossip".
     */

    // broadcast
    public GossipResult gossipOnce(){
        int transfers = 0;

        // 1. fetch all devices
        List<VirtualDevice> deviceList = new ArrayList<>(devices.values());

        // 2. snapshot(save) what each devices holds at the start of this round, so
        // we don't gossip the same packet through all devices in 1 step.

        Map<String, List<MeshPacket>> snapshot = new HashMap<>(); // what devices hold what packets
        for(VirtualDevice d : deviceList){
            snapshot.put(d.getDeviceId(),new ArrayList<>(d.getHeldPackets()));
        }

        // 3. now transfer the packet from src to all other devices who not hold that packet already
        for(VirtualDevice src : deviceList){
            for(MeshPacket pkt : snapshot.get(src.getDeviceId())){

                // if the packet's ttl is less than or equal to zero just check the other packet
                if(pkt.getTtl()<=0){
                    continue;
                }

                // broadcast to every other device that don't hold that packet
                for(VirtualDevice dest : deviceList){
                    if(dest == src){
                        continue;
                    }

                    // packet already exists in the dest device
                    if(dest.holds(pkt.getPacketId())){
                        continue;
                    }

                    // now give the packet to the dest device
                    MeshPacket copy = new MeshPacket(
                            pkt.getPacketId(),
                            pkt.getTtl()-1,
                            pkt.getCreatedAt(),
                            pkt.getCiphertext()
                    );

                    dest.hold(copy);
                    transfers++;
                }
            }
        }

        return new GossipResult(transfers,snapshotMap());
    }

    // what devices holds how many packets
    public Map<String,Integer> snapshotMap(){
        Map<String,Integer> m = new LinkedHashMap<>();
        for(VirtualDevice d : devices.values()){
            m.put(d.getDeviceId(),d.packetCount());
        }

        return m;
    }

    /**
     * Returns all packets held by devices with internet(Bridge device)  — these are what would
     * be uploaded to the backend the moment they reach connectivity.
     */

    public List<BridgeUpload> collectBridgeUploads(){
        List<BridgeUpload> out = new ArrayList<>();
        for(VirtualDevice d : devices.values()){

            // if devices selected has no internet just move to next
            if(!d.isHasInternet()){
                continue;
            }

            // bridge device
            for(MeshPacket pkt : d.getHeldPackets()){
                out.add(new BridgeUpload(d.getDeviceId(),pkt));
            }
        }
        return out;
    }

    public void resetMesh(){
        devices.values().forEach(VirtualDevice::clear);
    }

    public MeshStateDto getMeshState(){
        List<DeviceStateDto> deviceData = new ArrayList<>();

        for(VirtualDevice d : devices.values()){
            List<String> packetIds = d.getHeldPackets()
                    .stream().map(
                            packet -> packet.getPacketId().substring(0,8) ).toList();

            // put the device info in state dto
            DeviceStateDto deviceStateDto = new DeviceStateDto(d.getDeviceId(),
                    d.isHasInternet(),
                    d.packetCount(),packetIds);

            deviceData.add(deviceStateDto);
        }

        return new MeshStateDto(deviceData,
                idempotencyService.size());
    }


    /**
     * "All bridge nodes simultaneously walk outside and get 4G."
     * They all upload everything they hold to /api/bridge/ingest.
     *
     * THIS is the moment the duplicate-storm idempotency case is tested:
     * if multiple bridge nodes hold the same packet, the server gets multiple
     * concurrent POSTs of the same ciphertext, and only one should settle.
     */
    public MeshFlushDto meshFlush(){
        List<BridgeUpload> uploads = collectBridgeUploads(); // returns all packets held by the bridge device
        List<ResultDto> results = new ArrayList<>();

        // upload all the packets in parallel to actually exercise concurrent idempotency
        uploads.parallelStream().forEach(
                bridgeUpload -> {

                   IngestResultDto ingestResultDto =  bridgeIngestionService.ingest(
                           bridgeUpload.packet(),
                           bridgeUpload.bridgeNodeId(),
                           5-bridgeUpload.packet().getTtl()
                           );

                    ResultDto resultDto = new ResultDto(
                            bridgeUpload,
                            ingestResultDto
                    );

                   // since we used parallel stream so multiple thread might try to add the same result
                    // so synchronize it (one at a time as list is not thread safe)
                   synchronized (results){
                       // create the result dto
                       results.add(resultDto);
                   }

                }
        );

        return new MeshFlushDto(results,uploads.size());
    }

}
