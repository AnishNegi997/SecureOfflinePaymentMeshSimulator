package com.demo.upimesh.dto;

import com.demo.upimesh.model.Transaction;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class IngestResultDto {

    private String outcome;
    private String packetHash;
    private String reason;
    private Long transaction;


    public static IngestResultDto settled(String packetHash, Transaction transaction){
        return new IngestResultDto("SETTLED",packetHash,null,transaction.getId());
    }

    public static IngestResultDto duplicate(String packetHash){
        return new IngestResultDto("DUPLICATE_DROPPED",packetHash,null,null);
    }

    public static IngestResultDto invalid(String packetHash, String reason){
        return new IngestResultDto("INVALID",packetHash,reason,null);
    }

}
