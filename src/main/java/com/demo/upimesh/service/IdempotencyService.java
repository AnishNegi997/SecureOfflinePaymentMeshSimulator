package com.demo.upimesh.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;


// we are using inmemory cache.  In production replace it with the Redis-Setnx
// Ttl --> the time for which the operation remains in the memory

// How:
// 1. claim(hash) return true for first call only.
// 2. The operation is atomic, even if multiple threads try to claim only 1 will return true;


// It solves problem when multiple brdige devices send same packet
// ConcurrentHashMap.putIfAbsent() is the JVM local equivalent to the Redis - SETNX

// ConcurrentHashMap {
//                    hash(ciphertext),
//                    ttl(seconds)
//                    }

@Service
public class IdempotencyService {

   private ConcurrentHashMap<String, Instant> seen = new ConcurrentHashMap<>();

   @Value("${upi.mesh.idempotency-ttl-seconds : 86400}") // fetch from .properties file if not then use default
   private long ttlSeconds;

   //1. claim (hash)
    public boolean claim(String packetHash){
        // current time
        Instant now = Instant.now();

        // prev value store by map
        Instant prev = seen.putIfAbsent(packetHash,now);

        // putIfAbsent ---> returns false if there was no previous value stored for key.
        //                   otherwise the previous value associated with the key.

        return prev == null;
    }

    //2. remove expired entries from map (whose ttl is passed)
    @Scheduled(fixedDelay = 60_000)
    public void removeExpired(){
        // find cutoff time remove whatever comes before that cutoff time
        Instant cutoff = Instant.now().minusSeconds(ttlSeconds);
        seen.entrySet().removeIf(e->e.getValue().isBefore(cutoff));
    }

    public int size(){
        return seen.size();
    }

    /** Test/demo helper. */
    public void clear() {
        seen.clear();
    }

}
