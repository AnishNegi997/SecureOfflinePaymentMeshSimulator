package com.demo.upimesh.model;

import ch.qos.logback.core.status.Status;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

// Permanent Record of every settled payment will be stored. Once written can't be modified
// Idempotency key ---> packet hash (for uniqueness) The database prevents two transaction records from having the same packet hash
// First layer: ConcurrentHashMap rejects duplicate packet deliveries.
// Second layer: MySQL unique constraint prevents repeated database records for the same packet hash.

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "transactions",
        indexes = {
        @Index(name = "idx_packet_hash"
                ,columnList = "packetHash"
                , unique = true)}
        )
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String packetHash; // encrypted packet hash

    @Column(nullable = false)
    private String senderVpa;

    @Column(nullable = false)
    private String receiverVpa;

    @Column(nullable = false,precision = 19,scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    private Instant signedAt;

    @Column(nullable = false)
    private Instant settledAt;

    @Column(nullable = false)
    private String bridgeNodeId;

    @Column(nullable = false)
    private int hopCount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status;
    public enum Status {SETTLED, REJECTED}

    public Transaction(String packetHash, String senderVpa, String receiverVpa, BigDecimal amount, Instant signedAt, String bridgeNodeId, Status status, int hopCount, Instant settledAt) {
        this.packetHash = packetHash;
        this.senderVpa = senderVpa;
        this.receiverVpa = receiverVpa;
        this.amount = amount;
        this.signedAt = signedAt;
        this.bridgeNodeId = bridgeNodeId;
        this.status = status;
        this.hopCount = hopCount;
        this.settledAt = settledAt;
    }
}
