package com.dpi.networkanalyzer.repository;

import com.dpi.networkanalyzer.model.Packet;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface PacketRepository extends JpaRepository<Packet, UUID> {

    // ── Used by cleanup scheduler ─────────────────────────────────────────
    @Modifying
    @Transactional
    void deleteByCapturedAtBefore(LocalDateTime time);

    // ── Main filter query ─────────────────────────────────────────────────
    //
    // JPQL — uses Java class names not SQL table names
    //
    // Key trick: ":param IS NULL OR condition"
    // If param is null (not provided by user) → skip that filter entirely
    // So you can mix and match any combination of filters
    @Query("SELECT COUNT(p) FROM Packet p WHERE p.capturedAt < :cutoff")
    long countOlderThan(@Param("cutoff") LocalDateTime cutoff);

    @Query("""
        SELECT p FROM Packet p
        WHERE (:protocol IS NULL OR LOWER(p.protocol) = LOWER(:protocol))
        AND   (:srcIp    IS NULL OR p.sourceIp        LIKE %:srcIp%)
        AND   (:dstIp    IS NULL OR p.destinationIp   LIKE %:dstIp%)
        AND   (:srcPort  IS NULL OR p.sourcePort       = :srcPort)
        AND   (:dstPort  IS NULL OR p.destinationPort  = :dstPort)
        AND   (:from     IS NULL OR p.capturedAt      >= :from)
        AND   (:to       IS NULL OR p.capturedAt      <= :to)
        ORDER BY p.capturedAt DESC
    """)
    List<Packet> filterPackets(
            @Param("protocol") String protocol,
            @Param("srcIp")    String srcIp,
            @Param("dstIp")    String dstIp,
            @Param("srcPort")  Integer srcPort,
            @Param("dstPort")  Integer dstPort,
            @Param("from")     LocalDateTime from,
            @Param("to")       LocalDateTime to
    );
    // ── NEW: Protocol breakdown ───────────────────────────────────────────
    //
    // Groups all packets by protocol and counts each group
    // Returns a list of Object[] where:
    //   index 0 = protocol name (String)  e.g. "TCP"
    //   index 1 = count (Long)            e.g. 450
    //
    // Example result:
    //   [["TCP", 450], ["UDP", 230], ["ARP", 45], ["DNS", 120]]
    //
    @Query("SELECT p.protocol, COUNT(p) FROM Packet p GROUP BY p.protocol")
    List<Object[]> countByProtocol();


    // ── NEW: Top talkers ──────────────────────────────────────────────────
    //
    // Groups packets by sourceIp, counts each group,
    // sorts by count descending (highest first),
    // returns only top 10
    //
    // Returns list of Object[] where:
    //   index 0 = sourceIp (String)  e.g. "192.168.0.173"
    //   index 1 = count    (Long)    e.g. 450
    //
    @Query("""
        SELECT p.sourceIp, COUNT(p)
        FROM Packet p
        WHERE p.sourceIp IS NOT NULL
        AND p.sourceIp != 'N/A'
        GROUP BY p.sourceIp
        ORDER BY COUNT(p) DESC
    """)
    List<Object[]> findTopTalkers();

    // ── NEW: Unique public source IPs ─────────────────────────────────────
    //
    // Returns distinct source IPs only
    // DISTINCT = no duplicates, each IP appears once
    // We filter nulls and N/A in Java after fetching
    //
    @Query("SELECT DISTINCT p.sourceIp FROM Packet p WHERE p.sourceIp IS NOT NULL")
    List<String> findDistinctSourceIps();
}